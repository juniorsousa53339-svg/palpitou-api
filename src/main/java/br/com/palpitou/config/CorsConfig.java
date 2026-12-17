package br.com.palpitou.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class CorsConfig {

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // Libera explicitamente o front-end Angular rodando na porta 4200
        configuration.setAllowedOrigins(List.of("http://localhost:4200"));
        // Permite os métodos HTTP padrão utilizados pela aplicação
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        // Permite cabeçalhos essenciais, incluindo Authorization para o token JWT
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        // Permite envio de credenciais e cabeçalhos de autorização
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // Aplica as regras de CORS para todas as rotas da API
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
