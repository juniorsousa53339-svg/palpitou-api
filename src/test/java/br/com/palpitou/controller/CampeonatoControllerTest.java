package br.com.palpitou.controller;

import br.com.palpitou.dto.request.CampeonatoRequest;
import br.com.palpitou.dto.response.CampeonatoResponse;
import br.com.palpitou.enums.StatusGlobal;
import br.com.palpitou.exception.GlobalExceptionHandler;
import br.com.palpitou.service.CampeonatoService;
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

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class CampeonatoControllerTest {

    private MockMvc mockMvc;

    @Mock
    private CampeonatoService campeonatoService;

    @InjectMocks
    private CampeonatoController campeonatoController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    public void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(campeonatoController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("Deve listar todos os campeonatos com sucesso")
    public void deveListarCampeonatosComSucesso() throws Exception {
        // ARRANGE: Mock do retorno da listagem de campeonatos
        CampeonatoResponse campeonatoResponse = new CampeonatoResponse(1L, "Brasileirão 2026", 2026, StatusGlobal.ABERTA);
        when(campeonatoService.listarTodos()).thenReturn(List.of(campeonatoResponse));

        // ACT & ASSERT: Executa GET /campeonatos e valida que retorna 200 OK e a lista contendo o campeonato
        mockMvc.perform(get("/campeonatos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Brasileirão 2026"))
                .andExpect(jsonPath("$[0].temporada").value(2026));
    }

    @Test
    @DisplayName("Deve salvar campeonato com sucesso")
    public void deveSalvarCampeonatoComSucesso() throws Exception {
        // ARRANGE: Prepara o request e o response mockado
        CampeonatoRequest request = new CampeonatoRequest("Campeonato Paulista", 2026, StatusGlobal.ABERTA);
        CampeonatoResponse response = new CampeonatoResponse(1L, "Campeonato Paulista", 2026, StatusGlobal.ABERTA);

        when(campeonatoService.salvar(any(CampeonatoRequest.class))).thenReturn(response);

        // ACT & ASSERT: Envia POST /campeonatos e valida status 200 OK
        mockMvc.perform(post("/campeonatos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Campeonato Paulista"));
    }

    @Test
    @DisplayName("Deve retornar Bad Request ao tentar salvar campeonato com dados inválidos")
    public void deveRetornarBadRequestQuandoCampeonatoInvalido() throws Exception {
        // ARRANGE: Request com campos em branco / temporada inválida (< 2000) e status nulo
        CampeonatoRequest request = new CampeonatoRequest("", 1999, null);

        // ACT & ASSERT: Valida que a API rejeita com 400 Bad Request
        mockMvc.perform(post("/campeonatos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
