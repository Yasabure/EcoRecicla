package br.com.ecorecicla.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
public class RegistroResiduo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Município é obrigatório")
    private String municipio;

    @NotBlank(message = "Estado é obrigatório")
    private String estado;

    @NotNull(message = "Quantidade gerada é obrigatória")
    @DecimalMin(value = "0.0", message = "Quantidade gerada não pode ser negativa")
    private Double quantidadeGerada;

    @NotNull(message = "Taxa de reciclagem é obrigatória")
    @DecimalMin(value = "0.0", message = "Taxa de reciclagem deve ser no mínimo 0")
    @DecimalMax(value = "100.0", message = "Taxa de reciclagem deve ser no máximo 100")
    private Double taxaReciclagem;

    @NotNull(message = "Ano é obrigatório")
    @Min(value = 2000, message = "Ano deve ser maior ou igual a 2000")
    private Integer ano;

    public RegistroResiduo() {
    }

    public RegistroResiduo(String municipio, String estado, Double quantidadeGerada, Double taxaReciclagem, Integer ano) {
        this.municipio = municipio;
        this.estado = estado;
        this.quantidadeGerada = quantidadeGerada;
        this.taxaReciclagem = taxaReciclagem;
        this.ano = ano;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMunicipio() {
        return municipio;
    }

    public void setMunicipio(String municipio) {
        this.municipio = municipio;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Double getQuantidadeGerada() {
        return quantidadeGerada;
    }

    public void setQuantidadeGerada(Double quantidadeGerada) {
        this.quantidadeGerada = quantidadeGerada;
    }

    public Double getTaxaReciclagem() {
        return taxaReciclagem;
    }

    public void setTaxaReciclagem(Double taxaReciclagem) {
        this.taxaReciclagem = taxaReciclagem;
    }

    public Integer getAno() {
        return ano;
    }

    public void setAno(Integer ano) {
        this.ano = ano;
    }
}
