// package ma.provinceberkane.cp_myProject._config;

// import org.springframework.security.oauth2.jwt.Jwt;
// import
// org.springframework.security.core.context.ReactiveSecurityContextHolder;
// import org.springframework.stereotype.Service;
// import reactor.core.publisher.Mono;

// @Service
// public class UserService {

// public Mono<String> getSubFromToken() {
// return ReactiveSecurityContextHolder.getContext()
// .map(securityContext -> securityContext.getAuthentication())
// .filter(auth -> auth.getPrincipal() instanceof Jwt)
// .map(auth -> (Jwt) auth.getPrincipal())
// .map(jwt -> jwt.getSubject());
// }
// }
