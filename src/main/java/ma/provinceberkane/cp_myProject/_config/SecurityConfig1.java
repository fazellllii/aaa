// package ma.provinceberkane.cp_myProject._config;

// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import
// org.springframework.security.config.annotation.web.builders.HttpSecurity;
// import org.springframework.security.web.SecurityFilterChain;

// @Configuration
// public class SecurityConfig1 {

// @Bean
// public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
// http
// // 1. Désactiver CSRF car les tokens JWT sont auto-contenus
// .csrf(csrf -> csrf.disable())

// // 2. Définir les règles d'autorisation
// .authorizeHttpRequests(authorize -> authorize
// // Les endpoints sous /api/secured nécessitent une authentification
// .requestMatchers("api/cp-my-project/**").authenticated()
// // Les autres endpoints (comme /api/public) sont accessibles à tous
// .anyRequest().permitAll())

// // 3. Activer la validation du token OAuth2
// .oauth2ResourceServer(oauth2 -> oauth2
// .jwt(jwt -> {
// }) // Utilise la configuration JWT de l'application.yml
// );

// return http.build();
// }
// }
