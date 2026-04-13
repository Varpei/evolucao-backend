-- Limpa as tabelas para iniciar testes do zero
-- H2 (desenvolvimento):
DELETE FROM agendamento;
DELETE FROM usuario;

-- PostgreSQL (produção):
-- TRUNCATE TABLE agendamento RESTART IDENTITY CASCADE;
-- TRUNCATE TABLE usuario RESTART IDENTITY CASCADE;
