import type { FormularioState, CalculoRequest } from '../types/calculadora';

const formatadorMoeda = new Intl.NumberFormat('pt-BR', {
  minimumFractionDigits: 2,
  maximumFractionDigits: 2,
});

const formatadorData = new Intl.DateTimeFormat('pt-BR');

/** Formata um numero como moeda no padrao brasileiro (sem simbolo). */
export function formatarMoeda(valor: number): string {
  return formatadorMoeda.format(valor);
}

/**
 * Formata uma data ISO (yyyy-MM-dd) no padrao brasileiro.
 * Monta como data local para evitar deslocamento de dia por fuso horario.
 */
export function formatarData(iso: string): string {
  const [ano, mes, dia] = iso.split('-').map(Number);
  return formatadorData.format(new Date(ano, mes - 1, dia));
}

/** Converte texto digitado ("140.000,00" ou "140000.00") em numero. */
export function paraNumero(texto: string): number {
  const limpo = texto.trim().replace(/\./g, '').replace(',', '.');
  return Number(limpo);
}

/** Indica se todos os campos do formulario estao preenchidos. */
export function formularioCompleto(estado: FormularioState): boolean {
  return Object.values(estado).every((valor) => valor.trim() !== '');
}

/**
 * Valida as regras de negocio no cliente.
 * Retorna a mensagem de erro ou null quando os dados sao validos.
 * O back-end tambem valida; esta checagem apenas melhora a experiencia.
 */
export function validar(request: CalculoRequest): string | null {
  const inicial = new Date(request.dataInicial);
  const fim = new Date(request.dataFinal);
  const pagamento = new Date(request.primeiroPagamento);

  if (fim <= inicial) {
    return 'A data final deve ser maior que a data inicial.';
  }
  if (pagamento <= inicial || pagamento >= fim) {
    return 'A data de primeiro pagamento deve ser maior que a data inicial e menor que a data final.';
  }
  if (!(request.valorEmprestimo > 0)) {
    return 'O valor do empréstimo deve ser positivo.';
  }
  if (!(request.taxaJuros > 0)) {
    return 'A taxa de juros deve ser positiva.';
  }
  return null;
}

/** Converte o estado do formulario (texto) no payload da API (numeros e ISO). */
export function paraRequest(estado: FormularioState): CalculoRequest {
  return {
    dataInicial: estado.dataInicial,
    dataFinal: estado.dataFinal,
    primeiroPagamento: estado.primeiroPagamento,
    valorEmprestimo: paraNumero(estado.valorEmprestimo),
    taxaJuros: paraNumero(estado.taxaJuros) / 100,
  };
}
