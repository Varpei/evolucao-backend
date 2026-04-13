package com.barbearia;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Agendamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime dataHora;

    @ManyToOne
    @JoinColumn(name = "cliente_id")
    private Usuario cliente;

    @ManyToOne
    @JoinColumn(name = "barbeiro_id")
    private Usuario barbeiro;

    @ManyToOne
    @JoinColumn(name = "servico_id")
    private Servico servico;

    @Enumerated(EnumType.STRING)
    private AgendamentoStatus status = AgendamentoStatus.AGENDADO;

    /** Preenchido quando o cliente escolhe "Outros" como serviço. */
    private String descricaoPersonalizada;

    public Agendamento() {}

    public Agendamento(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public Long getId() { return id; }

    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }

    public Usuario getCliente() { return cliente; }
    public void setCliente(Usuario cliente) { this.cliente = cliente; }

    public Usuario getBarbeiro() { return barbeiro; }
    public void setBarbeiro(Usuario barbeiro) { this.barbeiro = barbeiro; }

    public Servico getServico() { return servico; }
    public void setServico(Servico servico) { this.servico = servico; }

    public AgendamentoStatus getStatus() { return status; }
    public void setStatus(AgendamentoStatus status) { this.status = status; }

    public String getDescricaoPersonalizada() { return descricaoPersonalizada; }
    public void setDescricaoPersonalizada(String descricaoPersonalizada) {
        this.descricaoPersonalizada = descricaoPersonalizada;
    }
}
