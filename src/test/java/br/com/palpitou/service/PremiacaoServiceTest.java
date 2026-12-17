package br.com.palpitou.service;

import br.com.palpitou.dto.request.PremiacaoRequest;
import br.com.palpitou.dto.response.PremiacaoResponse;
import br.com.palpitou.entity.Bolao;
import br.com.palpitou.entity.Premiacao;
import br.com.palpitou.exception.ResourceNotFoundException;
import br.com.palpitou.mapper.PremiacaoMapper;
import br.com.palpitou.repository.BolaoRepository;
import br.com.palpitou.repository.PremiacaoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PremiacaoServiceTest {

    @Mock
    private PremiacaoRepository premiacaoRepository;

    @Mock
    private PremiacaoMapper premiacaoMapper;

    @Mock
    private BolaoRepository bolaoRepository;

    @InjectMocks
    private PremiacaoService premiacaoService;

    @Test
    public void deveSalvarPremiacaoComSucesso() {
        // ARRANGE: Bolão existente e requisição de premiação válida
        Long bolaoId = 1L;
        Bolao bolao = new Bolao();
        bolao.setId(bolaoId);

        PremiacaoRequest request = new PremiacaoRequest(1, new BigDecimal("1000.00"), "Campeão", bolaoId);
        Premiacao premiacao = new Premiacao();
        premiacao.setId(10L);
        premiacao.setPosicao(1);
        premiacao.setValor(new BigDecimal("1000.00"));
        premiacao.setDescricao("Campeão");
        premiacao.setBolao(bolao);

        PremiacaoResponse responseEsperado = new PremiacaoResponse(null, bolaoId, 1, new BigDecimal("1000.00"), "Campeão");

        when(bolaoRepository.findById(bolaoId)).thenReturn(Optional.of(bolao));
        when(premiacaoMapper.toEntity(request, bolao)).thenReturn(premiacao);
        when(premiacaoRepository.save(premiacao)).thenReturn(premiacao);
        when(premiacaoMapper.toResponse(premiacao)).thenReturn(responseEsperado);

        // ACT: Salvar premiação
        PremiacaoResponse response = premiacaoService.salvar(request);

        // ASSERT: Validar dados retornados
        assertNotNull(response);
        assertEquals(1, response.posicao());
        assertEquals(new BigDecimal("1000.00"), response.valor());
        assertEquals("Campeão", response.descricao());
        assertEquals(bolaoId, response.bolaoId());
    }

    @Test
    public void deveLancarResourceNotFoundExceptionAoSalvarComBolaoInexistente() {
        // ARRANGE: ID de bolão que não existe
        Long bolaoId = 99L;
        PremiacaoRequest request = new PremiacaoRequest(1, new BigDecimal("1000.00"), "Campeão", bolaoId);

        when(bolaoRepository.findById(bolaoId)).thenReturn(Optional.empty());

        // ACT & ASSERT: Lança exceção de recurso não encontrado
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            premiacaoService.salvar(request);
        });

        assertEquals("Bolão não encontrado!", exception.getMessage());
        verify(premiacaoRepository, never()).save(any());
    }

    @Test
    public void deveBuscarPremiacaoPorIdComSucesso() {
        // ARRANGE: Premiação existente
        Long id = 5L;
        Premiacao premiacao = new Premiacao();
        premiacao.setId(id);
        premiacao.setPosicao(2);
        premiacao.setValor(new BigDecimal("500.00"));
        premiacao.setDescricao("Vice-campeão");

        PremiacaoResponse responseEsperado = new PremiacaoResponse(null, 1L, 2, new BigDecimal("500.00"), "Vice-campeão");

        when(premiacaoRepository.findById(id)).thenReturn(Optional.of(premiacao));
        when(premiacaoMapper.toResponse(premiacao)).thenReturn(responseEsperado);

        // ACT: Buscar por ID
        PremiacaoResponse response = premiacaoService.buscar(id);

        // ASSERT: Validação
        assertNotNull(response);
        assertEquals(2, response.posicao());
        assertEquals("Vice-campeão", response.descricao());
    }

    @Test
    public void deveLancarResourceNotFoundExceptionQuandoPremiacaoNaoExistir() {
        // ARRANGE: ID inexistente
        Long id = 99L;
        when(premiacaoRepository.findById(id)).thenReturn(Optional.empty());

        // ACT & ASSERT
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            premiacaoService.buscar(id);
        });

        assertEquals("Premiação não encontrada!", exception.getMessage());
    }

    @Test
    public void deveListarTodasAsPremiacoes() {
        // ARRANGE: Lista de premiações
        Premiacao premiacao = new Premiacao();
        premiacao.setId(1L);
        premiacao.setDescricao("Campeão");

        PremiacaoResponse response = new PremiacaoResponse(null, 1L, 1, new BigDecimal("1000.00"), "Campeão");

        when(premiacaoRepository.findAll()).thenReturn(List.of(premiacao));
        when(premiacaoMapper.toResponse(premiacao)).thenReturn(response);

        // ACT: Listar todas
        List<PremiacaoResponse> lista = premiacaoService.listarTodos();

        // ASSERT: Verificar tamanho e conteúdo
        assertNotNull(lista);
        assertEquals(1, lista.size());
        assertEquals("Campeão", lista.get(0).descricao());
    }

    @Test
    public void deveDeletarPremiacaoComSucesso() {
        // ARRANGE: Premiação existente
        Long id = 1L;
        Premiacao premiacao = new Premiacao();
        premiacao.setId(id);

        when(premiacaoRepository.findById(id)).thenReturn(Optional.of(premiacao));
        doNothing().when(premiacaoRepository).delete(premiacao);

        // ACT & ASSERT: Deletar sem erro
        assertDoesNotThrow(() -> {
            premiacaoService.delete(id);
        });

        verify(premiacaoRepository, times(1)).delete(premiacao);
    }
}
