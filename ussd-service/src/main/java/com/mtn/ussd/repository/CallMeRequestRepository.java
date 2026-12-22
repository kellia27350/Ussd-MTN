package com.mtn.ussd.repository;

import com.mtn.ussd.model.CallMeRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Database gateway for the call_me_requests table.
 * Each row is one call-me request submitted by a user.
 */
@Repository
public interface CallMeRequestRepository extends JpaRepository<CallMeRequest, Long> {
}
