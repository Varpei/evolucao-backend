package com.barbearia;

public record AuthResponse(String token, Long id, Role role) {}
