package br.com.palpitou.service;

import br.com.palpitou.dto.request.LoginRequest;
import br.com.palpitou.dto.response.LoginResponse;
import br.com.palpitou.entity.User;
import br.com.palpitou.enums.Role;
import br.com.palpitou.mapper.AuthMapper;
import br.com.palpitou.repository.UserRepository;
import br.com.palpitou.security.TokenService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class  AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private TokenService tokenService;

    @Mock
    private AuthMapper authMapper;

    @InjectMocks
    private AuthService authService;

    @Test
    public void deveRealizarLoginComSucesso() {
        // ARRANGE
        LoginRequest request = new LoginRequest("admin@email.com", "123456");

        User user = new User();
        user.setId(1L);
        user.setEmail("admin@email.com");
        user.setSenha("123456");
        user.setRole(Role.ADMIN);

        String tokenMock = "jwt.token.mock";
        LoginResponse responseEsperado = new LoginResponse(tokenMock);

        when(userRepository.findByEmail("admin@email.com")).thenReturn(Optional.of(user));
        when(tokenService.gerarToken(user)).thenReturn(tokenMock);
        when(authMapper.toResponse(tokenMock)).thenReturn(responseEsperado);

        // ACT
        LoginResponse response = authService.login(request);

        // ASSERT
        assertNotNull(response);
        assertEquals(tokenMock, response.accessToken());
        verify(authenticationManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userRepository, times(1)).findByEmail("admin@email.com");
        verify(tokenService, times(1)).gerarToken(user);
    }
}
