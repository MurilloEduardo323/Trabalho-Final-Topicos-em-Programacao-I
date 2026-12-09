package br.unitins.tp1.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

@Entity
public class Produto extends DefaultEntity {

    @NotBlank
    @Size(max = 120)
    @Column(nullable = false)
    private String nome;

    @Size(max = 1000)
    @Column(length = 1000)
    private String descricao;

    @Positive
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    @PositiveOrZero
    @Column(nullable = false)
    private Integer estoque;

    // peso liquido da embalagem (ex.: 900 g)
    @Positive
    private Integer pesoGramas;

    private String sabor;

    // tamanho da dose (scoop) em gramas
    @Positive
    private Integer doseGramas;

    // quantidade de proteina por dose em gramas
    @Positive
    @Column(precision = 5, scale = 1)
    private BigDecimal proteinaPorDose;

    @Column(name = "idTipoProteina")
    private TipoProteina tipoProteina;

    // Agregacao: a marca existe independente do produto
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_marca", nullable = false)
    private Marca marca;

    @Column(nullable = false)
    private Boolean ativo = true;

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }

    public Integer getEstoque() {
        return estoque;
    }

    public void setEstoque(Integer estoque) {
        this.estoque = estoque;
    }

    public Integer getPesoGramas() {
        return pesoGramas;
    }

    public void setPesoGramas(Integer pesoGramas) {
        this.pesoGramas = pesoGramas;
    }

    public String getSabor() {
        return sabor;
    }

    public void setSabor(String sabor) {
        this.sabor = sabor;
    }

    public Integer getDoseGramas() {
        return doseGramas;
    }

    public void setDoseGramas(Integer doseGramas) {
        this.doseGramas = doseGramas;
    }

    public BigDecimal getProteinaPorDose() {
        return proteinaPorDose;
    }

    public void setProteinaPorDose(BigDecimal proteinaPorDose) {
        this.proteinaPorDose = proteinaPorDose;
    }

    public TipoProteina getTipoProteina() {
        return tipoProteina;
    }

    public void setTipoProteina(TipoProteina tipoProteina) {
        this.tipoProteina = tipoProteina;
    }

    public Marca getMarca() {
        return marca;
    }

    public void setMarca(Marca marca) {
        this.marca = marca;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    public boolean disponivel() {
        return Boolean.TRUE.equals(ativo) && estoque != null && estoque > 0;
    }

    public Integer quantidadeDoses() {
        if (pesoGramas == null || doseGramas == null || doseGramas == 0) {
            return null;
        }
        return pesoGramas / doseGramas;
    }
}
