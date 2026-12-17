package br.com.palpitou.controller;

import br.com.palpitou.dto.request.LoginRequest;
import br.com.palpitou.dto.response.LoginResponse;
import br.com.palpitou.exception.GlobalExceptionHandler;
import br.com.palpitou.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class AuthControllerTest {

    private MockMvc mockMvc;

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    public void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(authController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("Deve realizar login com sucesso e retornar token JWT (200 OK)")
    public void deveRealizarLoginComSucesso() throws Exception {
        // ARRANGE: Prepara a requisição de login e o mock do serviço de autenticação
        LoginRequest request = new LoginRequest("admin@palpitou.com.br", "123456");
        LoginResponse responseMock = new LoginResponse("mocked-jwt-token-xyz");

        when(authService.login(any(LoginRequest.class))).thenReturn(responseMock);

        // ACT & ASSERT: Executa a requisição POST para /auth/login e valida o status 200 e o token retornado
        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("mocked-jwt-token-xyz"));
    }

    @Test
    @DisplayName("Deve retornar Bad Request (400) ao tentar logar com dados inválidos/em branco")
    public void deveRetornarBadRequestQuandoLoginInvalido() throws Exception {
        // ARRANGE: Envia um request com e-mail em branco violando as validações (@NotBlank)
        LoginRequest request = new LoginRequest("", "");

        // ACT & ASSERT: Valida que a API rejeita com status 400 Bad Request
        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
