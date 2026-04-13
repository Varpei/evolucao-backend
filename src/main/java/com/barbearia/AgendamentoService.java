package com.barbearia;

import org.springframework.stereotype.Service;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class AgendamentoService {

    private final AgendamentoRepository repository;

    public AgendamentoService(AgendamentoRepository repository) {
        this.repository = repository;
    }

    public Agendamento agendar(Agendamento agendamento) {
        if (agendamento.getCliente() == null || agendamento.getCliente().getId() == null) {
            throw new IllegalArgumentException("Agendamento deve estar vinculado a um cliente cadastrado.");
        }

        if (agendamento.getBarbeiro() == null || agendamento.getBarbeiro().getId() == null) {
            throw new IllegalArgumentException("Agendamento deve estar vinculado a um barbeiro cadastrado.");
        }

        if (agendamento.getServico() == null || agendamento.getServico().getId() == null) {
            throw new IllegalArgumentException("Agendamento deve estar vinculado a um serviço cadastrado.");
        }

        LocalDateTime dataHora = agendamento.getDataHora();

        if (dataHora.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Não é possível agendar em um horário no passado.");
        }

        validarHorarioFuncionamento(dataHora);

        if (repository.existsByDataHora(dataHora)) {
            throw new IllegalArgumentException("Horário já ocupado.");
        }

        if (repository.existsByDataHoraAfterAndDataHoraBefore(
                dataHora.minusMinutes(30), dataHora.plusMinutes(30))) {
            throw new IllegalArgumentException("Intervalo mínimo de 30 minutos não respeitado.");
        }

        return repository.save(agendamento);
    }

    public List<Agendamento> listar(Usuario currentUser, AgendamentoStatus status) {
        if (currentUser == null) {
            return status != null ? repository.findByStatus(status) : repository.findAll();
        }
        return switch (currentUser.getRole()) {
            case BARBEIRO -> repository.findByBarbeiroId(currentUser.getId());
            case CLIENTE  -> repository.findByClienteId(currentUser.getId());
            case ADMIN    -> status != null ? repository.findByStatus(status) : repository.findAll();
        };
    }

    public List<Agendamento> meusCortes(Long clienteId) {
        return repository.findByClienteId(clienteId);
    }

    public Agendamento confirmar(Long id, Usuario currentUser) {
        Agendamento ag = repository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Agendamento não encontrado."));

        if (currentUser.getRole() != Role.ADMIN) {
            if (!ag.getCliente().getId().equals(currentUser.getId())) {
                throw new IllegalArgumentException("Agendamento não pertence a este cliente.");
            }
            long horasAteCorte = ChronoUnit.HOURS.between(LocalDateTime.now(), ag.getDataHora());
            if (horasAteCorte < 0 || horasAteCorte > 24) {
                throw new IllegalArgumentException(
                    "Confirmação disponível apenas nas 24 horas anteriores ao corte.");
            }
        }

        ag.setStatus(AgendamentoStatus.CONFIRMADO);
        return repository.save(ag);
    }

    public Agendamento cancelar(Long id) {
        Agendamento ag = repository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Agendamento não encontrado."));

        ag.setStatus(AgendamentoStatus.CANCELADO);
        return repository.save(ag);
    }

    /**
     * Deleta fisicamente um agendamento.
     * ADMIN: pode deletar qualquer agendamento.
     * BARBEIRO: pode deletar apenas agendamentos em que é o barbeiro responsável.
     */
    public void deletar(Long id, Usuario currentUser) {
        Agendamento ag = repository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Agendamento não encontrado."));

        if (currentUser.getRole() != Role.ADMIN) {
            if (ag.getBarbeiro() == null || !ag.getBarbeiro().getId().equals(currentUser.getId())) {
                throw new IllegalArgumentException("Acesso negado: agendamento não pertence a este barbeiro.");
            }
        }

        repository.deleteById(id);
    }

    // -----------------------------------------------------------------------
    // Regras de horário de funcionamento:
    //   - Segunda a Sábado
    //   - 09:00 às 10:59  (antes do almoço)
    //   - 12:00 às 19:00  (tarde)
    //   - Bloqueado: Domingo e 11:00 às 11:59 (almoço)
    // -----------------------------------------------------------------------
    private void validarHorarioFuncionamento(LocalDateTime dataHora) {
        if (dataHora.getDayOfWeek() == DayOfWeek.SUNDAY) {
            throw new IllegalArgumentException("Não funcionamos aos domingos.");
        }

        int hora = dataHora.getHour();
        int minuto = dataHora.getMinute();

        boolean janelaManhan = hora >= 9 && hora < 11;
        boolean janelaTarde  = hora >= 12 && (hora < 19 || (hora == 19 && minuto == 0));

        if (!janelaManhan && !janelaTarde) {
            throw new IllegalArgumentException(
                "Horário fora do funcionamento. Atendemos seg-sáb das 09:00 às 11:00 e das 12:00 às 19:00.");
        }
    }
}
