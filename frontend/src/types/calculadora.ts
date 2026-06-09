/** Dados de entrada enviados ao back-end. */
export interface CalculoRequest {
  dataInicial: string;
  dataFinal: string;
  primeiroPagamento: string;
  valorEmprestimo: number;
  taxaJuros: number;
}

/** Linha da grid retornada pelo back-end (equivalente a uma linha da planilha). */
export interface LinhaResultado {
  dataCompetencia: string;
  valorEmprestimo: number;
  saldoDevedor: number;
  consolidada: string;
  total: number;
  amortizacao: number;
  saldo: number;
  provisao: number;
  acumulado: number;
  pago: number;
}

/** Estado dos campos do formulario (todos como texto, como digitados pelo usuario). */
export interface FormularioState {
  dataInicial: string;
  dataFinal: string;
  primeiroPagamento: string;
  valorEmprestimo: string;
  taxaJuros: string;
}
