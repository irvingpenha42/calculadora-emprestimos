interface MensagemErroProps {
  mensagem: string | null;
}

/**
 * Exibe mensagens de erro de validacao ou de falha na requisicao.
 * Usa role="alert" para que leitores de tela anunciem o erro imediatamente.
 */
export function MensagemErro({ mensagem }: MensagemErroProps) {
  if (!mensagem) {
    return null;
  }

  return (
    <p className="mensagem-erro" role="alert">
      {mensagem}
    </p>
  );
}
