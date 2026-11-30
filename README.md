# Baozi Store – API REST

API REST simples para a **Baozi Store**, uma pequena loja de pãozinho chinês, desenvolvida na disciplina
**Desenvolvimento Web Back-End** (Uninter).

**Aluno:** Gustavo dos Santos Mendes – RU 5321833

## Tecnologias

- Java 21+
- Spring Boot 4 (Spring Web MVC)
- Spring Data JPA (Hibernate)
- Banco relacional H2 (gravado em arquivo em `./data`)
- Bean Validation
- Postman (testes)

## Estrutura do projeto (MVC)

```
src/main/java/br/com/baozi
├── BaoziStoreApplication.java   # classe principal
├── model/                       # entidades JPA
│   ├── Cliente.java
│   ├── Produto.java
│   └── Pedido.java
├── repository/                  # acesso ao banco (Spring Data JPA)
│   ├── ClienteRepository.java
│   ├── ProdutoRepository.java
│   └── PedidoRepository.java
└── controller/                  # endpoints REST (JSON)
    ├── ClienteController.java
    ├── ProdutoController.java
    ├── PedidoController.java
    └── TratadorDeErros.java
```

## Entidades

| Entidade | Campos |
|---|---|
| **Cliente** | `id` (Long), `nome` (String), `clienteDesde` (LocalDate) |
| **Produto** | `id` (Long), `nome` (String), `preco` (BigDecimal), `estoque` (Boolean) |
| **Pedido** | `id` (Long), `cliente` (FK `cliente_id`), `produto` (FK `produto_id`), `quantidade` (Integer) |

Relacionamentos: um Cliente faz 0..N Pedidos; um Produto é vendido em 0..N Pedidos.

## Endpoints

| Método | Rota | Descrição |
|---|---|---|
| POST | `/clientes` | Cria um cliente |
| GET | `/clientes` | Lista todos os clientes |
| GET | `/clientes/{id}` | Consulta cliente por ID |
| PUT | `/clientes/{id}` | Atualiza cliente (opcional) |
| DELETE | `/clientes/{id}` | Apaga cliente |
| POST | `/produtos` | Cria um produto |
| GET | `/produtos` | Lista todos os produtos |
| GET | `/produtos/{id}` | Consulta produto por ID |
| PUT | `/produtos/{id}` | Atualiza produto (opcional) |
| DELETE | `/produtos/{id}` | Apaga produto |
| POST | `/pedidos` | Registra um pedido |
| GET | `/pedidos` | Lista todos os pedidos |
| GET | `/pedidos/{id}` | Consulta pedido por ID |
| PUT | `/pedidos/{id}` | Atualiza pedido (opcional) |
| DELETE | `/pedidos/{id}` | Apaga pedido |

### Exemplos de corpo (JSON)

```json
POST /clientes
{ "nome": "Gustavo5321833", "clienteDesde": "2026-11-30" }

POST /produtos
{ "nome": "Baozi de Porco Tradicional", "preco": 6.50, "estoque": true }

POST /pedidos
{ "cliente": { "id": 1 }, "produto": { "id": 1 }, "quantidade": 6 }
```

Códigos de resposta: `201` criado, `200` ok, `204` apagado, `404` não encontrado,
`400` dados inválidos, `409` registro vinculado a pedidos (não pode ser apagado).

## Como executar

Na pasta do projeto (não precisa instalar o Maven, o projeto usa o Maven Wrapper):

```powershell
.\mvnw.cmd spring-boot:run
```

A API sobe em `http://localhost:8080`.
Console do banco H2: `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:file:./data/baozidb`, usuário `sa`, sem senha).

## Testes com Postman

Importe o arquivo `postman/Baozi-Store.postman_collection.json` no Postman (File → Import).
Ordem sugerida: criar Cliente → Produto → Pedido, listar e consultar por ID e, por último, apagar
(primeiro o Pedido, depois o Cliente e o Produto).
