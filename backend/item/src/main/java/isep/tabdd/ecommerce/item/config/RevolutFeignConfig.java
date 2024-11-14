package isep.tabdd.ecommerce.item.config;

import feign.RequestInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;

@Configuration
@RequiredArgsConstructor
public class RevolutFeignConfig {

    private final RevolutProperties revolutProperties;

    @Bean
    public RequestInterceptor requestInterceptor() {
        return requestTemplate -> {
            String apiKey = revolutProperties.getApiKey();

            requestTemplate.header("Authorization", "Bearer " + apiKey);
            requestTemplate.header("Revolut-Api-Version", revolutProperties.getApiVersion());
            requestTemplate.header("Content-Type", MediaType.APPLICATION_JSON_VALUE);
        };
    }

}
