package com.tarifaagua.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "faixa_consumo")
public class FaixaConsumoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_tarifaria_id", nullable = false)
    private CategoriaTarifariaEntity categoriaTarifaria;

    @Column(name = "inicio", nullable = false)
    private int inicio;

    @Column(name = "fim", nullable = false)
    private int fim;

    @Column(name = "valor_unitario", nullable = false, precision = 12, scale = 2)
    private BigDecimal valorUnitario;

    public Long getId() {
        return id;
    }

    public CategoriaTarifariaEntity getCategoriaTarifaria() {
        return categoriaTarifaria;
    }

    public void setCategoriaTarifaria(CategoriaTarifariaEntity categoriaTarifaria) {
        this.categoriaTarifaria = categoriaTarifaria;
    }

    public int getInicio() {
        return inicio;
    }

    public void setInicio(int inicio) {
        this.inicio = inicio;
    }

    public int getFim() {
        return fim;
    }

    public void setFim(int fim) {
        this.fim = fim;
    }

    public BigDecimal getValorUnitario() {
        return valorUnitario;
    }

    public void setValorUnitario(BigDecimal valorUnitario) {
        this.valorUnitario = valorUnitario;
    }
}
