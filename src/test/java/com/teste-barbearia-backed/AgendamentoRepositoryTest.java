package com.teste_barbearia; // Ajuste para o seu pacote

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;

@Repository
public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {
    
    // O Spring traduz isso para: SELECT count(*) FROM agendamento WHERE data_hora = ?
    boolean existsByDataHora(LocalDateTime dataHora);
}