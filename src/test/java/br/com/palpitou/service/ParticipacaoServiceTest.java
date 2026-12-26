package br.com.palpitou.service;

import br.com.palpitou.dto.putRequest.PutRequestParticipacao;
import br.com.palpitou.dto.request.ParticipacaoRequest;
import br.com.palpitou.dto.response.ParticipacaoResponse;
import br.com.palpitou.exception.ResourceNotFoundException;
import br.com.palpitou.entity.Bolao;
import br.com.palpitou.entity.Pagamento;
import br.com.palpitou.entity.Participacao;
import br.com.palpitou.entity.User;
import br.com.palpitou.enums.StatusGlobal;
import br.com.palpitou.enums.StatusPagamento;
import br.com.palpitou.enums.StatusParticipacao;
import br.com.palpitou.mapper.ParticipacaoMapper;
import br.com.palpitou.repository.BolaoRepository;
import br.com.palpitou.repository.PagamentoRepository;
import br.com.palpitou.repository.ParticipacaoRepository;
import br.com.palpitou.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ParticipacaoServiceTest {

    @Mock
    private ParticipacaoRepository participacaoRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PagamentoRepository pagamentoRepository;

    @Mock
    private BolaoRepository bolaoRepository;

    @Mock
    private ParticipacaoMapper participacaoMapper;

    @InjectMocks
    private ParticipacaoService participacaoService;

    @AfterEach
    void limparContextoDeSeguranca() {
        SecurityContextHolder.clearContext();
    }

    @Test
    public void deveSalvarParticipacaoComSucesso() {
        // ARRANGE
        User usuario = new User();
        usuario.setId(1L);
        usuario.setNome("João");

        Bolao bolao = new Bolao();
        bolao.setId(2L);
        bolao.setNome("Bolão Teste");
        bolao.setDataInicio(LocalDateTime.now().plusDays(3));
        bolao.setStatus(StatusGlobal.ABERTA);

        Pagamento pagamento = new Pagamento();
        pagamento.setId(3L);
        pagamento.setStatus(StatusPagamento.APROVADO);

        ParticipacaoRequest request = new ParticipacaoRequest(
            10,
            1L,
            2L,
            3L
        );

        Participacao participacao = new Participacao();
        participacao.setId(99L);
        participacao.setUsuario(usuario);
        participacao.setBolao(bolao);
        participacao.setPagamento(pagamento);
        participacao.setPontos(10);
        participacao.setStatus(StatusParticipacao.PENDENTE);
        participacao.setDataInscricao(LocalDate.now());

        LocalDate hoje = LocalDate.now();
        ParticipacaoResponse responseEsperado = new ParticipacaoResponse(
            StatusParticipacao.PENDENTE,
            hoje,
            10
        );

        when(userRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(bolaoRepository.findById(2L)).thenReturn(Optional.of(bolao));
        when(pagamentoRepository.findById(3L)).thenReturn(Optional.of(pagamento));
        when(participacaoRepository.existsByBolaoIdAndUsuarioId(2L, 1L)).thenReturn(false);
        when(participacaoMapper.toEntity(request, usuario, bolao, pagamento)).thenReturn(participacao);
        when(participacaoRepository.save(participacao)).thenReturn(participacao);
        when(participacaoMapper.toResponse(participacao)).thenReturn(responseEsperado);

        // ACT
        ParticipacaoResponse response = participacaoService.salvar(request);

        // ASSERT
        assertNotNull(response);
        assertEquals(10, response.pontos());
        assertEquals(StatusParticipacao.PENDENTE, response.status());
    }

    @Test
    public void deveBuscarParticipacaoDoUsuarioAutenticado() {
        User usuario = new User();
        usuario.setId(1L);

        Participacao participacao = new Participacao();
        participacao.setId(99L);
        participacao.setUsuario(usuario);

        ParticipacaoResponse responseEsperado = new ParticipacaoResponse(
                StatusParticipacao.PENDENTE,
                LocalDate.now(),
                10
        );

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(usuario, null, List.of())
        );
        when(participacaoRepository.findById(99L)).thenReturn(Optional.of(participacao));
        when(participacaoMapper.toResponse(participacao)).thenReturn(responseEsperado);

        ParticipacaoResponse response = participacaoService.buscar(99L);

        assertNotNull(response);
        assertEquals(10, response.pontos());
    }

    @Test
    public void deveRejeitarParticipacaoDeOutroUsuario() {
        User proprietario = new User();
        proprietario.setId(1L);
        User usuarioAutenticado = new User();
        usuarioAutenticado.setId(10L);

        Participacao participacao = new Participacao();
        participacao.setId(99L);
        participacao.setUsuario(proprietario);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(usuarioAutenticado, null, List.of())
        );
        when(participacaoRepository.findById(99L)).thenReturn(Optional.of(participacao));

        org.junit.jupiter.api.Assertions.assertThrows(
                br.com.palpitou.exception.ResourceNotFoundException.class,
                () -> participacaoService.buscar(99L)
        );
    }

    @Test
    public void deveRejeitarAtualizacaoDeParticipacaoDeOutroUsuario() {
        User proprietario = new User();
        proprietario.setId(1L);
        User usuarioAutenticado = new User();
        usuarioAutenticado.setId(10L);

        Participacao participacao = new Participacao();
        participacao.setId(99L);
        participacao.setUsuario(proprietario);

        PutRequestParticipacao request = new PutRequestParticipacao(
                20,
                StatusParticipacao.APROVADA
        );

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(usuarioAutenticado, null, List.of())
        );
        when(participacaoRepository.findById(99L)).thenReturn(Optional.of(participacao));

        org.junit.jupiter.api.Assertions.assertThrows(
                ResourceNotFoundException.class,
                () -> participacaoService.updateParticipacao(99L, request)
        );

        verify(participacaoRepository, never()).save(participacao);
    }

    @Test
    public void deveRejeitarExclusaoDeParticipacaoDeOutroUsuario() {
        User proprietario = new User();
        proprietario.setId(1L);
        User usuarioAutenticado = new User();
        usuarioAutenticado.setId(10L);

        Participacao participacao = new Participacao();
        participacao.setId(99L);
        participacao.setUsuario(proprietario);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(usuarioAutenticado, null, List.of())
        );
        when(participacaoRepository.findById(99L)).thenReturn(Optional.of(participacao));

        org.junit.jupiter.api.Assertions.assertThrows(
                ResourceNotFoundException.class,
                () -> participacaoService.delete(99L)
        );

        verify(participacaoRepository, never()).delete(participacao);
    }

    @Test
    public void deveListarTodasAsParticipacoes() {
        // ARRANGE
        Participacao participacao = new Participacao();
        participacao.setId(1L);
        participacao.setPontos(15);
        participacao.setStatus(StatusParticipacao.APROVADA);
        participacao.setDataInscricao(LocalDate.now());

        ParticipacaoResponse response = new ParticipacaoResponse(
            StatusParticipacao.APROVADA,
            LocalDate.now(),
            15
        );

        when(participacaoRepository.findAll()).thenReturn(List.of(participacao));
        when(participacaoMapper.toResponse(participacao)).thenReturn(response);

        // ACT
        List<ParticipacaoResponse> respostas = participacaoService.listarTodos();

        // ASSERT
        assertNotNull(respostas);
        assertEquals(1, respostas.size());
        assertEquals(15, respostas.get(0).pontos());
    }
}
