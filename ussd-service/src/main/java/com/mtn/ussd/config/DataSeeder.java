package com.mtn.ussd.config;

import com.mtn.ussd.model.Category;
import com.mtn.ussd.repository.CategoryRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * ============================================================
 * DATA SEEDER
 * ============================================================
 * Runs once every time ussd-service starts.
 *
 * What it does:
 *   1. Fills nameEn for any category whose nameEn is null/blank.
 *      Keys are the EXACT "name" values from your database.
 *      Existing nameEn values are NEVER overwritten.
 *
 *   2. One-time fix: if category id 9 still has name="Change Language"
 *      (English in the name column), it corrects it to "Hindura Ururimi"
 *      and sets nameEn="Change Language". This only runs once because
 *      after the fix name != "Change Language" anymore.
 *
 * Rules:
 *   - Never overwrites data that is already set.
 *   - Never touches prices, products or any other fields.
 * ============================================================
 */
@Component
public class DataSeeder implements ApplicationRunner {

    private final CategoryRepository categoryRepository;

    public DataSeeder(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    /**
     * Map of exact "name" column values → English translations.
     * Keys must match the database exactly (spaces, punctuation included).
     */
    private static final Map<String, String> RW_TO_EN = Map.ofEntries(

        // ── Active main-menu categories ──────────────────────────────
        Map.entry("Dilu zanjye",          "My Deals"),
        Map.entry("Umunsi(24)",           "Daily (24hr)"),
        Map.entry("Icyumweru(iminsi7)",   "Weekly (7 Days)"),
        Map.entry("Ukwezi(Iminsi30)",     "Monthly (30 Days)"),
        Map.entry("Gwamon'",              "Weekend"),
        Map.entry("Ayo usigaranye",       "My Balance"),
        Map.entry("Pake za SMS",          "SMS Bundles"),
        Map.entry("Amahanga",             "International"),
        Map.entry("Izindi Service",       "Other Services"),

        // ── Inactive / submenu categories ────────────────────────────
        Map.entry("Pake z'ijoro",             "Night Bundles"),
        Map.entry("Amahanga Umunsi",          "International Daily"),
        Map.entry("Amahanga Icyumweru",       "International Weekly"),
        Map.entry("Amahanga Ukwezi",          "International Monthly"),
        Map.entry("Gwamon' Weekend",          "Weekend Deals"),
        Map.entry("Service ya Missed call Alert", "Missed Call Alert")

        // NOTE: "Change Language" / "Hindura Ururimi" is handled separately
        // below in the one-time name correction block.
    );

    @Override
    public void run(ApplicationArguments args) {

        for (Category cat : categoryRepository.findAll()) {

            boolean changed = false;

            // ── One-time fix for category 9 ──────────────────────────
            // If the name column still holds the English text "Change Language",
            // correct it to the Kinyarwanda text and set nameEn properly.
            if ("Change Language".equals(cat.getName())) {
                cat.setName("Hindura Ururimi");
                cat.setNameEn("Change Language");
                changed = true;
                System.out.println(
                    "✅ DataSeeder: fixed name='Hindura Ururimi' + nameEn='Change Language'" +
                    " for category id=" + cat.getId()
                );
            }

            // ── Fill missing nameEn from the translation map ──────────
            if (cat.getNameEn() == null || cat.getNameEn().isBlank()) {
                String en = RW_TO_EN.get(cat.getName());
                if (en != null) {
                    cat.setNameEn(en);
                    changed = true;
                    System.out.println(
                        "✅ DataSeeder: set nameEn='" + en +
                        "' for category '" + cat.getName() + "'"
                    );
                } else {
                    // Translation not in the map — log so the developer can add it
                    System.out.println(
                        "⚠️  DataSeeder: no English translation found for '" +
                        cat.getName() + "' (id=" + cat.getId() + ") — add it to RW_TO_EN"
                    );
                }
            }

            if (changed) {
                categoryRepository.save(cat);
            }
        }
    }
}
