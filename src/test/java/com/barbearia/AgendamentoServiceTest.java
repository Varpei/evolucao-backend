package com.barbearia;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AgendamentoServiceTest {

    @Mock
    private AgendamentoRepository repository;

    @InjectMocks
    private AgendamentoService service;

    private Usuario clienteValido() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNomeCompleto("João Silva");
        usuario.setRole(Role.CLIENTE);
        return usuario;
    }

    private Usuario barbeiroValido() {
        Usuario usuario = new Usuario();
        usuario.setId(2L);
        usuario.setNomeCompleto("Carlos");
        usuario.setRole(Role.BARBEIRO);
        return usuario;
    }

    private Servico servicoValido() {
        Servico s = new Servico();
        s.setId(1L);
        s.setNome("Corte");
        s.setPreco(BigDecimal.valueOf(35.00));
        s.setDuracaoMinutos(30);
        return s;
    }

    @Test
    void deveLancarErroQuandoClienteForNulo() {
        Agendamento agendamento = new Agendamento(LocalDateTime.now().plusDays(1));

        Exception ex = assertThrows(IllegalArgumentException.class, () -> service.agendar(agendamento));
        assertEquals("Agendamento deve estar vinculado a um cliente cadastrado.", ex.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    void deveLancarErroQuandoBarbeiroForNulo() {
        Agendamento agendamento = new Agendamento(LocalDateTime.now().plusDays(1));
        agendamento.setCliente(clienteValido());

        Exception ex = assertThrows(IllegalArgumentException.class, () -> service.agendar(agendamento));
        assertEquals("Agendamento deve estar vinculado a um barbeiro cadastrado.", ex.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    void deveLancarErroQuandoServicoForNulo() {
        Agendamento agendamento = new Agendamento(LocalDateTime.now().plusDays(1));
        agendamento.setCliente(clienteValido());
        agendamento.setBarbeiro(barbeiroValido());

        Exception ex = assertThrows(IllegalArgumentException.class, () -> service.agendar(agendamento));
        assertEquals("Agendamento deve estar vinculado a um serviço cadastrado.", ex.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    void deveLancarErroQuandoAgendamentoForNoPassado() {
        Agendamento agendamento = new Agendamento(LocalDateTime.now().minusDays(1));
        agendamento.setCliente(clienteValido());
        agendamento.setBarbeiro(barbeiroValido());
        agendamento.setServico(servicoValido());

        Exception ex = assertThrows(IllegalArgumentException.class, () -> service.agendar(agendamento));
        assertEquals("Não é possível agendar em um horário no passado.", ex.getMessage());
    }

    @Test
    void deveLancarErroQuandoHorarioJaEstiverOcupado() {
        LocalDateTime dataFutura = LocalDateTime.now().plusDays(1);
        Agendamento agendamento = new Agendamento(dataFutura);
        agendamento.setCliente(clienteValido());
        agendamento.setBarbeiro(barbeiroValido());
        agendamento.setServico(servicoValido());

        when(repository.existsByDataHora(dataFutura)).thenReturn(true);

        Exception ex = assertThrows(IllegalArgumentException.class, () -> service.agendar(agendamento));
        assertEquals("Horário já ocupado.", ex.getMessage());
    }

    @Test
    void deveLancarErroQuandoIntervaloMinimoNaoForRespeitado() {
        LocalDateTime quatorzeHoras = LocalDateTime.now().plusDays(1)
            .withHour(14).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime quatorzeEQuinze = quatorzeHoras.plusMinutes(15);

        Agendamento agendamento = new Agendamento(quatorzeEQuinze);
        agendamento.setCliente(clienteValido());
        agendamento.setBarbeiro(barbeiroValido());
        agendamento.setServico(servicoValido());

        when(repository.existsByDataHora(quatorzeEQuinze)).thenReturn(false);
        when(repository.existsByDataHoraAfterAndDataHoraBefore(
            quatorzeEQuinze.minusMinutes(30),
            quatorzeEQuinze.plusMinutes(30)
        )).thenReturn(true);

        Exception ex = assertThrows(IllegalArgumentException.class, () -> service.agendar(agendamento));
        assertEquals("Intervalo mínimo de 30 minutos não respeitado.", ex.getMessage());
    }

    @Test
    void deveAgendarComSucessoQuandoDadosForemValidos() {
        LocalDateTime dataFutura = LocalDateTime.now().plusDays(1);
        Agendamento agendamento = new Agendamento(dataFutura);
        agendamento.setCliente(clienteValido());
        agendamento.setBarbeiro(barbeiroValido());
        agendamento.setServico(servicoValido());

        when(repository.existsByDataHora(dataFutura)).thenReturn(false);
        when(repository.save(any(Agendamento.class))).thenReturn(agendamento);

        Agendamento salvo = service.agendar(agendamento);

        assertNotNull(salvo);
        verify(repository, times(1)).save(agendamento);
    }
}
