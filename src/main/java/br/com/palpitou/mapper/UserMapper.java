package br.com.palpitou.mapper;

import br.com.palpitou.dto.putResponse.PutResponseUser;
import br.com.palpitou.dto.request.UserRequestAdim;
import br.com.palpitou.dto.request.UserRequestPublic;
import br.com.palpitou.dto.response.UserResponse;
import br.com.palpitou.entity.User;
import br.com.palpitou.enums.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class UserMapper {

    private final PasswordEncoder passwordEncoder;

    public User toEntityAmin(UserRequestAdim request) {
        User user = new User();
        user.setEmail(request.email());
        user.setNome(request.nome());
        user.setSenha((request.senha()));
        user.setRole(request.role());
        return user;
    }

    public User toEntityPublic(UserRequestPublic request) {
        User user = new User();
        user.setEmail(request.email());
        user.setNome(request.nome());
        user.setSenha((request.senha()));
        user.setRole(Role.USER);
        return user;
    }

    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getNome(),
                user.getEmail(),
                user.getRole()
        );
    }

    public PutResponseUser toPut(User user) {
        return new PutResponseUser(
                user.getNome(),
                user.getEmail()
        );
    }

}
