package ma.provinceberkane.cp_myProject._config;

import java.util.TimeZone;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

/**
 * Jackson configuration for date/time serialization.
 * 
 * NOTE: CORS is handled ONLY by the API Gateway.
 * Do NOT add WebMvcConfigurer with addCorsMappings here.
 * 
 * @see gateway application.yml globalcors configuration
 */
@Configuration
@SuppressWarnings("null")
public class JacksonConfig {
    @Bean
    public Jackson2ObjectMapperBuilder objectMapperBuilder() {
        return new Jackson2ObjectMapperBuilder()
                .timeZone(TimeZone.getTimeZone("UTC"))
                .simpleDateFormat("yyyy-MM-dd");
    }
}
