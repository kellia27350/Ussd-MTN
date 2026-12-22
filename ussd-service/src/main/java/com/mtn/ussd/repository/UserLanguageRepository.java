package com.mtn.ussd.repository;

import com.mtn.ussd.model.UserLanguage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * ============================================================
 * USER LANGUAGE REPOSITORY
 * ============================================================
 * Database gateway for the user_languages table.
 *
 * Used by UssdMenuService to:
 *   - Look up a user's language when they dial *140#
 *   - Save the toggled language when they pick category 9
 * ============================================================
 */
@Repository
public interface UserLanguageRepository extends JpaRepository<UserLanguage, Long> {

    /**
     * Find a user's language preference by phone number.
     * Returns empty if the user has never set a language
     * (we default to "rw" in that case).
     */
    Optional<UserLanguage> findByPhoneNumber(String phoneNumber);
}
