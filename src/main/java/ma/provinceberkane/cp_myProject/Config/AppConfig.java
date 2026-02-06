package ma.provinceberkane.cp_myProject.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Application configuration for REST clients.
 * 
 * NOTE: CORS is handled ONLY by the API Gateway.
 * Do NOT add CorsFilter here as it causes duplicate 'Access-Control-Allow-Origin' 
 * headers which browsers reject.
 * 
 * @see gateway application.yml globalcors configuration
 */
@Configuration
public class AppConfig {

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }

    @Bean
    public WebClient webClient(WebClient.Builder builder) {
        return builder.build();
    }
}
