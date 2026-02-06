// package ma.provinceberkane.cp_myProject._config;

// import lombok.RequiredArgsConstructor;
// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.http.HttpHeaders;
// import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
// import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
// import org.springframework.security.config.web.server.ServerHttpSecurity;
// import org.springframework.security.web.server.SecurityWebFilterChain;
// import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;
// import org.springframework.web.cors.CorsConfiguration;
// import org.springframework.web.cors.reactive.CorsConfigurationSource;
// import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

// import java.util.Arrays;
// import java.util.List;

// @Configuration
// @EnableWebFluxSecurity
// @EnableMethodSecurity
// @RequiredArgsConstructor
// public class SecurityConfig {

//     private final JwtAuthConverter jwtAuthConverter;

//     @Bean
//     public SecurityWebFilterChain spSecurityWebFilterChain(ServerHttpSecurity http) {
//         http.csrf(ServerHttpSecurity.CsrfSpec::disable).authorizeExchange((exchanges) -> exchanges
//                 .pathMatchers("/api/cp-my-project/**").permitAll()
//                 .pathMatchers("/webjars/swagger-ui/**").permitAll()
//                 .pathMatchers("/doc").permitAll().pathMatchers("/v3/api-docs/**").permitAll()
//                 .anyExchange().authenticated());
//         http.oauth2ResourceServer((oauth2) -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthConverter)));

//         http.securityContextRepository(NoOpServerSecurityContextRepository.getInstance());

//         http.cors(corsSpec -> corsSpec.configurationSource(corsConfigurationSource())); // todo: comment before build
//         return http.build();
//     }

//     private CorsConfigurationSource corsConfigurationSource() {
//         CorsConfiguration configuration = new CorsConfiguration();
//         configuration.setAllowedOrigins(List.of("*"));
//         configuration.setAllowedMethods(List.of("*"));
//         configuration.setAllowedHeaders(Arrays.asList(HttpHeaders.AUTHORIZATION, HttpHeaders.CONTENT_TYPE));
//         UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
//         source.registerCorsConfiguration("/**", configuration);
//         return source;
//     }
// }