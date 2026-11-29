package br.edu.farmacia.config;

import jakarta.servlet.DispatcherType;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SegurancaConfig {

  // Quem pode chamar o quê. Tudo fechado por padrão; só o login abre sem token.
  @Bean
  SecurityFilterChain regrasDeAcesso(HttpSecurity http) throws Exception {
    http.csrf(csrf -> csrf.disable())
        .sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(pedidos ->
            pedidos
                .dispatcherTypeMatchers(DispatcherType.ERROR)
                .permitAll()
                .requestMatchers(HttpMethod.POST, "/api/login")
                .permitAll()
                .requestMatchers("/api/usuarios/**")
                .hasAnyAuthority("SCOPE_FARMACEUTICO_RT", "SCOPE_ADMINISTRADOR")
                .anyRequest()
                .authenticated())
        .oauth2ResourceServer(token -> token.jwt(Customizer.withDefaults()));
    return http.build();
  }

  // Transforma a senha em hash BCrypt (custo 10, o padrão) e confere a senha no login.
  @Bean
  PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  // Assina os tokens que o login entrega.
  @Bean
  JwtEncoder jwtEncoder(@Value("${farmacia.jwt.segredo}") String segredo) {
    return NimbusJwtEncoder.withSecretKey(chave(segredo)).algorithm(MacAlgorithm.HS256).build();
  }

  // Confere a assinatura e a validade do token que chega em cada pedido.
  @Bean
  JwtDecoder jwtDecoder(@Value("${farmacia.jwt.segredo}") String segredo) {
    return NimbusJwtDecoder.withSecretKey(chave(segredo)).macAlgorithm(MacAlgorithm.HS256).build();
  }

  private static SecretKey chave(String segredo) {
    return new SecretKeySpec(segredo.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
  }
}
