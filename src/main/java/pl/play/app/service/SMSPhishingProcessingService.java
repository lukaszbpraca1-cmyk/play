package pl.play.app.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.play.app.entity.SMS;
import pl.play.app.entity.SMSPhishingStatus;
import pl.play.app.repository.SMSRepository;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SMSPhishingProcessingService {

    private final SMSRepository smsRepository;
    private final PhishingCheckSubscriptionService phishingCheckSubscriptionService;
    private final UrlExtractorService urlExtractorService;
    private final PhishingDetectionService phishingDetectionService;

    @Transactional
    public SMS processSMS(SMS sms) {
        log.debug("Processing SMS ID: {}", sms.getId());

        String content = sms.getMessage().trim();

        if (isSubscriptionCommand(content)) {
            return processSubscriptionCommand(sms, content);
        }

        if (!phishingCheckSubscriptionService.hasActiveAntiPhishingSubscription(sms.getRecipient())) {
            return markAsNotChecked(sms);
        }

        return processRegularSMS(sms);
    }

    private boolean isSubscriptionCommand(String content) {
        return "START".equalsIgnoreCase(content) || "STOP".equalsIgnoreCase(content);
    }

    private SMS processSubscriptionCommand(SMS sms, String content) {
        if ("START".equalsIgnoreCase(content)) {
            phishingCheckSubscriptionService.enablePhishingProtection(sms.getSender());
            log.info("Enabled phishing protection for phone number: {}", sms.getSender());
        } else { // STOP command
            phishingCheckSubscriptionService.disablePhishingProtection(sms.getSender());
            log.info("Disabled phishing protection for phone number: {}", sms.getSender());
        }

        sms.setPhishingStatus(SMSPhishingStatus.SAFE);
        return smsRepository.save(sms);
    }

    private SMS processRegularSMS(SMS sms) {
        List<String> urls = urlExtractorService.extractUrls(sms.getMessage());

        if (urls.isEmpty()) {
            return markAsSafe(sms);
        }

        boolean hasPhishingUrl = checkForPhishingUrls(urls);

        if (hasPhishingUrl) {
            return markAsUnsafe(sms);
        } else {
            return markAsSafe(sms);
        }
    }

    private boolean checkForPhishingUrls(List<String> urls) {
        for (String url : urls) {
            if (phishingDetectionService.isPhishingUrl(url)) {
                return true;
            }
        }
        return false;
    }

    private SMS markAsNotChecked(SMS sms) {
        sms.setPhishingStatus(SMSPhishingStatus.NOT_CHECKED);
        log.debug("SMS ID {} marked as not checked", sms.getId());
        return smsRepository.save(sms);
    }

    private SMS markAsSafe(SMS sms) {
        sms.setPhishingStatus(SMSPhishingStatus.SAFE);
        log.debug("SMS ID {} marked as safe", sms.getId());
        return smsRepository.save(sms);
    }

    private SMS markAsUnsafe(SMS sms) {
        sms.setPhishingStatus(SMSPhishingStatus.UNSAFE);
        log.debug("SMS ID {} marked as unsafe", sms.getId());
        return smsRepository.save(sms);
    }
}
