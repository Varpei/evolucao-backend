package com.barbearia;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AgendamentoServiceTest {

    @Mock
    private AgendamentoRepository repository;

    @InjectMocks
    private AgendamentoService service;

    @Test
    void deveLancarErroQuandoAgendamentoForNoPassado() {
        LocalDateTime dataPassada = LocalDateTime.now().minusDays(1);
        Agendamento agendamento = new Agendamento(dataPassada);

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            service.agendar(agendamento);
        });

        assertEquals("Não é possível agendar em um horário no passado.", exception.getMessage());
    }

    @Test
    void deveLancarErroQuandoHorarioJaEstiverOcupado() {
        LocalDateTime dataFutura = LocalDateTime.now().plusDays(1);
        Agendamento novoAgendamento = new Agendamento(dataFutura);

        when(repository.existsByDataHora(dataFutura)).thenReturn(true);

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            service.agendar(novoAgendamento);
        });

        assertEquals("Horário já ocupado.", exception.getMessage());
    }

    @Test
    void deveLancarErroQuandoIntervaloMinimoNaoForRespeitado() {
        LocalDateTime quatorzeHoras = LocalDateTime.now().plusDays(1).withHour(14).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime quatorzeEQuinze = quatorzeHoras.plusMinutes(15);
        Agendamento novoAgendamento = new Agendamento(quatorzeEQuinze);

        when(repository.existsByDataHora(quatorzeEQuinze)).thenReturn(false);
        when(repository.existsByDataHoraAfterAndDataHoraBefore(
            quatorzeEQuinze.minusMinutes(30),
            quatorzeEQuinze.plusMinutes(30)
        )).thenReturn(true);

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            service.agendar(novoAgendamento);
        });

        assertEquals("Intervalo mínimo de 30 minutos não respeitado.", exception.getMessage());
    }

    @Test
    void deveAgendarComSucessoQuandoDadosForemValidos() {
        LocalDateTime dataFutura = LocalDateTime.now().plusDays(1);
        Agendamento agendamento = new Agendamento(dataFutura);

        when(repository.existsByDataHora(dataFutura)).thenReturn(false);
        when(repository.save(any(Agendamento.class))).thenReturn(agendamento);

        Agendamento salvo = service.agendar(agendamento);

        assertNotNull(salvo);
        verify(repository, times(1)).save(agendamento);
    }
}
