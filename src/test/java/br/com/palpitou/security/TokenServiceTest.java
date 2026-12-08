package br.com.palpitou.security;

import br.com.palpitou.entity.User;
import br.com.palpitou.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class TokenServiceTest {

    @InjectMocks
    private TokenService tokenService;

    @BeforeEach
    void setUp() {
        // Injeta a propriedade 'secret' via ReflectionTestUtils já que o @Value do Spring não é processado em testes unitários puros com Mockito
        ReflectionTestUtils.setField(tokenService, "secret", "palpitou-api-chave-secreta-jwt-super-segura-123456");
    }

    @Test
    public void deveGerarEValidarTokenComSucesso() {
        // ARRANGE
        User user = new User();
        user.setId(1L);
        user.setEmail("teste@email.com");
        user.setRole(Role.USER);

        // ACT
        String token = tokenService.gerarToken(user);
        assertNotNull(token);

        String emailExtraido = tokenService.validarToken(token);

        // ASSERT
        assertEquals("teste@email.com", emailExtraido);
    }

    @Test
    public void deveLancarExcecaoQuandoTokenForInvalido() {
        // ARRANGE
        String tokenInvalido = "token.invalido.jwt";

        // ACT & ASSERT
        assertThrows(Exception.class, () -> {
            tokenService.validarToken(tokenInvalido);
        });
    }
}
