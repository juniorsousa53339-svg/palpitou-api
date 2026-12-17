package br.com.palpitou.controller;

import br.com.palpitou.dto.request.BolaoRequest;
import br.com.palpitou.dto.response.BolaoResponse;
import br.com.palpitou.enums.StatusGlobal;
import br.com.palpitou.exception.GlobalExceptionHandler;
import br.com.palpitou.service.BolaoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class BolaoControllerTest {

    private MockMvc mockMvc;

    @Mock
    private BolaoService bolaoService;

    @InjectMocks
    private BolaoController bolaoController;

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @BeforeEach
    public void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(bolaoController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("Deve listar todos os bolões com sucesso")
    public void deveListarBoloesComSucesso() throws Exception {
        // ARRANGE: Mock do retorno da listagem de bolões
        LocalDateTime inicio = LocalDateTime.now().plusDays(1);
        LocalDateTime fim = LocalDateTime.now().plusDays(10);
        BolaoResponse bolaoResponse = new BolaoResponse("Bolão da Copa", new BigDecimal("100.00"), inicio, fim, StatusGlobal.ABERTA);

        when(bolaoService.listarTodos()).thenReturn(List.of(bolaoResponse));

        // ACT & ASSERT: Executa GET /boloes e valida status 200 OK
        mockMvc.perform(get("/boloes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Bolão da Copa"))
                .andExpect(jsonPath("$[0].valorInscricao").value(100.00));
    }

    @Test
    @DisplayName("Deve criar bolão com sucesso")
    public void deveCriarBolaoComSucesso() throws Exception {
        // ARRANGE: Prepara requisição e resposta mockada
        LocalDateTime inicio = LocalDateTime.now().plusDays(1);
        LocalDateTime fim = LocalDateTime.now().plusDays(10);
        BolaoRequest request = new BolaoRequest("Bolão do Brasileirão", new BigDecimal("50.00"), inicio, fim, StatusGlobal.ABERTA, 1L);
        BolaoResponse response = new BolaoResponse("Bolão do Brasileirão", new BigDecimal("50.00"), inicio, fim, StatusGlobal.ABERTA);

        when(bolaoService.salvar(any(BolaoRequest.class))).thenReturn(response);

        // ACT & ASSERT: Envia POST /boloes e valida status 200 OK
        mockMvc.perform(post("/boloes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Bolão do Brasileirão"));
    }

    @Test
    @DisplayName("Deve retornar Bad Request ao tentar criar bolão com dados inválidos")
    public void deveRetornarBadRequestQuandoBolaoInvalido() throws Exception {
        // ARRANGE: Request com dados inválidos/nulos
        BolaoRequest request = new BolaoRequest("", null, null, null, null, null);

        // ACT & ASSERT: Valida que a API rejeita com 400 Bad Request
        mockMvc.perform(post("/boloes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
