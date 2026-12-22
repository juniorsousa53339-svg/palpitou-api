package br.com.palpitou.controller;


import br.com.palpitou.dto.putRequest.PutRequestUser;
import br.com.palpitou.dto.putResponse.PutResponseUser;
import br.com.palpitou.dto.request.UserRequestAdmin;
import br.com.palpitou.dto.request.UserRegistrationRequest;
import br.com.palpitou.dto.response.UserResponse;


import br.com.palpitou.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {


    private final UserService userService;


    @PostMapping
    public ResponseEntity<UserResponse> salvar(
            @RequestBody @Valid UserRegistrationRequest request) {

        UserResponse resposta = userService.salvar(request);

        return ResponseEntity.ok(resposta);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> listarTodos() {

        var resposta = userService.listarTodos();

        return ResponseEntity.ok(resposta);
    }

    @PutMapping("/{id}/Me")
    public ResponseEntity<PutResponseUser> atualizarUser(
            @PathVariable Long id,
            @RequestBody @Valid PutRequestUser request
    ) {
        var resposta = userService.updateUser(id, request);

        return ResponseEntity.ok(resposta);
    }

    @PutMapping("/{id}/Role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> atualizarAdmin(

            @PathVariable Long id,
            @RequestBody @Valid UserRequestAdmin request
    ){
        var resposta = userService.updateAdmin(id, request);
        return ResponseEntity.ok(resposta);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> findById(@PathVariable Long id) {

      var resposta = userService.buscar(id);
      return ResponseEntity.ok(resposta);
    }
}
