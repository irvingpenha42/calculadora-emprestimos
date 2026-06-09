import { useState } from 'react';
import { FormularioCalculo } from './components/FormularioCalculo';
import { GridResultado } from './components/GridResultado';
import { MensagemErro } from './components/MensagemErro';
import { calcularEmprestimo } from './services/calculadoraApi';
import { paraRequest, validar } from './utils/formatacao';
import type { FormularioState, LinhaResultado } from './types/calculadora';

// Valores iniciais correspondentes ao exemplo do desafio, para facilitar a avaliacao.
const ESTADO_INICIAL: FormularioState = {
  dataInicial: '2024-01-01',
  dataFinal: '2034-01-01',
  primeiroPagamento: '2024-02-15',
  valorEmprestimo: '140.000,00',
  taxaJuros: '7',
};

/**
 * Tela principal: orquestra o estado do formulario, a chamada a API e a exibicao do resultado.
 */
export function App() {
  const [estado, setEstado] = useState<FormularioState>(ESTADO_INICIAL);
  const [linhas, setLinhas] = useState<LinhaResultado[]>([]);
  const [erro, setErro] = useState<string | null>(null);
  const [carregando, setCarregando] = useState(false);

  const aoAlterarCampo = (campo: keyof FormularioState, valor: string) => {
    setEstado((anterior) => ({ ...anterior, [campo]: valor }));
    setErro(null);
  };

  const aoCalcular = async () => {
    const request = paraRequest(estado);

    const erroValidacao = validar(request);
    if (erroValidacao) {
      setErro(erroValidacao);
      setLinhas([]);
      return;
    }

    setCarregando(true);
    setErro(null);
    try {
      const resultado = await calcularEmprestimo(request);
      setLinhas(resultado);
    } catch (e) {
      setErro(e instanceof Error ? e.message : 'Erro inesperado.');
      setLinhas([]);
    } finally {
      setCarregando(false);
    }
  };

  return (
    <main className="container">
      <header className="cabecalho">
        <h1>Calculadora de Empréstimos</h1>
        <p className="subtitulo">Informe os dados do contrato para gerar a tabela de amortização.</p>
      </header>

      <FormularioCalculo
        estado={estado}
        carregando={carregando}
        onChange={aoAlterarCampo}
        onSubmit={aoCalcular}
      />

      <MensagemErro mensagem={erro} />

      <GridResultado linhas={linhas} />
    </main>
  );
}
