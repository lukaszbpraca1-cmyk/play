package pl.play.app.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import pl.play.app.entity.SMS;
import pl.play.app.entity.SMSPhishingStatus;
import pl.play.app.repository.SMSRepository;

import java.util.List;

@Slf4j
@Component
@EnableScheduling
@RequiredArgsConstructor
public class SMSPhishingProcessingScheduler {

    private final SMSRepository smsRepository;
    private final SMSPhishingProcessingService smsPhishingProcessingService;

    @Value("${sms.processing.batch.size:100}")
    private int batchSize;

    @Value("${sms.processing.max.ids:100000}")
    private int maxIdsToProcess;

    @Scheduled(fixedDelayString = "${sms.processing.interval:5000}")
    public void processPendingSMSMessages() {
        log.info("Starting processing of pending SMS messages");

        // First, get the list of IDs to process
        List<Long> pendingSmsIds = smsRepository.findIdsByPhishingStatus(SMSPhishingStatus.PENDING, maxIdsToProcess);

        if (pendingSmsIds.isEmpty()) {
            log.info("No pending SMS messages to process");
            return;
        }

        log.info("Found {} SMS IDs to process", pendingSmsIds.size());

        // Process IDs in batches
        for (int i = 0; i < pendingSmsIds.size(); i += batchSize) {
            int endIndex = Math.min(i + batchSize, pendingSmsIds.size());
            List<Long> batchIds = pendingSmsIds.subList(i, endIndex);

            processBatch(batchIds);
        }

        log.info("Finished processing pending SMS messages");
    }

    private void processBatch(List<Long> smsIds) {
        log.info("Processing batch of {} SMS IDs", smsIds.size());

        // Get actual SMS objects for the batch
        List<SMS> smsBatch = smsRepository.findAllById(smsIds);

        // Filter only those that are still in PENDING status
        List<SMS> pendingSmsBatch = smsBatch.stream()
                .filter(sms -> SMSPhishingStatus.PENDING.equals(sms.getPhishingStatus()))
                .toList();

        if (pendingSmsBatch.size() < smsBatch.size()) {
            log.warn("{} SMS messages were already processed by another thread/instance",
                    smsBatch.size() - pendingSmsBatch.size());
        }

        for (SMS sms : pendingSmsBatch) {
            try {
                smsPhishingProcessingService.processSMS(sms);
            } catch (Exception e) {
                log.error("Error processing SMS ID {}: {}", sms.getId(), e.getMessage(), e);
                // we could think of limiting number of retries per SMS
            }
        }
    }
}
