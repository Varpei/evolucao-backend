package com.barbearia;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class PasswordResetService {

    // Mínimo 12 caracteres, pelo menos 1 letra e 1 número
    private static final Pattern SENHA_PATTERN =
        Pattern.compile("^(?=.*[a-zA-Z])(?=.*[0-9]).{12,}$");

    private final UsuarioRepository usuarioRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;

    public PasswordResetService(UsuarioRepository usuarioRepository,
                                PasswordResetTokenRepository tokenRepository,
                                PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void solicitarReset(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
            .orElseThrow(() -> new IllegalArgumentException("E-mail não encontrado."));

        tokenRepository.deleteByUsuario(usuario);

        String token = UUID.randomUUID().toString();
        PasswordResetToken prt = new PasswordResetToken();
        prt.setToken(token);
        prt.setUsuario(usuario);
        prt.setExpiresAt(LocalDateTime.now().plusHours(1));
        tokenRepository.save(prt);

        System.out.println("==========================================");
        System.out.println("[EMAIL SIMULADO] Recuperação de Senha");
        System.out.println("Para: " + email);
        System.out.println("Token: " + token);
        System.out.println("Expira em: " + prt.getExpiresAt());
        System.out.println("==========================================");
    }

    @Transactional
    public void confirmarReset(String token, String novaSenha) {
        if (!SENHA_PATTERN.matcher(novaSenha).matches()) {
            throw new IllegalArgumentException(
                "Senha deve ter no mínimo 12 caracteres e conter letras e números.");
        }

        PasswordResetToken prt = tokenRepository.findByToken(token)
            .orElseThrow(() -> new IllegalArgumentException("Token inválido."));

        if (prt.isUsed()) {
            throw new IllegalArgumentException("Token já utilizado.");
        }
        if (prt.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Token expirado.");
        }

        Usuario usuario = prt.getUsuario();
        usuario.setSenha(passwordEncoder.encode(novaSenha));
        usuarioRepository.save(usuario);

        prt.setUsed(true);
        tokenRepository.save(prt);
    }
}
