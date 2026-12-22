package com.mtn.auth.repository;

import com.mtn.auth.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * ============================================================
 * USER REPOSITORY
 * ============================================================
 * This interface is our "gateway" to the users table in the database.
 * We extend JpaRepository and Spring automatically gives us methods like:
 *   - save(user)         → insert or update a row
 *   - findById(id)       → get one user by ID
 *   - findAll()          → get all users
 *   - deleteById(id)     → delete a user
 *
 * We also define custom queries below by simply naming the method.
 * Spring reads the method name and figures out the SQL query automatically.
 * ============================================================
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Find a user by their phone number.
     * Spring translates this method name to:
     *   SELECT * FROM users WHERE phone_number = ?
     *
     * We use Optional<> because the user might not exist.
     * This forces the caller to handle the "not found" case.
     */
    Optional<User> findByPhoneNumber(String phoneNumber);

    /**
     * Find a user by their email address.
     * Used during login when someone logs in with email instead of phone.
     */
    Optional<User> findByEmail(String email);

    /**
     * Check if a phone number is already registered.
     * Used during registration to avoid duplicate accounts.
     * Spring translates to: SELECT COUNT(*) > 0 FROM users WHERE phone_number = ?
     */
    boolean existsByPhoneNumber(String phoneNumber);

    /**
     * Check if an email is already registered.
     * Used during registration to avoid duplicate accounts.
     */
    boolean existsByEmail(String email);
}
