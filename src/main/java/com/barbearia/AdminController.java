package com.barbearia;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping({"/admin", "/api/admin"})
public class AdminController {

    private final AgendamentoRepository agendamentoRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminController(AgendamentoRepository agendamentoRepository,
                           UsuarioRepository usuarioRepository,
                           PasswordResetTokenRepository passwordResetTokenRepository,
                           PasswordEncoder passwordEncoder) {
        this.agendamentoRepository = agendamentoRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ── Cleanup ─────────────────────────────────────────────────────────────
    @PostMapping("/cleanup")
    @Transactional
    public ResponseEntity<Void> cleanup() {
        agendamentoRepository.deleteAll();
        passwordResetTokenRepository.deleteAll();
        usuarioRepository.deleteByEmailNot("vtpdias@gmail.com");
        return ResponseEntity.noContent().build();
    }

    // ── Gestão de Usuários ───────────────────────────────────────────────────

    /** Lista todos os usuários. Filtra por role se ?role= for informado. */
    @GetMapping("/usuarios")
    public ResponseEntity<List<Usuario>> listarUsuarios(
            @RequestParam(required = false) Role role) {
        List<Usuario> lista = role != null
            ? usuarioRepository.findByRole(role)
            : usuarioRepository.findAll();
        return ResponseEntity.ok(lista);
    }

    /** Cria um usuário com qualquer role (CLIENTE, BARBEIRO ou ADMIN). */
    @PostMapping("/usuarios")
    public ResponseEntity<Usuario> criarUsuario(@RequestBody RegistroRequest request) {
        if (usuarioRepository.existsByEmail(request.email())) {
            throw new ConflictException("E-mail já cadastrado.");
        }
        if (usuarioRepository.existsByCpf(request.cpf())) {
            throw new ConflictException("CPF já cadastrado.");
        }
        if (request.telefone() != null && usuarioRepository.existsByTelefone(request.telefone())) {
            throw new ConflictException("Telefone já cadastrado.");
        }
        Usuario usuario = new Usuario();
        usuario.setNomeCompleto(request.nomeCompleto());
        usuario.setCpf(request.cpf());
        usuario.setEmail(request.email());
        usuario.setTelefone(request.telefone());
        usuario.setRole(request.role() != null ? request.role() : Role.CLIENTE);
        usuario.setSenha(passwordEncoder.encode(request.senha()));
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioRepository.save(usuario));
    }

    /** Atualiza dados de um usuário. Senha só é alterada se vier preenchida. */
    @PutMapping("/usuarios/{id}")
    public ResponseEntity<Usuario> atualizarUsuario(@PathVariable Long id,
                                                    @RequestBody RegistroRequest request) {
        Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));

        if (!usuario.getEmail().equals(request.email())
                && usuarioRepository.existsByEmail(request.email())) {
            throw new ConflictException("E-mail já cadastrado.");
        }
        if (request.telefone() != null
                && !request.telefone().equals(usuario.getTelefone())
                && usuarioRepository.existsByTelefone(request.telefone())) {
            throw new ConflictException("Telefone já cadastrado.");
        }

        usuario.setNomeCompleto(request.nomeCompleto());
        usuario.setEmail(request.email());
        usuario.setTelefone(request.telefone());
        if (request.role() != null) {
            usuario.setRole(request.role());
        }
        if (request.senha() != null && !request.senha().isBlank()) {
            usuario.setSenha(passwordEncoder.encode(request.senha()));
        }
        return ResponseEntity.ok(usuarioRepository.save(usuario));
    }

    /** Altera apenas a role de um usuário (promoção / rebaixamento). PATCH mantido para compatibilidade. */
    @PatchMapping("/usuarios/{id}/role")
    public ResponseEntity<Usuario> alterarRolePatch(@PathVariable Long id,
                                                    @RequestBody Map<String, String> body) {
        return alterarRolePut(id, body);
    }

    /** PUT /admin/usuarios/{id}/role — altera role via payload {"role":"BARBEIRO"}. */
    @PutMapping("/usuarios/{id}/role")
    public ResponseEntity<Usuario> alterarRolePut(@PathVariable Long id,
                                                  @RequestBody Map<String, String> body) {
        Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));
        String roleStr = body.get("role");
        if (roleStr == null || roleStr.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        try {
            Role novaRole = Role.valueOf(roleStr.toUpperCase());
            usuario.setRole(novaRole);
            return ResponseEntity.ok(usuarioRepository.save(usuario));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /** PUT /admin/usuarios/{id}/senha — redefine a senha de qualquer usuário. */
    @PutMapping("/usuarios/{id}/senha")
    public ResponseEntity<Void> alterarSenha(@PathVariable Long id,
                                             @RequestBody Map<String, String> body) {
        String novaSenha = body.get("novaSenha");
        if (novaSenha == null || novaSenha.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));

        usuario.setSenha(passwordEncoder.encode(novaSenha));
        usuarioRepository.save(usuario);
        return ResponseEntity.noContent().build();
    }

    /** Deleta um usuário e todos os agendamentos vinculados a ele.
     *  O admin não pode se auto-excluir. */
    @DeleteMapping("/usuarios/{id}")
    @Transactional
    public ResponseEntity<Void> deletarUsuario(@PathVariable Long id,
                                               @AuthenticationPrincipal Usuario currentUser) {
        if (currentUser != null && currentUser.getId().equals(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        if (!usuarioRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        agendamentoRepository.deleteByUsuarioId(id);
        usuarioRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // ── Barbeiros CRUD (mantido para compatibilidade) ─────────────────────────
    @PostMapping("/barbeiros")
    public ResponseEntity<?> criarBarbeiro(@RequestBody BarbeiroRequest request) {
        if (usuarioRepository.existsByEmail(request.email())) {
            throw new ConflictException("E-mail já cadastrado.");
        }
        if (usuarioRepository.existsByCpf(request.cpf())) {
            throw new ConflictException("CPF já cadastrado.");
        }
        if (request.telefone() != null && usuarioRepository.existsByTelefone(request.telefone())) {
            throw new ConflictException("Telefone já cadastrado.");
        }
        Usuario barbeiro = new Usuario();
        barbeiro.setNomeCompleto(request.nomeCompleto());
        barbeiro.setCpf(request.cpf());
        barbeiro.setEmail(request.email());
        barbeiro.setTelefone(request.telefone());
        barbeiro.setRole(Role.BARBEIRO);
        barbeiro.setSenha(passwordEncoder.encode(request.senha()));
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioRepository.save(barbeiro));
    }

    @GetMapping("/barbeiros")
    public ResponseEntity<List<Usuario>> listarBarbeiros() {
        return ResponseEntity.ok(usuarioRepository.findByRole(Role.BARBEIRO));
    }

    @PutMapping("/barbeiros/{id}")
    public ResponseEntity<?> atualizarBarbeiro(@PathVariable Long id,
                                               @RequestBody BarbeiroRequest request) {
        Usuario barbeiro = usuarioRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Barbeiro não encontrado."));

        if (!barbeiro.getEmail().equals(request.email())
                && usuarioRepository.existsByEmail(request.email())) {
            throw new ConflictException("E-mail já cadastrado.");
        }
        if (request.telefone() != null
                && !request.telefone().equals(barbeiro.getTelefone())
                && usuarioRepository.existsByTelefone(request.telefone())) {
            throw new ConflictException("Telefone já cadastrado.");
        }
        barbeiro.setNomeCompleto(request.nomeCompleto());
        barbeiro.setEmail(request.email());
        barbeiro.setTelefone(request.telefone());
        if (request.senha() != null && !request.senha().isBlank()) {
            barbeiro.setSenha(passwordEncoder.encode(request.senha()));
        }
        return ResponseEntity.ok(usuarioRepository.save(barbeiro));
    }

    @DeleteMapping("/barbeiros/{id}")
    public ResponseEntity<Void> deletarBarbeiro(@PathVariable Long id) {
        if (!usuarioRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        usuarioRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
