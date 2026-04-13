package com.barbearia;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * Endpoint acessível a qualquer usuário autenticado (CLIENTE, BARBEIRO, ADMIN).
 * Retorna todos os usuários que podem realizar atendimentos: BARBEIRO e ADMIN.
 */
@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/barbeiros")
public class BarbeiroPublicoController {

    private final UsuarioRepository usuarioRepository;

    public BarbeiroPublicoController(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping
    public ResponseEntity<List<Usuario>> listar() {
        List<Usuario> atendentes = usuarioRepository.findByRoleIn(List.of(Role.BARBEIRO, Role.ADMIN));
        return ResponseEntity.ok(atendentes);
    }
}
