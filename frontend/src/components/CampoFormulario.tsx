interface CampoFormularioProps {
  id: string;
  label: string;
  tipo: 'date' | 'text';
  valor: string;
  onChange: (valor: string) => void;
  placeholder?: string;
  /** Sufixo opcional exibido a direita do campo, ex.: "%". */
  sufixo?: string;
  invalido?: boolean;
}

/**
 * Campo de formulario rotulado e acessivel.
 * A label e associada ao input via htmlFor/id e o estado de erro e refletido em aria-invalid.
 */
export function CampoFormulario({
  id,
  label,
  tipo,
  valor,
  onChange,
  placeholder,
  sufixo,
  invalido = false,
}: CampoFormularioProps) {
  return (
    <div className="campo">
      <label htmlFor={id}>{label}</label>
      <div className={sufixo ? 'campo__entrada campo__entrada--sufixo' : 'campo__entrada'}>
        <input
          id={id}
          name={id}
          type={tipo}
          value={valor}
          placeholder={placeholder}
          inputMode={tipo === 'text' ? 'decimal' : undefined}
          aria-invalid={invalido}
          className={invalido ? 'invalido' : undefined}
          onChange={(evento) => onChange(evento.target.value)}
        />
        {sufixo && <span className="sufixo" aria-hidden="true">{sufixo}</span>}
      </div>
    </div>
  );
}
