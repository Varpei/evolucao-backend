package com.barbearia;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BarbeiroServiceTest {

    @Mock
    private BarbeiroRepository repository;

    @InjectMocks
    private BarbeiroService service;

    @Test
    void deveCadastrarBarbeiroComSucesso() {
        Barbeiro barbeiro = new Barbeiro("Carlos");
        when(repository.save(any(Barbeiro.class))).thenReturn(barbeiro);

        Barbeiro salvo = service.salvar(barbeiro);

        assertNotNull(salvo);
        verify(repository, times(1)).save(barbeiro);
    }

    @Test
    void deveListarBarbeiros() {
        Barbeiro b1 = new Barbeiro("Carlos");
        b1.setId(1L);
        Barbeiro b2 = new Barbeiro("Pedro");
        b2.setId(2L);

        when(repository.findAll()).thenReturn(List.of(b1, b2));

        List<Barbeiro> resultado = service.listar();

        assertEquals(2, resultado.size());
        verify(repository, times(1)).findAll();
    }
}
