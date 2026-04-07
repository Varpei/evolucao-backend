package com.teste_barbearia; // Ajuste para o seu pacote

import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
public class AgendamentoService {

    private final AgendamentoRepository repository;

    // Injeção de dependência pelo construtor (Melhor prática em Java)
    public AgendamentoService(AgendamentoRepository repository) {
        this.repository = repository;
    }

    public Agendamento agendar(Agendamento agendamento) {
        // Regra 1: Valida se a data é no passado
        if (agendamento.getDataHora().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Não é possível agendar em um horário no passado.");
        }

        // Regra 2: Valida se o horário já está ocupado no banco
        if (repository.existsByDataHora(agendamento.getDataHora())) {
            throw new IllegalArgumentException("Horário já ocupado.");
        }

        // Regra 3: Salva e retorna com sucesso
        return repository.save(agendamento);
    }
}