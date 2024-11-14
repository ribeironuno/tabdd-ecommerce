package isep.tabdd.ecommerce.item.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "revolut")
@Data
public class RevolutProperties {

    private String apiKey;

    private String webhookSignSecret;

    private String apiVersion;

    private String defaultKey;

}
