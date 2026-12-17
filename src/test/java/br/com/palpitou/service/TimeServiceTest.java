package br.com.palpitou.service;

import br.com.palpitou.dto.request.TimeRequest;
import br.com.palpitou.dto.response.TimeResponse;
import br.com.palpitou.entity.Time;
import br.com.palpitou.exception.BusinessRuleException;
import br.com.palpitou.exception.ResourceNotFoundException;
import br.com.palpitou.mapper.TimeMapper;
import br.com.palpitou.repository.TimeRepository;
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
public class TimeServiceTest {

    @Mock
    private TimeRepository timeRepository;

    @Mock
    private TimeMapper timeMapper;

    @InjectMocks
    private TimeService timeService;

    @Test
    public void deveSalvarTimeComSucesso() {
        // ARRANGE: Configuração de requisição e entidade válida
        TimeRequest request = new TimeRequest("Flamengo", "escudo.png", "FLA");
        Time time = new Time();
        time.setId(1L);
        time.setNome("Flamengo");
        time.setEscudo("escudo.png");
        time.setSigla("FLA");

        TimeResponse responseEsperado = new TimeResponse(1L, "Flamengo", "escudo.png", "FLA");

        when(timeRepository.existsByNome("Flamengo")).thenReturn(false);
        when(timeMapper.toEntity(request)).thenReturn(time);
        when(timeRepository.save(time)).thenReturn(time);
        when(timeMapper.toResponse(time)).thenReturn(responseEsperado);

        // ACT: Execução do salvamento
        TimeResponse response = timeService.salvar(request);

        // ASSERT: Validação do resultado retornado
        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("Flamengo", response.nome());
        assertEquals("FLA", response.sigla());
    }

    @Test
    public void deveLancarBusinessRuleExceptionQuandoNomeTimeJaExistir() {
        // ARRANGE: Nome de time duplicado
        TimeRequest request = new TimeRequest("Flamengo", "escudo.png", "FLA");

        when(timeRepository.existsByNome("Flamengo")).thenReturn(true);

        // ACT & ASSERT: Validação de exceção de regra de negócio
        BusinessRuleException exception = assertThrows(BusinessRuleException.class, () -> {
            timeService.salvar(request);
        });

        assertEquals("Time já cadastrado.", exception.getMessage());
        verify(timeRepository, never()).save(any());
    }

    @Test
    public void deveBuscarTimePorIdComSucesso() {
        // ARRANGE: Time existente
        Long id = 1L;
        Time time = new Time();
        time.setId(id);
        time.setNome("Palmeiras");
        time.setEscudo("palmeiras.png");
        time.setSigla("PAL");

        TimeResponse responseEsperado = new TimeResponse(id, "Palmeiras", "palmeiras.png", "PAL");

        when(timeRepository.findById(id)).thenReturn(Optional.of(time));
        when(timeMapper.toResponse(time)).thenReturn(responseEsperado);

        // ACT: Busca por ID
        TimeResponse response = timeService.buscar(id);

        // ASSERT: Verificação de dados
        assertNotNull(response);
        assertEquals(id, response.id());
        assertEquals("Palmeiras", response.nome());
    }

    @Test
    public void deveLancarResourceNotFoundExceptionQuandoTimeNaoExistir() {
        // ARRANGE: ID inexistente
        Long id = 99L;
        when(timeRepository.findById(id)).thenReturn(Optional.empty());

        // ACT & ASSERT: Exceção de recurso não encontrado
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            timeService.buscar(id);
        });

        assertEquals("Time não encontrado!", exception.getMessage());
    }

    @Test
    public void deveListarTodosOsTimes() {
        // ARRANGE: Lista de times cadastrados
        Time time = new Time();
        time.setId(1L);
        time.setNome("São Paulo");

        TimeResponse response = new TimeResponse(1L, "São Paulo", "spfc.png", "SAO");

        when(timeRepository.findAll()).thenReturn(List.of(time));
        when(timeMapper.toResponse(time)).thenReturn(response);

        // ACT: Listagem geral
        List<TimeResponse> lista = timeService.listarTodos();

        // ASSERT: Conferência da lista
        assertNotNull(lista);
        assertEquals(1, lista.size());
        assertEquals("São Paulo", lista.get(0).nome());
    }

    @Test
    public void deveAtualizarTimeComSucesso() {
        // ARRANGE: Atualização de dados do time
        Long id = 1L;
        TimeRequest request = new TimeRequest("Flamengo RJ", "fla.png", "FLA");
        Time time = new Time();
        time.setId(id);
        time.setNome("Flamengo");

        TimeResponse responseEsperado = new TimeResponse(id, "Flamengo RJ", "fla.png", "FLA");

        when(timeRepository.findById(id)).thenReturn(Optional.of(time));
        when(timeRepository.existsByNome("Flamengo RJ")).thenReturn(false);
        when(timeRepository.save(time)).thenReturn(time);
        when(timeMapper.toResponse(time)).thenReturn(responseEsperado);

        // ACT: Atualizar
        TimeResponse response = timeService.atualizar(id, request);

        // ASSERT: Validar resposta atualizada
        assertNotNull(response);
        assertEquals("Flamengo RJ", response.nome());
        assertEquals("fla.png", response.escudo());
    }

    @Test
    public void deveDeletarTimeComSucesso() {
        // ARRANGE: Time existente para deleção
        Long id = 1L;
        Time time = new Time();
        time.setId(id);

        when(timeRepository.findById(id)).thenReturn(Optional.of(time));
        doNothing().when(timeRepository).delete(time);

        // ACT & ASSERT: Excluir sem erros
        assertDoesNotThrow(() -> {
            timeService.delete(id);
        });

        verify(timeRepository, times(1)).delete(time);
    }
}
