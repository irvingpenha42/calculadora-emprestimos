# Desafio Técnico - Calculadora de Empréstimos

Calculadora de empréstimos que reproduz fielmente as fórmulas da planilha
`Calculadora_Emprestimos.xlsx`, gerando a tabela de amortização (saldo devedor,
amortização, provisão de juros, juros pago etc.) a partir das datas e valores do contrato.

A aplicação é dividida em dois projetos independentes:

- **`backend/`** — API REST em Java 11 + Spring Boot, responsável por toda a lógica de cálculo.
- **`frontend/`** — SPA em React + TypeScript + Sass (Vite), responsável pela tela e pela exibição da grid.

## Tecnologias

| Camada | Stack |
|--------|-------|
| Back-end | Java 11, Spring Boot 2.7 (Spring Web + Bean Validation) |
| Front-end | React 18, TypeScript, Sass, Vite |
| Testes | JUnit 5 + AssertJ |

## Como executar

### Back-end

Pré-requisitos: JDK 11+ e Maven 3.6+.

```bash
cd backend
mvn spring-boot:run
```

A API sobe em `http://localhost:8080`.

### Front-end

Pré-requisitos: Node.js 18+.

```bash
cd frontend
npm install
npm run dev
```

A tela sobe em `http://localhost:5173`. O Vite encaminha as chamadas `/api` para o
back-end via proxy (configurado em `vite.config.ts`), então basta ter os dois rodando.

A tela já vem pré-preenchida com o exemplo do desafio (140.000, 7%, 01/01/2024 a
01/01/2034, primeiro pagamento em 15/02/2024).

Para gerar o build de produção do front-end:

```bash
cd frontend
npm run build
```

### Testes do back-end

```bash
cd backend
mvn test
```

## API

`POST /api/calculadora/calcular`

```json
{
  "dataInicial": "2024-01-01",
  "dataFinal": "2034-01-01",
  "primeiroPagamento": "2024-02-15",
  "valorEmprestimo": 140000,
  "taxaJuros": 0.07
}
```

A resposta é a lista de linhas da grid, cada uma equivalente a uma linha da planilha.

## Validações

- A data final deve ser maior que a data inicial.
- A data de primeiro pagamento deve ser maior que a data inicial e menor que a data final.

As validações são aplicadas no front-end (para resposta imediata) e também no back-end
(fonte da verdade), que retorna mensagens claras em caso de erro.

## Regras de cálculo implementadas

A montagem da grid e as fórmulas seguem exatamente a planilha enviada:

- **Base de dias:** fixa em **360** (célula F2).
- **Quantidade de parcelas:** derivada do número de meses entre o primeiro pagamento e
  a data final (célula G2; 120 no exemplo).
- **Linhas exibidas:** data inicial, data final e todos os fins de mês entre elas.
- **Parcelas:** todos os meses entre o primeiro pagamento e a data final recebem uma
  parcela no dia do primeiro pagamento. Quando o dia não existe no mês (ex.: 31 em
  fevereiro), usa-se o último dia do mês; quando a data cai em fim de semana ou feriado
  nacional, ela é deslocada para o próximo dia útil.
- **Data final:** é sempre uma parcela.

Fórmulas por coluna (equivalentes às colunas A–J da planilha):

| Coluna | Fórmula |
|--------|---------|
| Amortização (F) | `valorEmprestimo / qtdParcelas` (apenas em linhas com parcela) |
| Provisão (H) | `((1 + taxa)^(dias/360) - 1) * (saldoAnterior + acumuladoAnterior)` |
| Pago (J) | `acumuladoAnterior + provisão` (apenas em linhas com parcela) |
| Acumulado (I) | `acumuladoAnterior + provisão - pago` |
| Saldo (G) | `saldoAnterior - amortização` |
| Saldo Devedor (C) | `saldo + acumulado` |
| Total (E) | `amortização + pago` |

### Feriados

O cálculo das datas de pagamento considera os feriados nacionais brasileiros, incluindo os
feriados móveis derivados da Páscoa (Carnaval, Sexta-feira Santa e Corpus Christi). Isso é
necessário para reproduzir exatamente as datas da planilha — por exemplo, parcelas que caem
em 15/11 (Proclamação da República) são deslocadas para o próximo dia útil.

## Estrutura

```
backend/
  src/main/java/com/totvs/calculadora/
    controller/   -> endpoint REST
    dto/          -> objetos de entrada e saída
    service/      -> lógica de cálculo e cálculo de dias úteis/feriados
    config/       -> tratamento de erros
  src/test/java/...  -> testes do serviço de cálculo

frontend/
  src/
    components/   -> CampoFormulario, FormularioCalculo, GridResultado, MensagemErro
    services/     -> chamada à API
    types/        -> tipos TypeScript compartilhados
    utils/        -> formatação e validação
    styles/       -> Sass (variáveis e estilos globais)
    App.tsx       -> orquestração de estado
```

## Acessibilidade

- Todos os campos têm `label` associada via `htmlFor`/`id`.
- O estado de erro é refletido em `aria-invalid` e anunciado por `role="alert"`.
- A tabela usa `caption`, `scope="col"`/`scope="colgroup"`/`scope="row"` para leitura correta por leitores de tela.
- Foco de teclado visível e `prefers-reduced-motion` respeitado.
