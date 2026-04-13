package com.barbearia;

public record BarbeiroRequest(
    String nomeCompleto,
    String cpf,
    String email,
    String telefone,
    String senha
) {}
