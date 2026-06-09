package com.totvs.calculadora.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Representa uma linha da grid de resultado, equivalente a uma linha da planilha
 * Calculadora_Emprestimos.xlsx (colunas A a J).
 */
public class LinhaResultado {

    @JsonFormat(pattern = "yyyy-MM-dd")
    private final LocalDate dataCompetencia;
    private final BigDecimal valorEmprestimo;
    private final BigDecimal saldoDevedor;
    private final String consolidada;
    private final BigDecimal total;
    private final BigDecimal amortizacao;
    private final BigDecimal saldo;
    private final BigDecimal provisao;
    private final BigDecimal acumulado;
    private final BigDecimal pago;

    public LinhaResultado(LocalDate dataCompetencia, BigDecimal valorEmprestimo, BigDecimal saldoDevedor,
                          String consolidada, BigDecimal total, BigDecimal amortizacao, BigDecimal saldo,
                          BigDecimal provisao, BigDecimal acumulado, BigDecimal pago) {
        this.dataCompetencia = dataCompetencia;
        this.valorEmprestimo = valorEmprestimo;
        this.saldoDevedor = saldoDevedor;
        this.consolidada = consolidada;
        this.total = total;
        this.amortizacao = amortizacao;
        this.saldo = saldo;
        this.provisao = provisao;
        this.acumulado = acumulado;
        this.pago = pago;
    }

    public LocalDate getDataCompetencia() {
        return dataCompetencia;
    }

    public BigDecimal getValorEmprestimo() {
        return valorEmprestimo;
    }

    public BigDecimal getSaldoDevedor() {
        return saldoDevedor;
    }

    public String getConsolidada() {
        return consolidada;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public BigDecimal getAmortizacao() {
        return amortizacao;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public BigDecimal getProvisao() {
        return provisao;
    }

    public BigDecimal getAcumulado() {
        return acumulado;
    }

    public BigDecimal getPago() {
        return pago;
    }
}
