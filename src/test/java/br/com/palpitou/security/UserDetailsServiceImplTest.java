package br.com.palpitou.security;

import br.com.palpitou.entity.User;
import br.com.palpitou.enums.Role;
import br.com.palpitou.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserDetailsServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserDetailsServiceImpl userDetailsService;

    @Test
    public void deveCarregarUsuarioPorUsernameComSucesso() {
        // ARRANGE
        String email = "user@email.com";
        User user = new User();
        user.setId(1L);
        user.setEmail(email);
        user.setSenha("senha123");
        user.setRole(Role.USER);

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));

        // ACT
        UserDetails userDetails = userDetailsService.loadUserByUsername(email);

        // ASSERT
        assertNotNull(userDetails);
        assertEquals(email, userDetails.getUsername());
        assertEquals("senha123", userDetails.getPassword());
        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER")));
    }

    @Test
    public void deveLancarUsernameNotFoundExceptionQuandoUsuarioNaoExistir() {
        // ARRANGE
        String email = "naoexiste@email.com";
        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(UsernameNotFoundException.class, () -> {
            userDetailsService.loadUserByUsername(email);
        });
    }
}
