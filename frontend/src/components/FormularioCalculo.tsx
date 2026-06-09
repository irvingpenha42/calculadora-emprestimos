import { CampoFormulario } from './CampoFormulario';
import type { FormularioState } from '../types/calculadora';
import { formularioCompleto } from '../utils/formatacao';

interface FormularioCalculoProps {
  estado: FormularioState;
  carregando: boolean;
  onChange: (campo: keyof FormularioState, valor: string) => void;
  onSubmit: () => void;
}

/**
 * Formulario com os cinco campos do desafio e o botao de calcular.
 * O botao so e habilitado quando todos os campos estao preenchidos.
 */
export function FormularioCalculo({ estado, carregando, onChange, onSubmit }: FormularioCalculoProps) {
  const habilitado = formularioCompleto(estado) && !carregando;

  const aoEnviar = (evento: React.FormEvent) => {
    evento.preventDefault();
    onSubmit();
  };

  return (
    <form className="formulario" onSubmit={aoEnviar} noValidate>
      <CampoFormulario
        id="dataInicial"
        label="Data inicial"
        tipo="date"
        valor={estado.dataInicial}
        onChange={(v) => onChange('dataInicial', v)}
      />
      <CampoFormulario
        id="dataFinal"
        label="Data final"
        tipo="date"
        valor={estado.dataFinal}
        onChange={(v) => onChange('dataFinal', v)}
      />
      <CampoFormulario
        id="primeiroPagamento"
        label="Primeiro pagamento"
        tipo="date"
        valor={estado.primeiroPagamento}
        onChange={(v) => onChange('primeiroPagamento', v)}
      />
      <CampoFormulario
        id="valorEmprestimo"
        label="Valor do empréstimo"
        tipo="text"
        valor={estado.valorEmprestimo}
        placeholder="140.000,00"
        onChange={(v) => onChange('valorEmprestimo', v)}
      />
      <CampoFormulario
        id="taxaJuros"
        label="Taxa de juros"
        tipo="text"
        valor={estado.taxaJuros}
        placeholder="7"
        sufixo="%"
        onChange={(v) => onChange('taxaJuros', v)}
      />

      <button type="submit" className="botao" disabled={!habilitado}>
        {carregando ? 'Calculando...' : 'Calcular'}
      </button>
    </form>
  );
}
