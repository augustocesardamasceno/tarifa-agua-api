package com.tarifaagua.persistence.entity;

import com.tarifaagua.domain.CategoriaConsumidor;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "categoria_tarifaria")
public class CategoriaTarifariaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tabela_tarifaria_id", nullable = false)
    private TabelaTarifariaEntity tabelaTarifaria;

    @Enumerated(EnumType.STRING)
    @Column(name = "categoria", nullable = false)
    private CategoriaConsumidor categoria;

    @OneToMany(
            mappedBy = "categoriaTarifaria",
            fetch = FetchType.LAZY,
            cascade = {CascadeType.PERSIST, CascadeType.MERGE}
    )
    @OrderBy("inicio ASC")
    private List<FaixaConsumoEntity> faixas = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public TabelaTarifariaEntity getTabelaTarifaria() {
        return tabelaTarifaria;
    }

    public void setTabelaTarifaria(TabelaTarifariaEntity tabelaTarifaria) {
        this.tabelaTarifaria = tabelaTarifaria;
    }

    public CategoriaConsumidor getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaConsumidor categoria) {
        this.categoria = categoria;
    }

    public List<FaixaConsumoEntity> getFaixas() {
        return faixas;
    }

    public void setFaixas(List<FaixaConsumoEntity> faixas) {
        this.faixas = faixas;
    }
}
