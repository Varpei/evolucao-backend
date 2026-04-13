package com.barbearia;

public record RegistroRequest(
    String nomeCompleto,
    String cpf,
    String email,
    String telefone,
    Role role,
    String senha
) {}
