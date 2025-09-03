package pl.play.app.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import pl.play.app.dto.EvaluateUriRequest;
import pl.play.app.dto.EvaluateUriResponse;

/**
 * Consider using Google Web Risk Client Service
 */
@FeignClient(
        name = "webRiskClient",
        url = "${webrisk.api.url:https://webrisk.googleapis.com/v1eap1}"
)
public interface WebRiskClient {

    @PostMapping(":evaluateUri")
    EvaluateUriResponse evaluateUri(
            @RequestParam(value = "key", required = false) String apiKey,
            @RequestBody EvaluateUriRequest request
    );
}
