package com.barbearia;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class AgendamentoScheduler {

    private final AgendamentoRepository agendamentoRepository;

    public AgendamentoScheduler(AgendamentoRepository agendamentoRepository) {
        this.agendamentoRepository = agendamentoRepository;
    }

    /**
     * Roda a cada hora. Cancela agendamentos AGENDADO ou ESPERA que estejam
     * a menos de 24 h da data marcada e ainda não tenham sido confirmados.
     */
    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void cancelarNaoConfirmados() {
        LocalDateTime agora = LocalDateTime.now();
        LocalDateTime limite = agora.plusHours(24);

        List<Agendamento> pendentes = agendamentoRepository
            .findByStatusInAndDataHoraBetween(
                List.of(AgendamentoStatus.AGENDADO, AgendamentoStatus.ESPERA),
                agora,
                limite
            );

        if (pendentes.isEmpty()) return;

        for (Agendamento a : pendentes) {
            a.setStatus(AgendamentoStatus.CANCELADO);
            agendamentoRepository.save(a);

            String barbeiroNome = a.getBarbeiro() != null ? a.getBarbeiro().getNomeCompleto() : "N/A";
            String clienteNome  = a.getCliente()  != null ? a.getCliente().getNomeCompleto()  : "N/A";

            System.out.println("==============================================");
            System.out.println("[SCHEDULER] Agendamento #" + a.getId() + " CANCELADO automaticamente.");
            System.out.println("[NOTIFICAÇÃO → BARBEIRO] " + barbeiroNome
                + ": agendamento de " + clienteNome
                + " para " + a.getDataHora() + " cancelado por falta de confirmação.");
            System.out.println("[NOTIFICAÇÃO → ADMIN] vtpdias@gmail.com"
                + ": agendamento #" + a.getId() + " cancelado automaticamente.");
            System.out.println("==============================================");
        }
    }
}
