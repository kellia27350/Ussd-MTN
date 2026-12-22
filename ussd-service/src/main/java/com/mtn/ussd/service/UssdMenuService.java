package com.mtn.ussd.service;

import com.mtn.ussd.dto.UssdRequest;
import com.mtn.ussd.dto.UssdResponse;
import com.mtn.ussd.model.CallMeRequest;
import com.mtn.ussd.model.Category;
import com.mtn.ussd.model.MissedCallSubscription;
import com.mtn.ussd.model.Product;
import com.mtn.ussd.model.UserLanguage;
import com.mtn.ussd.model.UssdSession;
import com.mtn.ussd.repository.CallMeRequestRepository;
import com.mtn.ussd.repository.MissedCallSubscriptionRepository;
import com.mtn.ussd.repository.UserLanguageRepository;
import com.mtn.ussd.repository.UssdSessionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

/**
 * ============================================================
 * USSD MENU SERVICE — The Brain of *140#
 * ============================================================
 * Drives the full USSD conversation for every key-press.
 *
 * MENU FLOW:
 *   MAIN_MENU    → list of active categories
 *   PRODUCT_LIST → products inside the chosen category
 *   CONFIRM_BUY  → confirm or cancel a purchase
 *
 * LANGUAGE:
 *   Each phone number has a saved language ("rw" or "en", default "rw").
 *   Selecting category id 9 toggles the language immediately and
 *   re-shows the main menu in the new language. No extra screen.
 *   The language is remembered across sessions.
 *
 *   "rw" = Kinyarwanda   "en" = English
 * ============================================================
 */
@Service
public class UssdMenuService {

    // Category ID reserved for the language toggle — matches your DB row
    private static final Long LANGUAGE_TOGGLE_CATEGORY_ID = 9L;

    private final CategoryService                categoryService;
    private final ProductService                 productService;
    private final UssdSessionRepository          sessionRepository;
    private final UserLanguageRepository         languageRepository;
    private final CallMeRequestRepository        callMeRepository;
    private final MissedCallSubscriptionRepository missedCallRepository;
    private final WebClient.Builder              webClientBuilder;

    @Value("${payment.service.url}")
    private String paymentServiceUrl;

    public UssdMenuService(CategoryService categoryService,
                           ProductService productService,
                           UssdSessionRepository sessionRepository,
                           UserLanguageRepository languageRepository,
                           CallMeRequestRepository callMeRepository,
                           MissedCallSubscriptionRepository missedCallRepository,
                           WebClient.Builder webClientBuilder) {
        this.categoryService     = categoryService;
        this.productService      = productService;
        this.sessionRepository   = sessionRepository;
        this.languageRepository  = languageRepository;
        this.callMeRepository    = callMeRepository;
        this.missedCallRepository = missedCallRepository;
        this.webClientBuilder    = webClientBuilder;
    }

    // ================================================================
    // PUBLIC ENTRY POINT
    // ================================================================

    public UssdResponse handleRequest(UssdRequest request) {
        if (request.isNewSession()) {
            return startNewSession(request);
        }
        return continueSession(request);
    }

    // ================================================================
    // LANGUAGE HELPERS
    // ================================================================

    /**
     * Load the saved language for a phone number.
     * Returns "rw" (Kinyarwanda) if no preference has been saved yet.
     */
    private String getLang(String phoneNumber) {
        return languageRepository.findByPhoneNumber(phoneNumber)
            .map(UserLanguage::getLanguage)
            .orElse("rw");
    }

    /**
     * Toggle "rw" → "en" or "en" → "rw" and persist immediately.
     * Returns the NEW language code after toggling.
     */
    private String toggleLang(String phoneNumber) {
        UserLanguage ul = languageRepository.findByPhoneNumber(phoneNumber)
            .orElseGet(() -> new UserLanguage(phoneNumber, "rw"));
        String newLang = "rw".equals(ul.getLanguage()) ? "en" : "rw";
        ul.setLanguage(newLang);
        ul.setUpdatedAt(LocalDateTime.now());
        languageRepository.save(ul);
        return newLang;
    }

    /**
     * Return nameEn if lang is "en" and nameEn is not blank,
     * otherwise return name (Kinyarwanda default).
     */
    private String label(String name, String nameEn, String lang) {
        if ("en".equals(lang) && nameEn != null && !nameEn.isBlank()) {
            return nameEn;
        }
        return name;
    }

    // ================================================================
    // FIXED UI STRINGS — bilingual
    // ================================================================

    private String msgWelcome(String lang) {
        return "en".equals(lang)
            ? "Welcome to MTN *140#"
            : "Murakaza neza kuri MTN *140#";
    }

    private String msgExit(String lang) {
        return "en".equals(lang) ? "0. Exit" : "0. Sohoka";
    }

    private String msgBack(String lang) {
        return "en".equals(lang) ? "0. Back" : "0. Garuka";
    }

    private String msgInvalidChoice(String lang) {
        return "en".equals(lang)
            ? "Invalid choice. Please try again."
            : "Amahitamo si yo. Ongera ugerageze.";
    }

    private String msgSessionExpired(String lang) {
        return "en".equals(lang)
            ? "Session expired. Please dial *140# again."
            : "Igihe cyarangiye. Ongera ukande *140#.";
    }

    private String msgGoodbye(String lang) {
        return "en".equals(lang)
            ? "Thank you for using MTN *140#. Goodbye! 👋"
            : "Murakoze gukoresha MTN *140#. Mwirirwe! 👋";
    }

    private String msgConfirmTitle(String lang) {
        return "en".equals(lang) ? "Confirm Purchase" : "Emeza Kugura";
    }

    private String msgPrice(String lang, Object price) {
        return "en".equals(lang)
            ? "Price: " + price + " RWF"
            : "Igiciro: " + price + " RWF";
    }

    private String msgValidity(String lang, String validity) {
        return "en".equals(lang)
            ? "Valid: " + validity
            : "Igihe: " + validity;
    }

    private String msgConfirmOption(String lang) {
        return "en".equals(lang) ? "1. Confirm\n2. Cancel" : "1. Emeza\n2. Hagarika";
    }

    private String msgSuccess(String lang, String productName, Object price) {
        return "en".equals(lang)
            ? "✅ Success!\n" + productName + " has been activated.\nAmount: " + price + " RWF\nThank you for using MTN *140#!"
            : "✅ Byagenze neza!\n" + productName + " yafunguwe.\nIngano: " + price + " RWF\nMurakoze gukoresha MTN *140#!";
    }

    private String msgPaymentFailed(String lang) {
        return "en".equals(lang)
            ? "❌ Payment failed.\nPlease check your balance and try again.\nDial *140# to retry."
            : "❌ Kwishyura byanze.\nReba niba ufite amafaranga ahagije.\nKanda *140# ongere ugerageze.";
    }

    private String msgCancelled(String lang) {
        return "en".equals(lang) ? "Purchase cancelled." : "Kugura guhagaritswe.";
    }

    private String msgWeekendOnly(String lang) {
        return "en".equals(lang)
            ? "Weekend deals are only available from Friday to Sunday."
            : "Gwamon' Weekend iboneka gusa kuva ku wa Gatanu kugera ku Cyumweru";
    }

    private String msgLanguageChanged(String lang) {
        // Confirm in the NEW language
        return "en".equals(lang)
            ? "Language changed to English."
            : "Ururimi rwahinduwe kuri Kinyarwanda.";
    }

    private String msgNext(String lang) {
        return "en".equals(lang) ? "n. Next" : "n. Komeza";
    }

    private String msgBackToPage1(String lang) {
        // "0. Back" on page 2 returns to page 1 of the main menu
        return "en".equals(lang) ? "0. Back" : "0. Garuka";
    }

    // ---- Service-type messages ----

    private String msgComingSoon(String lang) {
        return "en".equals(lang)
            ? "Service Coming Soon!!"
            : "Service Coming Soon!!";
    }

    private String msgCallMePrompt(String lang) {
        return "en".equals(lang)
            ? "Enter the number you want to call you:"
            : "Andika nimero y'uwo ushaka ko aguhamagara:";
    }

    private String msgCallMeSent(String lang) {
        return "en".equals(lang)
            ? "Your request has been sent."
            : "Ubusabe bwawe bwoherejwe.";
    }

    private String msgCallMeInvalidNumber(String lang) {
        return "en".equals(lang)
            ? "Invalid number. Please enter a valid Rwandan mobile number:"
            : "Nimero si yo. Andika nimero y'uwo ushaka ko aguhamagara:";
    }

    private String msgMcOn(String lang) {
        return "en".equals(lang)
            ? "You have subscribed to MTN Missed Call Alert."
            : "Wagiye muri service ya MTN Missed call alert.";
    }

    private String msgMcOff(String lang) {
        return "en".equals(lang)
            ? "You have unsubscribed from MTN Missed Call Alert."
            : "Uhagaritse neza service ya MTN Missed call alert.";
    }

    /**
     * Validate a Rwandan mobile number.
     * Accepts: 07XXXXXXXX  or  2507XXXXXXXX  or  +2507XXXXXXXX
     * Rwanda mobile prefixes: 072, 073, 078, 079
     */
    private boolean isValidRwandanMobile(String number) {
        if (number == null) return false;
        String n = number.trim().replaceAll("\\s+", "");
        // Normalise to 10-digit local format
        if (n.startsWith("+250")) n = "0" + n.substring(4);
        else if (n.startsWith("250")) n = "0" + n.substring(3);
        return n.matches("^07[2389]\\d{7}$");
    }

    // ================================================================
    // SESSION START
    // ================================================================

    private UssdResponse startNewSession(UssdRequest request) {
        UssdSession session = new UssdSession();
        session.setSessionId(request.getSessionId());
        session.setPhoneNumber(request.getPhoneNumber());
        session.setCurrentStep(UssdSession.SessionStep.MAIN_MENU);
        session.setStatus(UssdSession.SessionStatus.ACTIVE);
        session.setMenuPage(0);
        sessionRepository.save(session);

        String lang = getLang(request.getPhoneNumber());
        List<Category> categories = categoryService.getActiveCategories();
        return UssdResponse.continueWith(buildMainMenu(lang, 0, categories));
    }

    // ================================================================
    // SESSION CONTINUE
    // ================================================================

    private UssdResponse continueSession(UssdRequest request) {
        UssdSession session = sessionRepository
            .findBySessionIdAndStatus(request.getSessionId(), UssdSession.SessionStatus.ACTIVE)
            .orElse(null);

        if (session == null) {
            // No active session — reply in the user's saved language
            String lang = getLang(request.getPhoneNumber());
            return UssdResponse.endWith(msgSessionExpired(lang));
        }

        session.setLastActivityAt(LocalDateTime.now());

        String lang = getLang(session.getPhoneNumber());

        return switch (session.getCurrentStep()) {
            case MAIN_MENU    -> handleMainMenuInput(session, request.getInput(), lang);
            case PRODUCT_LIST -> handleProductListInput(session, request.getInput(), lang);
            case CONFIRM_BUY  -> handleConfirmBuyInput(session, request.getInput(), lang);
            default           -> UssdResponse.endWith(msgGoodbye(lang));
        };
    }

    // ================================================================
    // MAIN MENU HANDLER
    // ================================================================

    // How many categories fit on page 1
    private static final int PAGE_SIZE = 6;

    private UssdResponse handleMainMenuInput(UssdSession session, String input, String lang) {

        List<Category> categories = categoryService.getActiveCategories();

        // Which page is the user currently on? Treat null as page 1 (index 0).
        int page = session.getMenuPage() == null ? 0 : session.getMenuPage();
        boolean hasPage2 = categories.size() > PAGE_SIZE;

        // ---- "n" or "N" on page 1 → go to page 2 ----
        if (page == 0 && hasPage2 && ("n".equalsIgnoreCase(input))) {
            session.setMenuPage(1);
            sessionRepository.save(session);
            return UssdResponse.continueWith(buildMainMenu(lang, 1, categories));
        }

        // ---- "0" on page 2 → go back to page 1 ----
        if (page == 1 && "0".equals(input)) {
            session.setMenuPage(0);
            sessionRepository.save(session);
            return UssdResponse.continueWith(buildMainMenu(lang, 0, categories));
        }

        // ---- "0" on page 1 → Exit ----
        if (page == 0 && "0".equals(input)) {
            endSession(session, "exit");
            return UssdResponse.endWith(msgGoodbye(lang));
        }

        // ---- Numeric choice — valid on either page ----
        int choice = parseChoice(input);
        if (choice < 1 || choice > categories.size()) {
            return UssdResponse.continueWith(
                msgInvalidChoice(lang) + "\n\n" + buildMainMenu(lang, page, categories)
            );
        }

        Category chosen = categories.get(choice - 1);

        // ---- Language toggle: category id 9 ----
        if (chosen.getId().equals(LANGUAGE_TOGGLE_CATEGORY_ID)) {
            String newLang = toggleLang(session.getPhoneNumber());
            session.setMenuPage(0);  // reset to page 1 after language change
            sessionRepository.save(session);
            return UssdResponse.continueWith(
                msgLanguageChanged(newLang) + "\n\n" +
                buildMainMenu(newLang, 0, categoryService.getActiveCategories())
            );
        }

        // ---- Normal category — go to product list ----
        session.setSelectedCategoryId(chosen.getId());
        session.setCurrentStep(UssdSession.SessionStep.PRODUCT_LIST);
        session.setMenuPage(0);  // reset page for next time
        sessionRepository.save(session);
        return UssdResponse.continueWith(buildProductMenu(chosen, lang));
    }

    // ================================================================
    // PRODUCT LIST HANDLER
    // ================================================================

    private UssdResponse handleProductListInput(UssdSession session, String input, String lang) {

        // ----------------------------------------------------------------
        // CALL_ME: if selectedProductId is already set and the product is
        // CALL_ME, we are waiting for the caller's target phone number.
        // Treat this input as the phone number, not a menu choice.
        // ----------------------------------------------------------------
        if (session.getSelectedProductId() != null) {
            Product pending = productService.getProductById(session.getSelectedProductId());
            if ("CALL_ME".equals(pending.getServiceType())) {
                return handleCallMeNumber(session, input, lang);
            }
        }

        List<Product> products = productService
            .getActiveProductsByCategory(session.getSelectedCategoryId());

        // "0" = Back to main menu
        if ("0".equals(input)) {
            session.setCurrentStep(UssdSession.SessionStep.MAIN_MENU);
            session.setSelectedCategoryId(null);
            session.setMenuPage(0);
            sessionRepository.save(session);
            List<Category> cats = categoryService.getActiveCategories();
            return UssdResponse.continueWith(buildMainMenu(lang, 0, cats));
        }

        int choice = parseChoice(input);
        if (choice < 1 || choice > products.size()) {
            Category cat = categoryService.getCategoryById(session.getSelectedCategoryId());
            return UssdResponse.continueWith(
                msgInvalidChoice(lang) + "\n\n" + buildProductMenu(cat, lang)
            );
        }

        Product chosen = products.get(choice - 1);

        // ---- Service-type products (no payment) ----
        if (chosen.getServiceType() != null) {
            return handleServiceType(session, chosen, lang);
        }

        // ---- Submenu entry ----
        if (chosen.getSubCategoryId() != null) {

            // Weekend-only check
            if (Boolean.TRUE.equals(chosen.getWeekendOnly())) {
                DayOfWeek today = ZonedDateTime.now(ZoneId.of("Africa/Kigali")).getDayOfWeek();
                boolean isWeekend = today == DayOfWeek.FRIDAY
                                 || today == DayOfWeek.SATURDAY
                                 || today == DayOfWeek.SUNDAY;
                if (!isWeekend) {
                    endSession(session, "weekend restriction");
                    return UssdResponse.endWith(msgWeekendOnly(lang));
                }
            }

            // Open submenu — stay on PRODUCT_LIST
            Category sub = categoryService.getCategoryById(chosen.getSubCategoryId());
            session.setSelectedCategoryId(sub.getId());
            sessionRepository.save(session);
            return UssdResponse.continueWith(buildProductMenu(sub, lang));
        }

        // ---- Normal product — go to confirm screen ----
        session.setSelectedProductId(chosen.getId());
        session.setCurrentStep(UssdSession.SessionStep.CONFIRM_BUY);
        sessionRepository.save(session);
        return UssdResponse.continueWith(buildConfirmScreen(chosen, lang));
    }

    // ================================================================
    // SERVICE TYPE DISPATCHER
    // ================================================================

    private UssdResponse handleServiceType(UssdSession session, Product product, String lang) {
        switch (product.getServiceType()) {

            case "COMING_SOON":
                endSession(session, "coming soon");
                return UssdResponse.endWith(msgComingSoon(lang));

            case "CALL_ME":
                // Store the product id so the next input is treated as a phone number
                session.setSelectedProductId(product.getId());
                sessionRepository.save(session);
                return UssdResponse.continueWith(header(lang) + msgCallMePrompt(lang));

            case "MC_ON":
                saveMissedCallSubscription(session.getPhoneNumber(), true);
                endSession(session, "mc_on");
                return UssdResponse.endWith(msgMcOn(lang));

            case "MC_OFF":
                saveMissedCallSubscription(session.getPhoneNumber(), false);
                endSession(session, "mc_off");
                return UssdResponse.endWith(msgMcOff(lang));

            default:
                // Unknown serviceType — treat as coming soon
                endSession(session, "unknown service");
                return UssdResponse.endWith(msgComingSoon(lang));
        }
    }

    // ================================================================
    // CALL_ME: second input — the target phone number
    // ================================================================

    private UssdResponse handleCallMeNumber(UssdSession session, String input, String lang) {
        if (isValidRwandanMobile(input)) {
            // Save the request
            callMeRepository.save(
                new CallMeRequest(session.getPhoneNumber(), input.trim())
            );
            // Clear selectedProductId so the session is clean
            session.setSelectedProductId(null);
            endSession(session, "call_me saved");
            return UssdResponse.endWith(msgCallMeSent(lang));
        } else {
            // Invalid number — ask again (session stays open)
            return UssdResponse.continueWith(msgCallMeInvalidNumber(lang));
        }
    }

    // ================================================================
    // MC_ON / MC_OFF helper — upsert subscription row
    // ================================================================

    private void saveMissedCallSubscription(String phoneNumber, boolean subscribe) {
        MissedCallSubscription sub = missedCallRepository
            .findByPhoneNumber(phoneNumber)
            .orElseGet(() -> new MissedCallSubscription(phoneNumber, subscribe));
        sub.setSubscribed(subscribe);
        sub.setUpdatedAt(LocalDateTime.now());
        missedCallRepository.save(sub);
    }

    // ================================================================
    // CONFIRM PURCHASE HANDLER
    // ================================================================

    private UssdResponse handleConfirmBuyInput(UssdSession session, String input, String lang) {

        Product product = productService.getProductById(session.getSelectedProductId());

        // "1" = Confirm
        if ("1".equals(input)) {
            boolean ok = callPaymentService(
                session.getPhoneNumber(), product.getId(), product.getPrice());

            if (ok) {
                endSession(session, "success");
                String name = label(product.getName(), product.getNameEn(), lang);
                return UssdResponse.endWith(msgSuccess(lang, name, product.getPrice()));
            } else {
                endSession(session, "payment failed");
                return UssdResponse.endWith(msgPaymentFailed(lang));
            }
        }

        // "2" = Cancel
        if ("2".equals(input)) {
            session.setCurrentStep(UssdSession.SessionStep.PRODUCT_LIST);
            session.setSelectedProductId(null);
            sessionRepository.save(session);
            Category cat = categoryService.getCategoryById(session.getSelectedCategoryId());
            return UssdResponse.continueWith(
                msgCancelled(lang) + "\n\n" + buildProductMenu(cat, lang)
            );
        }

        // Invalid
        return UssdResponse.continueWith(
            msgInvalidChoice(lang) + "\n\n" + buildConfirmScreen(product, lang)
        );
    }

    // ================================================================
    // SCREEN BUILDERS
    // ================================================================

    /**
     * Every screen starts with this header line.
     * In English mode the tagline is translated too.
     */
    private String header(String lang) {
        return "en".equals(lang)
            ? "Dial *140# to see great deals!\n"
            : "Kanda *140# ubone Dilu nziza!\n";
    }

    /**
     * Main menu — paged.
     *
     * Page 0 (page 1):               Page 1 (page 2):
     *   Header                          Header
     *   1. Dilu zanjye                  7. Pake za SMS
     *   2. Umunsi(24)                   8. Amahanga
     *   3. Icyumweru(iminsi7)           9. Hindura Ururimi
     *   4. Ukwezi(Iminsi30)             10. Izindi Service
     *   5. Gwamon'                      0. Garuka / Back
     *   6. Ayo usigaranye
     *   n. Komeza / Next
     *   0. Sohoka / Exit
     */
    private String buildMainMenu(String lang, int page, List<Category> categories) {
        StringBuilder sb = new StringBuilder();
        sb.append(header(lang));

        if (page == 0) {
            // Page 1: items 1 to PAGE_SIZE
            int end = Math.min(PAGE_SIZE, categories.size());
            for (int i = 0; i < end; i++) {
                Category c = categories.get(i);
                sb.append(i + 1).append(". ")
                  .append(label(c.getName(), c.getNameEn(), lang))
                  .append("\n");
            }
            // Show "Next" only if there are more items beyond page 1
            if (categories.size() > PAGE_SIZE) {
                sb.append(msgNext(lang)).append("\n");
            }
            sb.append(msgExit(lang));
        } else {
            // Page 2: items PAGE_SIZE+1 onwards, keeping their real numbers
            for (int i = PAGE_SIZE; i < categories.size(); i++) {
                Category c = categories.get(i);
                sb.append(i + 1).append(". ")
                  .append(label(c.getName(), c.getNameEn(), lang))
                  .append("\n");
            }
            sb.append(msgBackToPage1(lang));
        }

        return sb.toString();
    }

    /**
     * Product list for a category.
     * Submenu entries show name only (no price / validity).
     */
    private String buildProductMenu(Category category, String lang) {
        List<Product> products = productService
            .getActiveProductsByCategory(category.getId());
        StringBuilder sb = new StringBuilder();
        sb.append(header(lang));
        sb.append(label(category.getName(), category.getNameEn(), lang)).append("\n");
        sb.append("─────────────────\n");
        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);
            sb.append(i + 1).append(". ");
            sb.append(label(p.getName(), p.getNameEn(), lang));
            // Show price/validity only for purchasable products
            // (not for submenu entries or service-type items)
            if (p.getSubCategoryId() == null && p.getServiceType() == null) {
                sb.append(" - ").append(p.getPrice()).append(" RWF");
                if (p.getValidity() != null) {
                    sb.append(" (").append(p.getValidity()).append(")");
                }
            }
            sb.append("\n");
        }
        sb.append("─────────────────\n");
        sb.append(msgBack(lang));
        return sb.toString();
    }

    /**
     * Confirm / cancel screen before payment.
     */
    private String buildConfirmScreen(Product product, String lang) {
        StringBuilder sb = new StringBuilder();
        sb.append(header(lang));
        sb.append(msgConfirmTitle(lang)).append("\n");
        sb.append("─────────────────\n");
        sb.append(label(product.getName(), product.getNameEn(), lang)).append("\n");
        sb.append(msgPrice(lang, product.getPrice())).append("\n");
        if (product.getValidity() != null) {
            sb.append(msgValidity(lang, product.getValidity())).append("\n");
        }
        sb.append("─────────────────\n");
        sb.append(msgConfirmOption(lang));
        return sb.toString();
    }

    // ================================================================
    // HELPERS
    // ================================================================

    private int parseChoice(String input) {
        try { return Integer.parseInt(input.trim()); }
        catch (NumberFormatException e) { return -1; }
    }

    private void endSession(UssdSession session, String reason) {
        session.setStatus(UssdSession.SessionStatus.COMPLETED);
        session.setCurrentStep(UssdSession.SessionStep.COMPLETED);
        session.setEndedAt(LocalDateTime.now());
        sessionRepository.save(session);
    }

    private boolean callPaymentService(String phone, Long productId,
                                       java.math.BigDecimal amount) {
        try {
            WebClient client = webClientBuilder.baseUrl(paymentServiceUrl).build();
            var req = new java.util.HashMap<String, Object>();
            req.put("phoneNumber", phone);
            req.put("productId",   productId);
            req.put("amount",      amount);
            req.put("description", "USSD *140# purchase");
            var resp = client.post()
                .uri("/payments/process")
                .bodyValue(req)
                .retrieve()
                .bodyToMono(java.util.Map.class)
                .block();
            return resp != null && "SUCCESS".equals(resp.get("status"));
        } catch (Exception e) {
            System.err.println("⚠️ Payment service call failed: " + e.getMessage());
            return false;
        }
    }
}
