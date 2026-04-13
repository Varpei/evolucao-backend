package com.barbearia;

import java.time.LocalDateTime;

public record CriarAgendamentoRequest(
    Long barbeiroId,
    Long servicoId,
    LocalDateTime dataHora,
    String descricaoPersonalizada
) {}
