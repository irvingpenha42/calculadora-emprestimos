import type { LinhaResultado } from '../types/calculadora';
import { formatarData, formatarMoeda } from '../utils/formatacao';

interface GridResultadoProps {
  linhas: LinhaResultado[];
}

/** Celula numerica; aplica estilo neutro quando o valor e zero. */
function CelulaMoeda({ valor }: { valor: number }) {
  return <td className={valor === 0 ? 'zero' : undefined}>{formatarMoeda(valor)}</td>;
}

/**
 * Tabela de amortizacao com cabecalho em dois niveis (grupos e colunas),
 * espelhando a estrutura da planilha: Emprestimo, Parcela, Principal e Juros.
 */
export function GridResultado({ linhas }: GridResultadoProps) {
  if (linhas.length === 0) {
    return null;
  }

  return (
    <section className="resultado" aria-label="Tabela de amortização">
      <div className="tabela-wrapper">
        <table className="tabela">
          <caption className="sr-only">
            Tabela de amortização do empréstimo, com saldo devedor, parcelas, principal e juros por data.
          </caption>
          <thead>
            <tr className="grupos">
              <th scope="col" aria-hidden="true"></th>
              <th scope="colgroup" colSpan={2} className="grupo-emprestimo">Empréstimo</th>
              <th scope="colgroup" colSpan={2} className="grupo-parcela">Parcela</th>
              <th scope="colgroup" colSpan={2} className="grupo-principal">Principal</th>
              <th scope="colgroup" colSpan={3} className="grupo-juros">Juros</th>
            </tr>
            <tr className="colunas">
              <th scope="col">Data Competência</th>
              <th scope="col">Valor de Empréstimo</th>
              <th scope="col">Saldo Devedor</th>
              <th scope="col">Consolidada</th>
              <th scope="col">Total</th>
              <th scope="col">Amortização</th>
              <th scope="col">Saldo</th>
              <th scope="col">Provisão</th>
              <th scope="col">Acumulado</th>
              <th scope="col">Pago</th>
            </tr>
          </thead>
          <tbody>
            {linhas.map((linha, indice) => (
              <tr key={`${linha.dataCompetencia}-${indice}`}>
                <th scope="row" className="celula-data">{formatarData(linha.dataCompetencia)}</th>
                <CelulaMoeda valor={linha.valorEmprestimo} />
                <CelulaMoeda valor={linha.saldoDevedor} />
                {linha.consolidada ? (
                  <td className="com-parcela">{linha.consolidada}</td>
                ) : (
                  <td className="zero" aria-label="sem parcela">—</td>
                )}
                <CelulaMoeda valor={linha.total} />
                <CelulaMoeda valor={linha.amortizacao} />
                <CelulaMoeda valor={linha.saldo} />
                <CelulaMoeda valor={linha.provisao} />
                <CelulaMoeda valor={linha.acumulado} />
                <CelulaMoeda valor={linha.pago} />
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  );
}
