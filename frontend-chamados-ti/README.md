# Frontend — Central de Chamados TI

Interface em React + Vite para cadastrar, consultar, editar, encerrar e excluir chamados de suporte.

## Requisitos
- Node.js 20 ou superior
- API Spring Boot iniciada em `http://localhost:8080`

## Executar
```bash
npm install
npm run dev
```
Acesse `http://localhost:5173`.

## Endereço da API
Por padrão, a aplicação utiliza `http://localhost:8080/api/chamados`.
Para alterar, crie um arquivo `.env` com:
```env
VITE_API_URL=http://localhost:8080/api/chamados
```

## Campos
O ID é gerado automaticamente pela API. O formulário contém nome, setor, urgência, tipo de problema, data de envio, data de encerramento e descrição da resolução.
