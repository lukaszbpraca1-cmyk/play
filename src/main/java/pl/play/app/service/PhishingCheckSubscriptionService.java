package pl.play.app.service;

import pl.play.app.entity.PhishingCheckSubscription;
import pl.play.app.repository.PhishingCheckSubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class PhishingCheckSubscriptionService {

    private final PhishingCheckSubscriptionRepository phishingCheckSubscriptionRepository;

    public boolean hasActiveAntiPhishingSubscription(String phoneNumber) {
        return phishingCheckSubscriptionRepository.findByPhoneNumber(phoneNumber)
                .filter(PhishingCheckSubscription::isActive)
                .isPresent();
    }

    @Transactional
    public void enablePhishingProtection(String phoneNumber) {
        PhishingCheckSubscription subscription = phishingCheckSubscriptionRepository.findByPhoneNumber(phoneNumber)
                .orElseGet(() -> {
                    PhishingCheckSubscription newSubscription = new PhishingCheckSubscription();
                    newSubscription.setPhoneNumber(phoneNumber);
                    return newSubscription;
                });

        subscription.setActive(true);
        subscription.setActivatedAt(LocalDateTime.now());

        phishingCheckSubscriptionRepository.save(subscription);
        log.info("Phishing protection enabled for phone number: {}", phoneNumber);
    }

    @Transactional
    public void disablePhishingProtection(String phoneNumber) {
        phishingCheckSubscriptionRepository.findByPhoneNumber(phoneNumber)
                .ifPresent(subscription -> {
                    subscription.setActive(false);
                    subscription.setDeactivatedAt(LocalDateTime.now());
                    phishingCheckSubscriptionRepository.save(subscription);
                    log.info("Phishing protection disabled for phone number: {}", phoneNumber);
                });
    }

}
