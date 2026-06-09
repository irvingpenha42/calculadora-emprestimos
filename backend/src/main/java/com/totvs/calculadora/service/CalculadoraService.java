package com.totvs.calculadora.service;

import com.totvs.calculadora.dto.CalculoRequest;
import com.totvs.calculadora.dto.LinhaResultado;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Servico responsavel por reproduzir o calculo da planilha Calculadora_Emprestimos.xlsx.
 *
 * Regras de montagem da grid:
 * <ul>
 *   <li>A data inicial, a data final e todos os fins de mes entre elas aparecem na grid;</li>
 *   <li>Todos os meses entre o primeiro pagamento e a data final tem uma parcela no dia
 *       do primeiro pagamento, ajustada para fim de mes quando o dia nao existir e deslocada
 *       para o proximo dia util quando cair em fim de semana ou feriado;</li>
 *   <li>A data final e sempre uma parcela.</li>
 * </ul>
 *
 * Formulas (equivalentes as colunas da planilha):
 * <ul>
 *   <li>Amortizacao (F) = valorEmprestimo / qtdParcelas, apenas nas linhas com parcela;</li>
 *   <li>Provisao de juros (H) = ((1 + taxa)^(dias/360) - 1) * (saldoAnterior + acumuladoAnterior);</li>
 *   <li>Juros pago (J) = acumuladoAnterior + provisao, apenas nas linhas com parcela;</li>
 *   <li>Acumulado (I) = acumuladoAnterior + provisao - pago;</li>
 *   <li>Saldo do principal (G) = saldoAnterior - amortizacao;</li>
 *   <li>Saldo devedor (C) = saldo + acumulado;</li>
 *   <li>Total (E) = amortizacao + pago.</li>
 * </ul>
 */
@Service
public class CalculadoraService {

    /** Base de dias fixa (celula F2 da planilha). */
    private static final int BASE_DIAS = 360;

    /** Escala interna usada nos calculos intermediarios. */
    private static final int ESCALA_CALCULO = 12;

    /** Escala de apresentacao (2 casas decimais). */
    private static final int ESCALA_SAIDA = 2;

    /** Marcador de linha com parcela no mapa de datas. */
    private static final int COM_PARCELA = 1;

    /** Marcador de linha apenas de competencia (sem parcela). */
    private static final int SEM_PARCELA = 0;

    private final FeriadoService feriadoService;

    public CalculadoraService(FeriadoService feriadoService) {
        this.feriadoService = feriadoService;
    }

    /**
     * Executa o calculo completo do emprestimo.
     *
     * @param request dados de entrada ja validados
     * @return lista de linhas da grid, em ordem cronologica
     */
    public List<LinhaResultado> calcular(CalculoRequest request) {
        validarRegras(request);

        TreeMap<LocalDate, Integer> linhas = montarLinhas(request);

        BigDecimal valor = request.getValorEmprestimo();
        BigDecimal taxa = request.getTaxaJuros();
        int qtdParcelas = contarParcelas(linhas);
        BigDecimal amortizacaoFixa = valor.divide(BigDecimal.valueOf(qtdParcelas), ESCALA_CALCULO, RoundingMode.HALF_UP);

        List<LinhaResultado> resultado = new ArrayList<>(linhas.size());

        BigDecimal saldoAnterior = valor;
        BigDecimal acumuladoAnterior = BigDecimal.ZERO;
        LocalDate dataAnterior = null;
        boolean primeiraLinha = true;
        int numeroParcela = 0;

        for (Map.Entry<LocalDate, Integer> entry : linhas.entrySet()) {
            LocalDate data = entry.getKey();
            boolean temParcela = entry.getValue() == COM_PARCELA;

            BigDecimal amortizacao;
            BigDecimal provisao;
            BigDecimal pago;
            BigDecimal acumulado;
            BigDecimal saldo;
            BigDecimal valorEmprestimoLinha = BigDecimal.ZERO;
            String consolidada = "";

            if (primeiraLinha) {
                // Linha de liberacao do emprestimo: sem juros nem amortizacao.
                valorEmprestimoLinha = valor;
                amortizacao = BigDecimal.ZERO;
                provisao = BigDecimal.ZERO;
                pago = BigDecimal.ZERO;
                acumulado = BigDecimal.ZERO;
                saldo = valor;
            } else {
                long dias = ChronoUnit.DAYS.between(dataAnterior, data);
                provisao = calcularProvisao(taxa, dias, saldoAnterior.add(acumuladoAnterior));

                if (temParcela) {
                    numeroParcela++;
                    consolidada = numeroParcela + "/" + qtdParcelas;
                    amortizacao = amortizacaoFixa;
                    pago = acumuladoAnterior.add(provisao);
                } else {
                    amortizacao = BigDecimal.ZERO;
                    pago = BigDecimal.ZERO;
                }

                acumulado = acumuladoAnterior.add(provisao).subtract(pago);
                saldo = saldoAnterior.subtract(amortizacao);
            }

            BigDecimal saldoDevedor = saldo.add(acumulado);
            BigDecimal total = amortizacao.add(pago);

            resultado.add(new LinhaResultado(
                    data,
                    arredondar(valorEmprestimoLinha),
                    arredondar(saldoDevedor),
                    consolidada,
                    arredondar(total),
                    arredondar(amortizacao),
                    arredondar(saldo),
                    arredondar(provisao),
                    arredondar(acumulado),
                    arredondar(pago)
            ));

            saldoAnterior = saldo;
            acumuladoAnterior = acumulado;
            dataAnterior = data;
            primeiraLinha = false;
        }

        return resultado;
    }

    /**
     * Provisao de juros: ((1 + taxa)^(dias/base) - 1) * baseDeJuros.
     * Reproduz a formula H da planilha usando capitalizacao composta pro-rata-die.
     */
    private BigDecimal calcularProvisao(BigDecimal taxa, long dias, BigDecimal baseDeJuros) {
        double fator = Math.pow(1.0 + taxa.doubleValue(), (double) dias / BASE_DIAS) - 1.0;
        return BigDecimal.valueOf(fator)
                .multiply(baseDeJuros)
                .setScale(ESCALA_CALCULO, RoundingMode.HALF_UP);
    }

    /**
     * Monta o conjunto ordenado de datas da grid e marca quais possuem parcela.
     */
    private TreeMap<LocalDate, Integer> montarLinhas(CalculoRequest request) {
        TreeMap<LocalDate, Integer> linhas = new TreeMap<>();

        // Data inicial (liberacao) e fins de mes ate a data final.
        linhas.put(request.getDataInicial(), SEM_PARCELA);
        YearMonth competencia = YearMonth.from(request.getDataInicial());
        YearMonth ultima = YearMonth.from(request.getDataFinal());
        while (!competencia.isAfter(ultima)) {
            LocalDate fimMes = competencia.atEndOfMonth();
            if (!fimMes.isBefore(request.getDataInicial()) && !fimMes.isAfter(request.getDataFinal())) {
                linhas.putIfAbsent(fimMes, SEM_PARCELA);
            }
            competencia = competencia.plusMonths(1);
        }

        // Parcelas mensais a partir do primeiro pagamento ate a data final.
        int diaBase = request.getPrimeiroPagamento().getDayOfMonth();
        YearMonth mesParcela = YearMonth.from(request.getPrimeiroPagamento());
        while (true) {
            LocalDate dataParcela = ajustarParaDiaUtil(mesParcela, diaBase);
            if (dataParcela.isAfter(request.getDataFinal())) {
                break;
            }
            linhas.put(dataParcela, COM_PARCELA);
            mesParcela = mesParcela.plusMonths(1);
        }

        // A data final sempre e uma parcela.
        linhas.put(request.getDataFinal(), COM_PARCELA);

        return linhas;
    }

    /**
     * Calcula a data de parcela de um mes: aplica o dia base (limitado ao ultimo dia do mes)
     * e desloca para o proximo dia util.
     */
    private LocalDate ajustarParaDiaUtil(YearMonth mes, int diaBase) {
        int dia = Math.min(diaBase, mes.lengthOfMonth());
        return feriadoService.proximoDiaUtil(mes.atDay(dia));
    }

    private int contarParcelas(TreeMap<LocalDate, Integer> linhas) {
        return (int) linhas.values().stream().filter(v -> v == COM_PARCELA).count();
    }

    private void validarRegras(CalculoRequest request) {
        if (!request.getDataFinal().isAfter(request.getDataInicial())) {
            throw new IllegalArgumentException("A data final deve ser maior que a data inicial.");
        }
        if (!request.getPrimeiroPagamento().isAfter(request.getDataInicial())
                || !request.getPrimeiroPagamento().isBefore(request.getDataFinal())) {
            throw new IllegalArgumentException(
                    "A data de primeiro pagamento deve ser maior que a data inicial e menor que a data final.");
        }
    }

    private BigDecimal arredondar(BigDecimal valor) {
        return valor.setScale(ESCALA_SAIDA, RoundingMode.HALF_UP);
    }
}
