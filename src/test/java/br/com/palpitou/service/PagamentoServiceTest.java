package br.com.palpitou.service;

import br.com.palpitou.dto.request.PagamentoRequest;
import br.com.palpitou.dto.response.PagamentoResponse;
import br.com.palpitou.entity.Bolao;
import br.com.palpitou.entity.Pagamento;
import br.com.palpitou.entity.User;
import br.com.palpitou.enums.StatusPagamento;
import br.com.palpitou.mapper.PagamentoMapper;
import br.com.palpitou.repository.BolaoRepository;
import br.com.palpitou.repository.PagamentoRepository;
import br.com.palpitou.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.notNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PagamentoServiceTest {

    @Mock
    private PagamentoRepository pagamentoRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private BolaoRepository bolaoRepository;

    @Mock
    private PagamentoMapper pagamentoMapper;

    @InjectMocks
    private PagamentoService pagamentoService;

    @AfterEach
    void limparContextoDeSeguranca() {
        SecurityContextHolder.clearContext();
    }

    @Test
    public void deveSalvarPagamentoComSucesso() {
        // ARRANGE
        User usuario = new User();
        usuario.setId(5L);
        usuario.setNome("Carlos");

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(usuario,null, List.of())
        );

        Bolao bolao = new Bolao();
        bolao.setId(9L);
        bolao.setNome("Bolão do Verão");

        PagamentoRequest request = new PagamentoRequest(
            new BigDecimal("80.00"),
            "Carlos",
            "comprovante-123",
            99L,
            9L
        );

        Pagamento pagamento = new Pagamento();
        pagamento.setId(1L);
        pagamento.setValor(new BigDecimal("80.00"));
        pagamento.setNomePagadorPix("Carlos");
        pagamento.setComprovante("comprovante-123");
        pagamento.setUser(usuario);
        pagamento.setBolao(bolao);
        pagamento.setStatus(StatusPagamento.PENDENTE);

        PagamentoResponse responseEsperado = new PagamentoResponse(
            new BigDecimal("80.00"),
            StatusPagamento.PENDENTE,
            "Carlos",
            "comprovante-123"
        );

        when(bolaoRepository.findById(9L)).thenReturn(Optional.of(bolao));
        when(pagamentoMapper.toEntity(request, usuario, bolao)).thenReturn(pagamento);
        when(pagamentoRepository.save(pagamento)).thenReturn(pagamento);
        when(pagamentoMapper.toResponse(pagamento)).thenReturn(responseEsperado);

        // ACT
        PagamentoResponse response = pagamentoService.salvar(request);

        // ASSERT
        assertNotNull(response);
        assertEquals(new BigDecimal("80.00"), response.valor());
        assertEquals("Carlos", response.nomePagadorPix());
        assertEquals(StatusPagamento.PENDENTE, response.status());
    }

    @Test
    public void deveBuscarPagamentoDoUsuarioAutenticado() {
        User usuario = new User();
        usuario.setId(5L);

        Pagamento pagamento = new Pagamento();
        pagamento.setId(1L);
        pagamento.setUser(usuario);

        PagamentoResponse responseEsperado = new PagamentoResponse(
                new BigDecimal("80.00"),
                StatusPagamento.PENDENTE,
                "Carlos",
                "comprovante-123"
        );

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(usuario, null, List.of())
        );

        when(pagamentoRepository.findById(1L)).thenReturn(Optional.of(pagamento));
        when(pagamentoMapper.toResponse(pagamento)).thenReturn(responseEsperado);

        PagamentoResponse response = pagamentoService.buscar(1L);

        assertNotNull(response);
        assertEquals(new BigDecimal("80.00"), response.valor());
    }

    @Test
    public void deveRejeitarPagamentoDeOutroUsuario() {
        User proprietario = new User();
        proprietario.setId(5L);
        User usuarioAutenticado = new User();
        usuarioAutenticado.setId(10L);

        Pagamento pagamento = new Pagamento();
        pagamento.setId(1L);
        pagamento.setUser(proprietario);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(usuarioAutenticado, null, List.of())
        );
        when(pagamentoRepository.findById(1L)).thenReturn(Optional.of(pagamento));

        org.junit.jupiter.api.Assertions.assertThrows(
                br.com.palpitou.exception.ResourceNotFoundException.class,
                () -> pagamentoService.buscar(1L)
        );
    }

    @Test
    public void deveListarTodosOsPagamentos() {
        // ARRANGE
        Pagamento pagamento = new Pagamento();
        pagamento.setId(2L);
        pagamento.setValor(new BigDecimal("120.00"));
        pagamento.setStatus(StatusPagamento.APROVADO);
        pagamento.setNomePagadorPix("Ana");
        pagamento.setComprovante("doc-456");

        PagamentoResponse response = new PagamentoResponse(
            new BigDecimal("120.00"),
            StatusPagamento.APROVADO,
            "Ana",
            "doc-456"
        );

        when(pagamentoRepository.findAll()).thenReturn(List.of(pagamento));
        when(pagamentoMapper.toResponse(pagamento)).thenReturn(response);

        // ACT
        List<PagamentoResponse> respostas = pagamentoService.listarTodos();

        // ASSERT
        assertNotNull(respostas);
        assertEquals(1, respostas.size());
        assertEquals(new BigDecimal("120.00"), respostas.get(0).valor());
    }
}
