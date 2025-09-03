package pl.play.app.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import pl.play.app.client.WebRiskClient;
import pl.play.app.dto.ConfidenceLevel;
import pl.play.app.dto.EvaluateUriRequest;
import pl.play.app.dto.EvaluateUriResponse;
import pl.play.app.dto.ThreatType;
import pl.play.app.entity.PhishingUrl;
import pl.play.app.repository.PhishingUrlRepository;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Set;

import static pl.play.app.dto.ConfidenceLevel.EXTREMELY_HIGH;
import static pl.play.app.dto.ConfidenceLevel.HIGH;
import static pl.play.app.dto.ConfidenceLevel.HIGHER;
import static pl.play.app.dto.ConfidenceLevel.MEDIUM;
import static pl.play.app.dto.ConfidenceLevel.VERY_HIGH;

@Slf4j
@Service
@RequiredArgsConstructor
public class PhishingDetectionService {

    private final PhishingUrlRepository phishingUrlRepository;
    private final WebRiskClient webRiskClient;

    @Value("${webrisk.api.key:}")
    private String apiKey;

    private static final List<ThreatType> PHISHING_THREAT_TYPES = List.of(ThreatType.SOCIAL_ENGINEERING);
    private static final Set<ConfidenceLevel> CONFIDENCE_LEVELS_CONSIDERED_PHISHING = Set.of(
            MEDIUM,
            HIGH,
            HIGHER,
            VERY_HIGH,
            EXTREMELY_HIGH
    );

    public boolean isPhishingUrl(String url) {
        if (url == null || url.isBlank()) {
            return false;
        }

        final String normalized = url.trim();

        // check cached results first
        if (phishingUrlRepository.existsByUrl(normalized)) {
            return true;
        }

        String domain = extractDomainSafe(normalized);
        if (!domain.isBlank() && phishingUrlRepository.existsByDomain(domain)) {
            return true;
        }

        // no cached result, call Web Risk API
        EvaluateUriRequest request = EvaluateUriRequest.builder()
                .uri(normalized)
                .threatTypes(PHISHING_THREAT_TYPES)
                .allowScan(Boolean.TRUE)
                .build();

        try {
            EvaluateUriResponse response = webRiskClient.evaluateUri(emptyToNull(apiKey), request);
            boolean phishing = isPhishing(response);
            if (phishing) {
                cachePhishingUrl(normalized, domain);
                log.info("URL marked as phishing and cached: {}", normalized);
            }
            return phishing;
        } catch (Exception e) {
            log.error("Error while checking URL with Web Risk API for URL {}", normalized, e);
            return false;
        }
    }

    private String extractDomainSafe(String url) {
        try {
            URI uri = new URI(url);
            String host = uri.getHost();
            if (host == null) {
                return "";
            }
            return host.startsWith("www.") ? host.substring(4) : host;
        } catch (URISyntaxException e) {
            return "";
        }
    }

    private String emptyToNull(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }

    private boolean isPhishing(EvaluateUriResponse response) {
        return response.getScores().stream()
                .anyMatch(threat -> PHISHING_THREAT_TYPES.contains(threat.getThreatType())
                        && CONFIDENCE_LEVELS_CONSIDERED_PHISHING.contains(threat.getConfidenceLevel()));
    }

    private void cachePhishingUrl(String url, String domain) {
        PhishingUrl phishingUrl = new PhishingUrl();
        phishingUrl.setUrl(url);
        phishingUrl.setDomain(domain);
        phishingUrlRepository.save(phishingUrl);

        log.info("Cached phishing URL: {} and domain: {}", url, domain);
    }
}
