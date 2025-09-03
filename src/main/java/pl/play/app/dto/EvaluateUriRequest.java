package pl.play.app.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EvaluateUriRequest {
    private String uri;
    private List<ThreatType> threatTypes;
    private Boolean allowScan;
}
