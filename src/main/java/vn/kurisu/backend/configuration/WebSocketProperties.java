package vn.kurisu.backend.configuration;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "app.websocket")
public class WebSocketProperties {

    @NotBlank
    private String endpoint = "/ws";

    @NotBlank
    private String appDestinationPrefix = "/app";

    @NotBlank
    private String topicPrefix = "/topic";

    @NotEmpty
    private List<String> allowedOriginPatterns = List.of("*");
}
