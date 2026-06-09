package com.totvs.calculadora.service;

import com.totvs.calculadora.dto.CalculoRequest;
import com.totvs.calculadora.dto.LinhaResultado;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes do servico de calculo.
 *
 * O cenario base usa exatamente os parametros da planilha Calculadora_Emprestimos.xlsx
 * (emprestimo de 140.000, taxa de 7%, de 01/01/2024 a 01/01/2034, primeiro pagamento
 * em 15/02/2024) e confere os valores conhecidos da planilha/documento.
 */
class CalculadoraServiceTest {

    private final CalculadoraService service = new CalculadoraService(new FeriadoService());

    private CalculoRequest requestPadrao() {
        return new CalculoRequest(
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2034, 1, 1),
                LocalDate.of(2024, 2, 15),
                new BigDecimal("140000"),
                new BigDecimal("0.07")
        );
    }

    @Test
    @DisplayName("Deve reproduzir os valores conhecidos da planilha nas primeiras linhas")
    void deveReproduzirValoresDaPlanilha() {
        List<LinhaResultado> linhas = service.calcular(requestPadrao());

        LinhaResultado liberacao = linhas.get(0);
        assertThat(liberacao.getDataCompetencia()).isEqualTo(LocalDate.of(2024, 1, 1));
        assertThat(liberacao.getSaldoDevedor()).isEqualByComparingTo("140000.00");
        assertThat(liberacao.getConsolidada()).isEmpty();

        LinhaResultado fimJaneiro = linhas.get(1);
        assertThat(fimJaneiro.getDataCompetencia()).isEqualTo(LocalDate.of(2024, 1, 31));
        assertThat(fimJaneiro.getProvisao()).isEqualByComparingTo("791.58");
        assertThat(fimJaneiro.getSaldoDevedor()).isEqualByComparingTo("140791.58");

        LinhaResultado primeiraParcela = linhas.get(2);
        assertThat(primeiraParcela.getDataCompetencia()).isEqualTo(LocalDate.of(2024, 2, 15));
        assertThat(primeiraParcela.getConsolidada()).isEqualTo("1/120");
        assertThat(primeiraParcela.getAmortizacao()).isEqualByComparingTo("1166.67");
        assertThat(primeiraParcela.getPago()).isEqualByComparingTo("1189.05");
        assertThat(primeiraParcela.getTotal()).isEqualByComparingTo("2355.71");
        assertThat(primeiraParcela.getSaldo()).isEqualByComparingTo("138833.33");
    }

    @Test
    @DisplayName("Deve gerar exatamente 120 parcelas no cenario padrao")
    void deveGerarCentoEVinteParcelas() {
        List<LinhaResultado> linhas = service.calcular(requestPadrao());

        long parcelas = linhas.stream()
                .filter(l -> !l.getConsolidada().isEmpty())
                .count();
        assertThat(parcelas).isEqualTo(120);
    }

    @Test
    @DisplayName("A primeira linha deve ser a data inicial e a ultima deve ser a data final")
    void deveIniciarNaDataInicialETerminarNaDataFinal() {
        List<LinhaResultado> linhas = service.calcular(requestPadrao());

        assertThat(linhas.get(0).getDataCompetencia()).isEqualTo(LocalDate.of(2024, 1, 1));
        assertThat(linhas.get(linhas.size() - 1).getDataCompetencia()).isEqualTo(LocalDate.of(2034, 1, 1));
    }

    @Test
    @DisplayName("A data final deve sempre conter uma parcela")
    void dataFinalDeveSerParcela() {
        List<LinhaResultado> linhas = service.calcular(requestPadrao());

        LinhaResultado ultima = linhas.get(linhas.size() - 1);
        assertThat(ultima.getConsolidada()).isNotEmpty();
    }

    @Test
    @DisplayName("Quando o dia do pagamento nao existe no mes, deve usar o fim do mes")
    void deveAjustarParaFimDoMesQuandoDiaNaoExiste() {
        // Primeiro pagamento em 31/01: fevereiro nao tem dia 31, deve cair em 29/02/2024.
        CalculoRequest request = new CalculoRequest(
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 12, 31),
                LocalDate.of(2024, 1, 31),
                new BigDecimal("10000"),
                new BigDecimal("0.07")
        );

        List<LinhaResultado> linhas = service.calcular(request);

        boolean temFimDeFevereiro = linhas.stream()
                .anyMatch(l -> l.getDataCompetencia().equals(LocalDate.of(2024, 2, 29))
                        && !l.getConsolidada().isEmpty());
        assertThat(temFimDeFevereiro).isTrue();
    }

    @Test
    @DisplayName("Deve deslocar a parcela para o proximo dia util em feriado/fim de semana")
    void deveDeslocarParaProximoDiaUtil() {
        List<LinhaResultado> linhas = service.calcular(requestPadrao());

        List<LocalDate> datasParcela = linhas.stream()
                .filter(l -> !l.getConsolidada().isEmpty())
                .map(LinhaResultado::getDataCompetencia)
                .collect(Collectors.toList());

        // 15/11/2024 (Proclamacao da Republica, sexta) -> parcela cai em 18/11/2024 (segunda).
        assertThat(datasParcela).contains(LocalDate.of(2024, 11, 18));
        assertThat(datasParcela).doesNotContain(LocalDate.of(2024, 11, 15));
    }

    @Test
    @DisplayName("Deve recusar data final menor ou igual a data inicial")
    void deveRecusarDataFinalInvalida() {
        CalculoRequest request = new CalculoRequest(
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2023, 12, 31),
                LocalDate.of(2024, 1, 15),
                new BigDecimal("10000"),
                new BigDecimal("0.07")
        );

        assertThatThrownBy(() -> service.calcular(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("data final");
    }

    @Test
    @DisplayName("Deve recusar primeiro pagamento fora do intervalo entre inicial e final")
    void deveRecusarPrimeiroPagamentoInvalido() {
        CalculoRequest request = new CalculoRequest(
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 12, 31),
                LocalDate.of(2025, 1, 15),
                new BigDecimal("10000"),
                new BigDecimal("0.07")
        );

        assertThatThrownBy(() -> service.calcular(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("primeiro pagamento");
    }
}
