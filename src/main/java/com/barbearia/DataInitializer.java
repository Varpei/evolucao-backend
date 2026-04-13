package com.barbearia;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class DataInitializer implements ApplicationRunner {

    private final UsuarioRepository usuarioRepository;
    private final AgendamentoRepository agendamentoRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UsuarioRepository usuarioRepository,
                           AgendamentoRepository agendamentoRepository,
                           PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.agendamentoRepository = agendamentoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        System.out.println("==============================================");
        System.out.println("[DataInitializer] Verificando usuário admin...");

        String senhaHash = passwordEncoder.encode("r2d2c3po@Mdc");

        usuarioRepository.findByEmail("vtpdias@gmail.com").ifPresentOrElse(admin -> {
            admin.setSenha(senhaHash);
            admin.setRole(Role.ADMIN);
            usuarioRepository.save(admin);
            System.out.println("LOG DE SEGURANÇA: Senha do admin vtpdias@gmail.com foi resetada e criptografada com sucesso.");
        }, () -> {
            Usuario admin = new Usuario();
            admin.setNomeCompleto("Ivandro (Admin)");
            admin.setCpf("00000000000");
            admin.setEmail("vtpdias@gmail.com");
            admin.setTelefone("00000000000");
            admin.setRole(Role.ADMIN);
            admin.setSenha(senhaHash);
            usuarioRepository.save(admin);
            System.out.println("LOG DE SEGURANÇA: Senha do admin vtpdias@gmail.com foi resetada e criptografada com sucesso.");
        });

        // Remove usuários de teste legados e todos os agendamentos vinculados a eles
        List<String> emailsLixo = List.of(
            "admin@barbearia.com",
            "carlos@barbearia.com",
            "rafael@barbearia.com",
            "diego@barbearia.com"
        );

        for (String email : emailsLixo) {
            usuarioRepository.findByEmail(email).ifPresent(u -> {
                agendamentoRepository.deleteByUsuarioId(u.getId());
                usuarioRepository.delete(u);
                System.out.println("[DataInitializer] Usuário de teste removido: " + email);
            });
        }

        System.out.println("[DataInitializer] Login: vtpdias@gmail.com / r2d2c3po@Mdc");
        System.out.println("==============================================");
    }
}
