# Backend — API de Chamados TI

API REST desenvolvida com Java 21, Spring Boot, Maven, Spring Data JPA e banco H2.

## Requisitos
- JDK 21
- Maven 3.9+ (ou Maven Wrapper, se adicionado pela IDE)

## Executar
Na pasta do backend:
```bash
mvn spring-boot:run
```
A API ficará disponível em `http://localhost:8080`.

## Banco de dados
O projeto usa H2 em modo arquivo (`./data/chamadosdb`), para manter os dados entre reinicializações.
Console H2: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:file:./data/chamadosdb`
- User: `sa`
- Password: em branco

## Endpoints

| Método | Rota | Descrição |
|---|---|---|
| GET | `/api/chamados` | Lista todos os chamados |
| GET | `/api/chamados/{id}` | Busca um chamado |
| POST | `/api/chamados` | Cadastra um chamado |
| PUT | `/api/chamados/{id}` | Atualiza um chamado |
| PATCH | `/api/chamados/{id}/encerrar` | Encerra um chamado |
| DELETE | `/api/chamados/{id}` | Exclui um chamado |

## Exemplo de cadastro (POST)
```json
{
  "nomePessoa": "Ana Souza",
  "setorPessoa": "Financeiro",
  "nivelUrgencia": "ALTA",
  "tipoProblema": "Computador não liga",
  "dataEnvio": "2026-12-15T10:30:00",
  "dataEncerramento": null,
  "descricaoResolucao": ""
}
```

O `id` é gerado automaticamente pelo banco. Os valores permitidos para `nivelUrgencia` são `BAIXA`, `MEDIA`, `ALTA` e `CRITICA`. Datas usam ISO-8601 (`yyyy-MM-dd'T'HH:mm:ss`).

## Organização
- `controller`: endpoints HTTP
- `service`: regras de negócio
- `repository`: acesso ao banco via Spring Data JPA
- `model`: entidade e enum
- `dto`: dados específicos de requisições
- `exception`: tratamento de erros
