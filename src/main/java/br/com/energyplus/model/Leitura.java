package br.com.energyplus.model;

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
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "leituras", uniqueConstraints = @UniqueConstraint(columnNames = {"unidade_consumidora_id", "data_leitura"}))
public class Leitura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "data_leitura", nullable = false)
    private LocalDate dataLeitura;

    @Column(name = "valor_medidor", nullable = false, precision = 12, scale = 3)
    private BigDecimal valorMedidor;

    @Column(name = "consumo_kwh", nullable = false, precision = 12, scale = 3)
    private BigDecimal consumoKwh;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoLeitura tipo;

    private String observacao;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "unidade_consumidora_id", nullable = false)
    private UnidadeConsumidora unidadeConsumidora;

    public Long getId() {
        return id;
    }

    public LocalDate getDataLeitura() {
        return dataLeitura;
    }

    public void setDataLeitura(LocalDate dataLeitura) {
        this.dataLeitura = dataLeitura;
    }

    public BigDecimal getValorMedidor() {
        return valorMedidor;
    }

    public void setValorMedidor(BigDecimal valorMedidor) {
        this.valorMedidor = valorMedidor;
    }

    public BigDecimal getConsumoKwh() {
        return consumoKwh;
    }

    public void setConsumoKwh(BigDecimal consumoKwh) {
        this.consumoKwh = consumoKwh;
    }

    public TipoLeitura getTipo() {
        return tipo;
    }

    public void setTipo(TipoLeitura tipo) {
        this.tipo = tipo;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    public UnidadeConsumidora getUnidadeConsumidora() {
        return unidadeConsumidora;
    }

    public void setUnidadeConsumidora(UnidadeConsumidora unidadeConsumidora) {
        this.unidadeConsumidora = unidadeConsumidora;
    }
}
