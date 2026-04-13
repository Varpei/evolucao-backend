package com.barbearia;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ClienteServiceTest {

    @Mock
    private ClienteRepository repository;

    @InjectMocks
    private ClienteService service;

    @Test
    void deveCadastrarClienteComSucesso() {
        Cliente cliente = new Cliente("João Silva", "joao@email.com", "11999999999", "senha123");

        when(repository.existsByEmail("joao@email.com")).thenReturn(false);
        when(repository.save(any(Cliente.class))).thenReturn(cliente);

        Cliente salvo = service.salvar(cliente);

        assertNotNull(salvo);
        verify(repository, times(1)).save(cliente);
    }

    @Test
    void deveLancarErroQuandoEmailJaExistir() {
        Cliente cliente = new Cliente("Maria Souza", "maria@email.com", "11988888888", "senha456");

        when(repository.existsByEmail("maria@email.com")).thenReturn(true);

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            service.salvar(cliente);
        });

        assertEquals("E-mail já cadastrado.", exception.getMessage());
        verify(repository, never()).save(any());
    }
}
