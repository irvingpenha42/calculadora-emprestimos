import type { CalculoRequest, LinhaResultado } from '../types/calculadora';

/** Erro de regra de negocio retornado pelo back-end. */
interface RespostaErro {
  status: number;
  erros: string[];
}

/**
 * Chama o endpoint de calculo do back-end.
 * Lanca Error com mensagem amigavel quando a requisicao falha.
 */
export async function calcularEmprestimo(request: CalculoRequest): Promise<LinhaResultado[]> {
  const resposta = await fetch('/api/calculadora/calcular', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(request),
  });

  if (!resposta.ok) {
    const corpo: RespostaErro | null = await resposta.json().catch(() => null);
    const mensagem =
      corpo?.erros?.length
        ? corpo.erros.join('\n')
        : 'Não foi possível concluir o cálculo. Tente novamente.';
    throw new Error(mensagem);
  }

  return resposta.json();
}
