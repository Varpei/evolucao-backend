package com.barbearia;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public Usuario registrar(RegistroRequest request) {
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
        usuario.setRole(request.role());
        usuario.setSenha(passwordEncoder.encode(request.senha()));
        return usuarioRepository.save(usuario);
    }

    public AuthResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByEmail(request.email())
            .orElseThrow(() -> new IllegalArgumentException("Credenciais inválidas."));

        // passwordEncoder.matches() compara a senha em texto-plano da request
        // com o hash BCrypt armazenado no banco — nunca armazenamos texto plano.
        if (!passwordEncoder.matches(request.senha(), usuario.getSenha())) {
            throw new IllegalArgumentException("Credenciais inválidas.");
        }

        return new AuthResponse(jwtUtil.generateToken(usuario), usuario.getId(), usuario.getRole());
    }
}
