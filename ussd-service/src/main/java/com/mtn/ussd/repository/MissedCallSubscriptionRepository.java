package com.mtn.ussd.repository;

import com.mtn.ussd.model.MissedCallSubscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Database gateway for the missed_call_subscriptions table.
 * One row per phone number — upserted on MC_ON / MC_OFF.
 */
@Repository
public interface MissedCallSubscriptionRepository extends JpaRepository<MissedCallSubscription, Long> {

    Optional<MissedCallSubscription> findByPhoneNumber(String phoneNumber);
}
