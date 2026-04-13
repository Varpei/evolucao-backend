package com.barbearia;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AgendamentoController.class)
@WithMockUser
public class AgendamentoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AgendamentoService service;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    @MockitoBean
    private ServicoRepository servicoRepository;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private UsuarioService usuarioService;

    @Autowired
    private ObjectMapper objectMapper;

    private Usuario barbeiroComId() {
        Usuario u = new Usuario();
        u.setId(1L);
        u.setNomeCompleto("Carlos");
        u.setRole(Role.BARBEIRO);
        return u;
    }

    private Servico servicoComId() {
        Servico s = new Servico();
        s.setId(1L);
        s.setNome("Corte");
        s.setPreco(BigDecimal.valueOf(35.00));
        s.setDuracaoMinutos(30);
        return s;
    }

    private Agendamento agendamentoMock() {
        LocalDateTime dataFutura = LocalDateTime.now().plusDays(1);
        Agendamento a = new Agendamento(dataFutura);
        a.setBarbeiro(barbeiroComId());
        a.setServico(servicoComId());
        return a;
    }

    @Test
    @WithMockUser(roles = "CLIENTE")
    void deveRetornar201QuandoAgendamentoCriadoComSucesso() throws Exception {
        CriarAgendamentoRequest request = new CriarAgendamentoRequest(
            1L, 1L, LocalDateTime.now().plusDays(1), null);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(barbeiroComId()));
        when(servicoRepository.findById(1L)).thenReturn(Optional.of(servicoComId()));
        when(service.agendar(any(Agendamento.class))).thenReturn(agendamentoMock());

        mockMvc.perform(post("/agendamentos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.dataHora").exists());
    }

    @Test
    @WithMockUser(roles = "CLIENTE")
    void deveRetornar400QuandoAgendamentoConflitar() throws Exception {
        CriarAgendamentoRequest request = new CriarAgendamentoRequest(
            1L, 1L, LocalDateTime.now().plusDays(1), null);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(barbeiroComId()));
        when(servicoRepository.findById(1L)).thenReturn(Optional.of(servicoComId()));
        when(service.agendar(any(Agendamento.class)))
            .thenThrow(new IllegalArgumentException("Horário já ocupado."));

        mockMvc.perform(post("/agendamentos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRetornar200QuandoListarAgendamentos() throws Exception {
        when(service.listar(any(), any())).thenReturn(List.of(agendamentoMock()));

        mockMvc.perform(get("/agendamentos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].dataHora").exists());
    }
}
