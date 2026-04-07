package com.barbearia;

import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
public class AgendamentoService {

    private final AgendamentoRepository repository;

    public AgendamentoService(AgendamentoRepository repository) {
        this.repository = repository;
    }

    public Agendamento agendar(Agendamento agendamento) {
        LocalDateTime dataHora = agendamento.getDataHora();

        if (dataHora.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Não é possível agendar em um horário no passado.");
        }

        if (repository.existsByDataHora(dataHora)) {
            throw new IllegalArgumentException("Horário já ocupado.");
        }

        if (repository.existsByDataHoraAfterAndDataHoraBefore(
                dataHora.minusMinutes(30), dataHora.plusMinutes(30))) {
            throw new IllegalArgumentException("Intervalo mínimo de 30 minutos não respeitado.");
        }

        return repository.save(agendamento);
    }
}
