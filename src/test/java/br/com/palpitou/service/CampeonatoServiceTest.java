package br.com.palpitou.service;

import br.com.palpitou.dto.request.CampeonatoRequest;
import br.com.palpitou.dto.response.CampeonatoResponse;
import br.com.palpitou.entity.Campeonato;
import br.com.palpitou.enums.StatusGlobal;
import br.com.palpitou.exception.BusinessRuleException;
import br.com.palpitou.exception.ResourceNotFoundException;
import br.com.palpitou.mapper.CampeonatoMapper;
import br.com.palpitou.repository.CampeonatoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CampeonatoServiceTest {

    @Mock
    private CampeonatoRepository campeonatoRepository;

    @Mock
    private CampeonatoMapper campeonatoMapper;

    @InjectMocks
    private CampeonatoService campeonatoService;

    @Test
    public void deveSalvarCampeonatoComSucesso() {
        // ARRANGE: Configuração do cenário de teste (entradas e mocks)
        CampeonatoRequest request = new CampeonatoRequest("Brasileirão", 2026, StatusGlobal.ABERTA);
        Campeonato campeonato = new Campeonato();
        campeonato.setId(1L);
        campeonato.setNome("Brasileirão");
        campeonato.setTemporada(2026);
        campeonato.setStatus(StatusGlobal.ABERTA);

        CampeonatoResponse responseEsperado = new CampeonatoResponse(1L, "Brasileirão", 2026, StatusGlobal.ABERTA);

        when(campeonatoRepository.existsByNome("Brasileirão")).thenReturn(false);
        when(campeonatoMapper.toEntity(request)).thenReturn(campeonato);
        when(campeonatoRepository.save(campeonato)).thenReturn(campeonato);
        when(campeonatoMapper.toResponse(campeonato)).thenReturn(responseEsperado);

        // ACT: Execução do método testado
        CampeonatoResponse response = campeonatoService.salvar(request);

        // ASSERT: Verificação dos resultados obtidos
        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("Brasileirão", response.nome());
        assertEquals(2026, response.temporada());
        assertEquals(StatusGlobal.ABERTA, response.status());
    }

    @Test
    public void deveLancarBusinessRuleExceptionQuandoNomeCampeonatoJaExistir() {
        // ARRANGE: Tentativa de salvar campeonato com nome já cadastrado
        CampeonatoRequest request = new CampeonatoRequest("Brasileirão", 2026, StatusGlobal.ABERTA);

        when(campeonatoRepository.existsByNome("Brasileirão")).thenReturn(true);

        // ACT & ASSERT: Verifica se a exceção de regra de negócio é lançada
        BusinessRuleException exception = assertThrows(BusinessRuleException.class, () -> {
            campeonatoService.salvar(request);
        });

        assertEquals("Campeonato já cadastrado.", exception.getMessage());
        verify(campeonatoRepository, never()).save(any());
    }

    @Test
    public void deveBuscarCampeonatoPorIdComSucesso() {
        // ARRANGE: Campeonato existente no banco
        Long id = 1L;
        Campeonato campeonato = new Campeonato();
        campeonato.setId(id);
        campeonato.setNome("Paulistão");
        campeonato.setTemporada(2026);
        campeonato.setStatus(StatusGlobal.EM_ANDAMENTO);

        CampeonatoResponse responseEsperado = new CampeonatoResponse(id, "Paulistão", 2026, StatusGlobal.EM_ANDAMENTO);

        when(campeonatoRepository.findById(id)).thenReturn(Optional.of(campeonato));
        when(campeonatoMapper.toResponse(campeonato)).thenReturn(responseEsperado);

        // ACT: Busca pelo ID
        CampeonatoResponse response = campeonatoService.buscar(id);

        // ASSERT: Confirmação dos dados retornados
        assertNotNull(response);
        assertEquals(id, response.id());
        assertEquals("Paulistão", response.nome());
    }

    @Test
    public void deveLancarResourceNotFoundExceptionQuandoCampeonatoNaoExistir() {
        // ARRANGE: ID que não existe no repositório
        Long id = 99L;
        when(campeonatoRepository.findById(id)).thenReturn(Optional.empty());

        // ACT & ASSERT: Garante que ResourceNotFoundException é lançada
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            campeonatoService.buscar(id);
        });

        assertEquals("Campeonato não encontrado!", exception.getMessage());
    }

    @Test
    public void deveListarTodosOsCampeonatos() {
        // ARRANGE: Lista com campeonatos cadastrados
        Campeonato campeonato = new Campeonato();
        campeonato.setId(1L);
        campeonato.setNome("Brasileirão");

        CampeonatoResponse response = new CampeonatoResponse(1L, "Brasileirão", 2026, StatusGlobal.ABERTA);

        when(campeonatoRepository.findAll()).thenReturn(List.of(campeonato));
        when(campeonatoMapper.toResponse(campeonato)).thenReturn(response);

        // ACT: Listagem de todos
        List<CampeonatoResponse> lista = campeonatoService.listarTodos();

        // ASSERT: Verifica se retornou 1 item corretamente
        assertNotNull(lista);
        assertEquals(1, lista.size());
        assertEquals("Brasileirão", lista.get(0).nome());
    }

    @Test
    public void deveAtualizarCampeonatoComSucesso() {
        // ARRANGE: Dados para atualização
        Long id = 1L;
        CampeonatoRequest request = new CampeonatoRequest("Brasileirão 2026", 2026, StatusGlobal.EM_ANDAMENTO);
        Campeonato campeonato = new Campeonato();
        campeonato.setId(id);
        campeonato.setNome("Brasileirão");

        CampeonatoResponse responseEsperado = new CampeonatoResponse(id, "Brasileirão 2026", 2026, StatusGlobal.EM_ANDAMENTO);

        when(campeonatoRepository.findById(id)).thenReturn(Optional.of(campeonato));
        when(campeonatoRepository.existsByNome("Brasileirão 2026")).thenReturn(false);
        when(campeonatoRepository.save(campeonato)).thenReturn(campeonato);
        when(campeonatoMapper.toResponse(campeonato)).thenReturn(responseEsperado);

        // ACT: Atualização
        CampeonatoResponse response = campeonatoService.updateCamp(id, request);

        // ASSERT: Verifica atualização bem sucedida
        assertNotNull(response);
        assertEquals("Brasileirão 2026", response.nome());
        assertEquals(StatusGlobal.EM_ANDAMENTO, response.status());
    }

    @Test
    public void deveLancarBusinessRuleExceptionAoAtualizarComNomeExistente() {
        // ARRANGE: Atualizando com nome que já existe em outro registro
        Long id = 1L;
        CampeonatoRequest request = new CampeonatoRequest("Copa do Brasil", 2026, StatusGlobal.ABERTA);
        Campeonato campeonato = new Campeonato();
        campeonato.setId(id);

        when(campeonatoRepository.findById(id)).thenReturn(Optional.of(campeonato));
        when(campeonatoRepository.existsByNome("Copa do Brasil")).thenReturn(true);

        // ACT & ASSERT: Lança BusinessRuleException
        assertThrows(BusinessRuleException.class, () -> {
            campeonatoService.updateCamp(id, request);
        });
    }

    @Test
    public void deveDeletarCampeonatoComSucesso() {
        // ARRANGE: Campeonato existente para remoção
        Long id = 1L;
        Campeonato campeonato = new Campeonato();
        campeonato.setId(id);

        when(campeonatoRepository.findById(id)).thenReturn(Optional.of(campeonato));
        doNothing().when(campeonatoRepository).delete(campeonato);

        // ACT: Exclusão
        assertDoesNotThrow(() -> {
            campeonatoService.delete(id);
        });

        // ASSERT: Confirma que o método delete foi chamado no repositório
        verify(campeonatoRepository, times(1)).delete(campeonato);
    }
}
