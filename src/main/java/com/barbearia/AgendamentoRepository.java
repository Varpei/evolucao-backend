package com.barbearia;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Repository
public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {

    boolean existsByDataHora(LocalDateTime dataHora);

    boolean existsByDataHoraAfterAndDataHoraBefore(LocalDateTime after, LocalDateTime before);

    List<Agendamento> findByBarbeiroId(Long barbeiroId);

    List<Agendamento> findByClienteId(Long clienteId);

    List<Agendamento> findByStatus(AgendamentoStatus status);

    List<Agendamento> findByStatusInAndDataHoraBetween(
        Collection<AgendamentoStatus> statuses,
        LocalDateTime from,
        LocalDateTime to
    );

    @Modifying
    @Transactional
    @Query("DELETE FROM Agendamento a WHERE a.cliente.id = :userId OR a.barbeiro.id = :userId")
    void deleteByUsuarioId(@Param("userId") Long userId);
}
