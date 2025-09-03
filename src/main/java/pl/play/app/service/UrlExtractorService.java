package pl.play.app.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
public class UrlExtractorService {

    private static final String URL_REGEX = "(?i)\\b(https?://|www\\.)[\\w-]+(?:\\.[\\w-]+)+([\\w.,@?^=%&:/~+#-]*[\\w@?^=%&/~+#-])?";

    private static final Pattern URL_PATTERN = Pattern.compile(URL_REGEX);

    public List<String> extractUrls(String content) {
        if (content == null || content.isEmpty()) {
            return List.of();
        }

        List<String> extractedUrls = new ArrayList<>();
        Matcher matcher = URL_PATTERN.matcher(content);

        while (matcher.find()) {
            String url = matcher.group();
            extractedUrls.add(url);
            log.debug("Extracted url: {}", url);
        }

        return extractedUrls;
    }
}
