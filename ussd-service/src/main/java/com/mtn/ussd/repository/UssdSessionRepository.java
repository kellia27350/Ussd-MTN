package com.mtn.ussd.repository;

import com.mtn.ussd.model.UssdSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * ============================================================
 * USSD SESSION REPOSITORY
 * ============================================================
 * Database gateway for the ussd_sessions table.
 * ============================================================
 */
@Repository
public interface UssdSessionRepository extends JpaRepository<UssdSession, Long> {

    /**
     * Find an active session by its session ID.
     * The telecom sends the same sessionId with every request during one USSD call.
     * We use it to find where the user left off in the menu.
     */
    Optional<UssdSession> findBySessionIdAndStatus(
        String sessionId,
        UssdSession.SessionStatus status
    );

    /**
     * Find any session (active or not) by session ID.
     */
    Optional<UssdSession> findBySessionId(String sessionId);
}
