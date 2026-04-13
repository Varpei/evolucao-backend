package com.barbearia;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/agendamentos")
public class AgendamentoController {

    private final AgendamentoService service;
    private final UsuarioRepository usuarioRepository;
    private final ServicoRepository servicoRepository;

    public AgendamentoController(AgendamentoService service,
                                 UsuarioRepository usuarioRepository,
                                 ServicoRepository servicoRepository) {
        this.service = service;
        this.usuarioRepository = usuarioRepository;
        this.servicoRepository = servicoRepository;
    }

    @GetMapping
    public ResponseEntity<List<Agendamento>> listar(
            @AuthenticationPrincipal Usuario currentUser,
            @RequestParam(required = false) AgendamentoStatus status) {
        return ResponseEntity.ok(service.listar(currentUser, status));
    }

    // CLIENTE — lista seus próprios cortes
    @GetMapping("/meus-cortes")
    public ResponseEntity<List<Agendamento>> meusCortes(
            @AuthenticationPrincipal Usuario currentUser) {
        return ResponseEntity.ok(service.meusCortes(currentUser.getId()));
    }

    @PostMapping
    public ResponseEntity<Agendamento> criar(
            @AuthenticationPrincipal Usuario currentUser,
            @RequestBody CriarAgendamentoRequest request) {
        try {
            Usuario barbeiro = usuarioRepository.findById(request.barbeiroId())
                .orElseThrow(() -> new IllegalArgumentException("Barbeiro não encontrado."));
            Servico servico = servicoRepository.findById(request.servicoId())
                .orElseThrow(() -> new IllegalArgumentException("Serviço não encontrado."));

            Agendamento agendamento = new Agendamento(request.dataHora());
            agendamento.setCliente(currentUser);
            agendamento.setBarbeiro(barbeiro);
            agendamento.setServico(servico);
            agendamento.setDescricaoPersonalizada(request.descricaoPersonalizada());

            return ResponseEntity.status(HttpStatus.CREATED).body(service.agendar(agendamento));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // CLIENTE e ADMIN — confirma corte (CLIENTE: apenas nas 24h anteriores; ADMIN: irrestrito)
    @PatchMapping("/{id}/confirmar")
    public ResponseEntity<Agendamento> confirmar(
            @AuthenticationPrincipal Usuario currentUser,
            @PathVariable Long id) {
        try {
            return ResponseEntity.ok(service.confirmar(id, currentUser));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // BARBEIRO / ADMIN — cancela um corte (muda status para CANCELADO)
    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<Agendamento> cancelar(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(service.cancelar(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // BARBEIRO (próprios) / ADMIN (todos) — deleção física do agendamento
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(
            @AuthenticationPrincipal Usuario currentUser,
            @PathVariable Long id) {
        try {
            service.deletar(id, currentUser);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
