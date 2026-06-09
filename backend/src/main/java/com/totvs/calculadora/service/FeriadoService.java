package com.totvs.calculadora.service;

import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Calcula dias uteis considerando fins de semana e feriados nacionais brasileiros,
 * incluindo os feriados moveis derivados da Pascoa (Carnaval, Sexta-feira Santa e
 * Corpus Christi).
 *
 * Esta logica foi necessaria para reproduzir fielmente as datas de pagamento da
 * planilha Calculadora_Emprestimos.xlsx, na qual cada parcela e deslocada para o
 * proximo dia util quando o dia base cai em fim de semana ou feriado.
 */
@Component
public class FeriadoService {

    private final ConcurrentMap<Integer, Set<LocalDate>> cache = new ConcurrentHashMap<>();

    /**
     * Verifica se a data informada e um dia util (nao e fim de semana nem feriado).
     */
    public boolean isDiaUtil(LocalDate data) {
        DayOfWeek dia = data.getDayOfWeek();
        if (dia == DayOfWeek.SATURDAY || dia == DayOfWeek.SUNDAY) {
            return false;
        }
        return !feriadosDoAno(data.getYear()).contains(data);
    }

    /**
     * Retorna a propria data, se ja for util, ou o proximo dia util subsequente.
     */
    public LocalDate proximoDiaUtil(LocalDate data) {
        LocalDate atual = data;
        while (!isDiaUtil(atual)) {
            atual = atual.plusDays(1);
        }
        return atual;
    }

    private Set<LocalDate> feriadosDoAno(int ano) {
        return cache.computeIfAbsent(ano, this::calcularFeriados);
    }

    private Set<LocalDate> calcularFeriados(int ano) {
        Set<LocalDate> feriados = new HashSet<>();

        // Feriados nacionais fixos.
        feriados.add(LocalDate.of(ano, 1, 1));   // Confraternizacao Universal
        feriados.add(LocalDate.of(ano, 4, 21));  // Tiradentes
        feriados.add(LocalDate.of(ano, 5, 1));   // Dia do Trabalho
        feriados.add(LocalDate.of(ano, 9, 7));   // Independencia
        feriados.add(LocalDate.of(ano, 10, 12)); // Nossa Senhora Aparecida
        feriados.add(LocalDate.of(ano, 11, 2));  // Finados
        feriados.add(LocalDate.of(ano, 11, 15)); // Proclamacao da Republica
        feriados.add(LocalDate.of(ano, 11, 20)); // Consciencia Negra (nacional desde 2024)
        feriados.add(LocalDate.of(ano, 12, 25)); // Natal

        // Feriados moveis baseados na Pascoa.
        LocalDate pascoa = calcularPascoa(ano);
        feriados.add(pascoa.minusDays(48)); // Segunda de Carnaval
        feriados.add(pascoa.minusDays(47)); // Terca de Carnaval
        feriados.add(pascoa.minusDays(2));  // Sexta-feira Santa
        feriados.add(pascoa.plusDays(60));  // Corpus Christi

        return feriados;
    }

    /**
     * Calcula o domingo de Pascoa pelo algoritmo de Gauss/Meeus (calendario gregoriano).
     */
    private LocalDate calcularPascoa(int ano) {
        int a = ano % 19;
        int b = ano / 100;
        int c = ano % 100;
        int d = b / 4;
        int e = b % 4;
        int f = (b + 8) / 25;
        int g = (b - f + 1) / 3;
        int h = (19 * a + b - d - g + 15) % 30;
        int i = c / 4;
        int k = c % 4;
        int l = (32 + 2 * e + 2 * i - h - k) % 7;
        int m = (a + 11 * h + 22 * l) / 451;
        int mes = (h + l - 7 * m + 114) / 31;
        int dia = ((h + l - 7 * m + 114) % 31) + 1;
        return LocalDate.of(ano, mes, dia);
    }
}
