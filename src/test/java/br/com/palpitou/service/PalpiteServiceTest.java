package br.com.palpitou.service;

import br.com.palpitou.dto.putRequest.PutRequestPalpite;
import br.com.palpitou.dto.request.PalpiteRequest;
import br.com.palpitou.dto.response.PalpiteResponse;
import br.com.palpitou.exception.ResourceNotFoundException;
import br.com.palpitou.entity.Jogo;
import br.com.palpitou.entity.Palpite;
import br.com.palpitou.entity.User;
import br.com.palpitou.mapper.PalpiteMapper;
import br.com.palpitou.repository.JogoRepository;
import br.com.palpitou.repository.PalpiteRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PalpiteServiceTest {

    @Mock
    private PalpiteRepository palpiteRepository;

    @Mock
    private JogoRepository jogoRepository;

    @Mock
    private PalpiteMapper palpiteMapper;

    @InjectMocks
    private PalpiteService palpiteService;

    @AfterEach
    void limparContextoDeSeguranca() {
        SecurityContextHolder.clearContext();
    }

    @Test
    public void deveSalvarPalpiteComSucesso() {
        // ARRANGE
        Jogo jogo = new Jogo();
        jogo.setId(1L);
        jogo.setDataHora(LocalDateTime.now().plusHours(2));

        User user = new User();
        user.setId(10L);
        user.setNome("Maria");

        PalpiteRequest request = new PalpiteRequest(
            2,
            1,
            1L,
            99L
        );

        Palpite palpite = new Palpite();
        palpite.setId(5L);
        palpite.setGolsMandante(2);
        palpite.setGolsVisitante(1);
        palpite.setJogo(jogo);
        palpite.setUser(user);

        PalpiteResponse responseEsperado = new PalpiteResponse(
            2,
            1,
            0,
            10L
        );

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user, null, List.of())
        );

        when(jogoRepository.findById(1L)).thenReturn(Optional.of(jogo));
        when(palpiteRepository.existsByUserIdAndJogoId(10L, 1L)).thenReturn(false);
        when(palpiteMapper.toEntity(request, jogo, user)).thenReturn(palpite);
        when(palpiteRepository.save(palpite)).thenReturn(palpite);
        when(palpiteMapper.toResponse(palpite)).thenReturn(responseEsperado);

        // ACT
        PalpiteResponse response = palpiteService.salvar(request);

        // ASSERT
        assertNotNull(response);
        assertEquals(2, response.golsMandante());
        assertEquals(1, response.golsVisitante());
        assertEquals(10L, response.userId());
    }

    @Test
    public void deveRejeitarExclusaoDePalpiteDeOutroUsuario() {
        User proprietario = new User();
        proprietario.setId(1L);
        User usuarioAutenticado = new User();
        usuarioAutenticado.setId(10L);

        Palpite palpite = new Palpite();
        palpite.setId(5L);
        palpite.setUser(proprietario);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(usuarioAutenticado, null, List.of())
        );
        when(palpiteRepository.findById(5L)).thenReturn(Optional.of(palpite));

        org.junit.jupiter.api.Assertions.assertThrows(
                ResourceNotFoundException.class,
                () -> palpiteService.delete(5L)
        );

        verify(palpiteRepository, never()).delete(palpite);
    }

    @Test
    public void deveListarTodosOsPalpites() {
        // ARRANGE
        Jogo jogo = new Jogo();
        jogo.setId(1L);
        jogo.setDataHora(LocalDateTime.now().plusHours(3));

        User user = new User();
        user.setId(20L);

        Palpite palpite = new Palpite();
        palpite.setId(7L);
        palpite.setGolsMandante(1);
        palpite.setGolsVisitante(0);
        palpite.setJogo(jogo);
        palpite.setUser(user);

        PalpiteResponse response = new PalpiteResponse(
            1,
            0,
            0,
            20L
        );

        when(palpiteRepository.findAll()).thenReturn(List.of(palpite));
        when(palpiteMapper.toResponse(palpite)).thenReturn(response);

        // ACT
        List<PalpiteResponse> respostas = palpiteService.listarTodos();

        // ASSERT
        assertNotNull(respostas);
        assertEquals(1, respostas.size());
        assertEquals(1, respostas.get(0).golsMandante());
    }

    @Test
    public void deveBuscarPalpiteDoUsuarioAutenticado() {

      //ARRANGE
        User user = new User();
        user.setId(10L);

        Palpite palpite = new Palpite();
        palpite.setId(5L);
        palpite.setUser(user);

        PalpiteResponse responseEsperado = new PalpiteResponse(
                2,1,0,10L
        );

        //Simula um login
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user,null,List.of())
        );

        when(palpiteRepository.findById(5L))
                .thenReturn(Optional.of(palpite));

        when(palpiteMapper.toResponse(palpite))
                .thenReturn(responseEsperado);

        PalpiteResponse response =
                palpiteService.buscar(5L);

        // ASSERT
        assertNotNull(response);
        assertEquals(2,response.golsMandante());
        assertEquals(1,response.golsVisitante());
        assertEquals(10L,response.userId());
    }
}
