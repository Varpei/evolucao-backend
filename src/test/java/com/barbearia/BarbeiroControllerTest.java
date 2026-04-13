package com.barbearia;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BarbeiroController.class)
@WithMockUser
public class BarbeiroControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BarbeiroService service;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private UsuarioService usuarioService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void deveRetornar201QuandoBarbeiroCriadoComSucesso() throws Exception {
        Barbeiro barbeiro = new Barbeiro("Carlos");
        Barbeiro salvo = new Barbeiro("Carlos");
        salvo.setId(1L);

        when(service.salvar(any(Barbeiro.class))).thenReturn(salvo);

        mockMvc.perform(post("/barbeiros")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(barbeiro)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Carlos"));
    }

    @Test
    void deveRetornar200QuandoListarBarbeiros() throws Exception {
        Barbeiro b1 = new Barbeiro("Carlos");
        b1.setId(1L);
        Barbeiro b2 = new Barbeiro("Pedro");
        b2.setId(2L);

        when(service.listar()).thenReturn(List.of(b1, b2));

        mockMvc.perform(get("/barbeiros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nome").value("Carlos"))
                .andExpect(jsonPath("$[1].nome").value("Pedro"));
    }
}
