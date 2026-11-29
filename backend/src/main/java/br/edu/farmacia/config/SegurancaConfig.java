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

  // Os quatro perfis, do jeito que chegam no token (campo "scope").
  private static final String AUXILIAR = "SCOPE_AUXILIAR";
  private static final String FARMACEUTICO = "SCOPE_FARMACEUTICO";
  private static final String FARMACEUTICO_RT = "SCOPE_FARMACEUTICO_RT";
  private static final String ADMINISTRADOR = "SCOPE_ADMINISTRADOR";

  // Quem pode chamar o quê. Tudo fechado por padrão.
  // A ordem importa: vale a primeira regra que combinar com o pedido.
  @Bean
  SecurityFilterChain regrasDeAcesso(HttpSecurity http) throws Exception {
    http.csrf(csrf -> csrf.disable())
        .sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(pedidos ->
            pedidos
                .dispatcherTypeMatchers(DispatcherType.ERROR)
                .permitAll()
                // Abertos, sem token: login, saúde, métricas e documentação da API.
                .requestMatchers(HttpMethod.POST, "/api/login")
                .permitAll()
                .requestMatchers("/actuator/health", "/actuator/prometheus")
                .permitAll()
                .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**")
                .permitAll()
                // Telas (pasta static): arquivos abertos; os dados só saem pela API, com token.
                .requestMatchers("/", "/*.html", "/css/**", "/js/**")
                .permitAll()
                // Contas de usuário: Farmacêutico RT e Administrador.
                .requestMatchers("/api/usuarios/**")
                .hasAnyAuthority(FARMACEUTICO_RT, ADMINISTRADOR)
                // Estorno: só o Farmacêutico RT.
                .requestMatchers(HttpMethod.POST, "/api/movimentacoes/*/estornos")
                .hasAuthority(FARMACEUTICO_RT)
                // Entrada, saída, histórico e alertas: os três perfis do estoque.
                .requestMatchers("/api/movimentacoes/**", "/api/alertas")
                .hasAnyAuthority(AUXILIAR, FARMACEUTICO, FARMACEUTICO_RT)
                // Produtos e lotes: consultar, os três perfis do estoque.
                .requestMatchers(HttpMethod.GET, "/api/produtos/**", "/api/lotes/**")
                .hasAnyAuthority(AUXILIAR, FARMACEUTICO, FARMACEUTICO_RT)
                // Produtos e lotes: cadastrar, alterar e desativar, Farmacêutico e RT.
                .requestMatchers("/api/produtos/**", "/api/lotes/**")
                .hasAnyAuthority(FARMACEUTICO, FARMACEUTICO_RT)
                // Todo o resto: qualquer usuário logado.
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
