package pl.play.app.repository;

import pl.play.app.entity.PhishingCheckSubscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PhishingCheckSubscriptionRepository extends JpaRepository<PhishingCheckSubscription, String> {

    Optional<PhishingCheckSubscription> findByPhoneNumber(String phoneNumber);

}
