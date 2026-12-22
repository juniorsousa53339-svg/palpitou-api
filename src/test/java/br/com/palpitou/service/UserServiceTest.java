package br.com.palpitou.service;

import br.com.palpitou.dto.putRequest.PutRequestUser;
import br.com.palpitou.dto.putResponse.PutResponseUser;
import br.com.palpitou.dto.request.UserRequestAdmin;
import br.com.palpitou.dto.request.UserRegistrationRequest;
import br.com.palpitou.dto.response.UserResponse;
import br.com.palpitou.entity.User;
import br.com.palpitou.enums.Role;
import br.com.palpitou.exception.BusinessRuleException;
import br.com.palpitou.exception.ResourceNotFoundException;
import br.com.palpitou.mapper.UserMapper;
import br.com.palpitou.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    public void deveSalvarUserComSucesso() {
        // ARRANGE: Requisição válida de usuário
        UserRegistrationRequest request = new UserRegistrationRequest("João Silva", "joao@email.com", "senha123");
        User user = new User();
        user.setId(1L);
        user.setNome("João Silva");
        user.setEmail("joao@email.com");
        user.setSenha("encodedSenha");
        user.setRole(null);

        UserResponse responseEsperado = new UserResponse("João Silva", "joao@email.com", Role.USER);

        when(userRepository.existsByEmail("joao@email.com")).thenReturn(false);
        when(userMapper.toEntityPublic(request)).thenReturn(user);
        when(passwordEncoder.encode("senha123")).thenReturn("encodedSenha");
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toResponse(user)).thenReturn(responseEsperado);

        // ACT: Salvar usuário
        UserResponse response = userService.salvar(request);

        // ASSERT: O cadastro público sempre recebe Role.USER definida pelo service
        assertEquals(Role.USER, user.getRole());
        assertNotNull(response);
        assertEquals("João Silva", response.nome());
        assertEquals("joao@email.com", response.email());
        assertEquals(Role.USER, response.role());
    }

    @Test
    public void deveLancarBusinessRuleExceptionQuandoEmailUserJaExistir() {
        // ARRANGE: E-mail já cadastrado
        UserRegistrationRequest request = new UserRegistrationRequest("João Silva", "joao@email.com", "senha123");

        when(userRepository.existsByEmail("joao@email.com")).thenReturn(true);

        // ACT & ASSERT: Exceção de regra de negócio
        BusinessRuleException exception = assertThrows(BusinessRuleException.class, () -> {
            userService.salvar(request);
        });

        assertEquals("E-mail já cadastrado.", exception.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    public void deveBuscarUserPorIdComSucesso() {
        // ARRANGE: Usuário existente
        Long id = 1L;
        User user = new User();
        user.setId(id);
        user.setNome("Maria");
        user.setEmail("maria@email.com");
        user.setRole(Role.ADMIN);

        UserResponse responseEsperado = new UserResponse("Maria", "maria@email.com", Role.ADMIN);

        when(userRepository.findById(id)).thenReturn(Optional.of(user));
        when(userMapper.toResponse(user)).thenReturn(responseEsperado);

        // ACT: Buscar por ID
        UserResponse response = userService.buscar(id);

        // ASSERT: Validação
        assertNotNull(response);
        assertEquals("Maria", response.nome());
        assertEquals(Role.ADMIN, response.role());
    }

    @Test
    public void deveLancarResourceNotFoundExceptionQuandoUserNaoExistir() {
        // ARRANGE: ID inexistente
        Long id = 99L;
        when(userRepository.findById(id)).thenReturn(Optional.empty());

        // ACT & ASSERT
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            userService.buscar(id);
        });

        assertEquals("Usuario não encontrado!", exception.getMessage());
    }

    @Test
    public void deveListarTodosOsUsers() {
        // ARRANGE: Lista de usuários
        User user = new User();
        user.setId(1L);
        user.setNome("Carlos");

        UserResponse response = new UserResponse("Carlos", "carlos@email.com", Role.USER);

        when(userRepository.findAll()).thenReturn(List.of(user));
        when(userMapper.toResponse(user)).thenReturn(response);

        // ACT: Listar todos
        List<UserResponse> lista = userService.listarTodos();

        // ASSERT
        assertNotNull(lista);
        assertEquals(1, lista.size());
        assertEquals("Carlos", lista.get(0).nome());
    }

    @Test
    public void deveAtualizarUserComSucesso() {
        // ARRANGE: Atualização de perfil do usuário (PutRequestUser)
        Long id = 1L;
        PutRequestUser request = new PutRequestUser("João Atualizado", "joao.novo@email.com", "novaSenha123");
        User user = new User();
        user.setId(id);
        user.setNome("João");
        user.setEmail("joao@email.com");

        PutResponseUser responseEsperado = new PutResponseUser("João Atualizado", "joao.novo@email.com");

        when(userRepository.findById(id)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmail("joao.novo@email.com")).thenReturn(false);
        when(passwordEncoder.encode("novaSenha123")).thenReturn("encodedNovaSenha");
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toPut(user)).thenReturn(responseEsperado);

        // ACT: Atualizar perfil
        PutResponseUser response = userService.updateUser(id, request);

        // ASSERT
        assertNotNull(response);
        assertEquals("João Atualizado", response.nome());
        assertEquals("joao.novo@email.com", response.email());
    }

    @Test
    public void deveAtualizarAdminComSucesso() {
        // ARRANGE: Atualização de dados por Admin (UserRequest)
        Long id = 1L;
        UserRequestAdmin request = new UserRequestAdmin("Admin Atualizado", "admin@email.com", "senhaAdmin123", Role.ADMIN);
        User user = new User();
        user.setId(id);
        user.setNome("Admin");
        user.setEmail("admin@email.com");

        UserResponse responseEsperado = new UserResponse("Admin Atualizado", "admin@email.com", Role.ADMIN);

        when(userRepository.findById(id)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmail("admin@email.com")).thenReturn(false);
        when(passwordEncoder.encode("senhaAdmin123")).thenReturn("encodedAdminSenha");
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toResponse(user)).thenReturn(responseEsperado);

        // ACT: Atualizar admin
        UserResponse response = userService.updateAdmin(id, request);

        // ASSERT
        assertNotNull(response);
        assertEquals("Admin Atualizado", response.nome());
        assertEquals(Role.ADMIN, response.role());
    }

    @Test
    public void deveDeletarUserComSucesso() {
        // ARRANGE: Usuário existente
        Long id = 1L;
        User user = new User();
        user.setId(id);

        when(userRepository.findById(id)).thenReturn(Optional.of(user));
        doNothing().when(userRepository).delete(user);

        // ACT & ASSERT: Deletar sem erro
        assertDoesNotThrow(() -> {
            userService.delete(id);
        });

        verify(userRepository, times(1)).delete(user);
    }
}
