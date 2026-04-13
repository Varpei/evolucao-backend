# Projeto: Sistema de Agendamento Barbearia

## Visão Geral
API para gestão de horários de cortes de cabelo, evitando conflitos de agenda e garantindo persistência de dados.

## Stack Tecnológica
- **Linguagem:** Java 21 (LTS)
- **Framework:** Spring Boot 4.0.x
- **Build Tool:** Maven
- **Banco de Dados:** PostgreSQL 16 (Rodando via Docker)
- **ORM:** Spring Data JPA
- **Migrações:** Flyway (para histórico de mudanças no banco)

## Entidades (Esboço do Banco)
- **Cliente:** id, nome, telefone, email.
- **Agendamento:** id, cliente_id, data_hora, status (PENDENTE, CONFIRMADO, CANCELADO).

## Regras de Negócio
1. Um agendamento não pode ser criado em horário passado.
2. Não pode haver dois agendamentos no mesmo horário (conflito).
3. O intervalo mínimo entre cortes é de 30 minutos.
4. O sistema deve permitir o cadastro de Clientes contendo Nome, Email, Telefone e Senha.
5. Não é permitido cadastrar dois clientes com o mesmo email.
6. Todo Agendamento deve estar vinculado a um Cliente cadastrado.
7. O sistema possui a entidade Barbeiro contendo Nome e ID.
8. Todo Agendamento deve estar vinculado obrigatoriamente a um Cliente e a um Barbeiro.
9. O sistema deve permitir a listagem de todos os barbeiros disponíveis para o cliente escolher.
10. O sistema deve permitir a listagem de todos os agendamentos para a visualização no calendário.