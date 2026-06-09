package com.totvs.calculadora.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Dados de entrada para o calculo do emprestimo.
 */
public class CalculoRequest {

    @NotNull(message = "A data inicial e obrigatoria")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dataInicial;

    @NotNull(message = "A data final e obrigatoria")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dataFinal;

    @NotNull(message = "A data de primeiro pagamento e obrigatoria")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate primeiroPagamento;

    @NotNull(message = "O valor do emprestimo e obrigatorio")
    @Positive(message = "O valor do emprestimo deve ser positivo")
    private BigDecimal valorEmprestimo;

    @NotNull(message = "A taxa de juros e obrigatoria")
    @DecimalMin(value = "0.0", inclusive = false, message = "A taxa de juros deve ser positiva")
    private BigDecimal taxaJuros;

    public CalculoRequest() {
    }

    public CalculoRequest(LocalDate dataInicial, LocalDate dataFinal, LocalDate primeiroPagamento,
                          BigDecimal valorEmprestimo, BigDecimal taxaJuros) {
        this.dataInicial = dataInicial;
        this.dataFinal = dataFinal;
        this.primeiroPagamento = primeiroPagamento;
        this.valorEmprestimo = valorEmprestimo;
        this.taxaJuros = taxaJuros;
    }

    public LocalDate getDataInicial() {
        return dataInicial;
    }

    public void setDataInicial(LocalDate dataInicial) {
        this.dataInicial = dataInicial;
    }

    public LocalDate getDataFinal() {
        return dataFinal;
    }

    public void setDataFinal(LocalDate dataFinal) {
        this.dataFinal = dataFinal;
    }

    public LocalDate getPrimeiroPagamento() {
        return primeiroPagamento;
    }

    public void setPrimeiroPagamento(LocalDate primeiroPagamento) {
        this.primeiroPagamento = primeiroPagamento;
    }

    public BigDecimal getValorEmprestimo() {
        return valorEmprestimo;
    }

    public void setValorEmprestimo(BigDecimal valorEmprestimo) {
        this.valorEmprestimo = valorEmprestimo;
    }

    public BigDecimal getTaxaJuros() {
        return taxaJuros;
    }

    public void setTaxaJuros(BigDecimal taxaJuros) {
        this.taxaJuros = taxaJuros;
    }
}
