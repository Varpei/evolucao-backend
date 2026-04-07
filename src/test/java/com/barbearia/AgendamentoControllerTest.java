package com.barbearia;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AgendamentoController.class)
public class AgendamentoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AgendamentoService service;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void deveRetornar201QuandoAgendamentoCriadoComSucesso() throws Exception {
        LocalDateTime dataFutura = LocalDateTime.now().plusDays(1);
        Agendamento agendamento = new Agendamento(dataFutura);

        when(service.agendar(any(Agendamento.class))).thenReturn(agendamento);

        mockMvc.perform(post("/agendamentos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(agendamento)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.dataHora").exists());
    }

    @Test
    void deveRetornar400QuandoAgendamentoConflitar() throws Exception {
        LocalDateTime dataFutura = LocalDateTime.now().plusDays(1);
        Agendamento agendamento = new Agendamento(dataFutura);

        when(service.agendar(any(Agendamento.class)))
                .thenThrow(new IllegalArgumentException("Horário já ocupado."));

        mockMvc.perform(post("/agendamentos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(agendamento)))
                .andExpect(status().isBadRequest());
    }
}
