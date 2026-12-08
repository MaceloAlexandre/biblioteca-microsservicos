# Biblioteca do Bosque — Microsserviços (AV3)

Sistema de biblioteca feito com **3 microsserviços Spring Boot**, seguindo o mesmo estilo dos exemplos de aula (`ms-produto`, `ms-pedido`, `ms-gateway`):

| Serviço         | Porta | O que faz                                                            |
|-----------------|-------|----------------------------------------------------------------------|
| `ms-gateway`    | 8080  | Porta de entrada única: redireciona as requisições e serve o front-end |
| `ms-livro`      | 8081  | CRUD de livros (banco Postgres próprio, porta 5442)                  |
| `ms-emprestimo` | 8082  | CRUD de empréstimos, consulta o `ms-livro` via **OpenFeign** (banco na porta 5443) |

```
 Navegador / Postman
        │
        ▼
 ┌─────────────┐  /api/livros/**       ┌────────────┐
 │ ms-gateway  │──────────────────────▶│  ms-livro  │──▶ Postgres (ms_livro, porta 5442)
 │   :8080     │                       │   :8081    │
 │ (+ front)   │  /api/emprestimos/**  └────────────┘
 └─────────────┘──────────┐                  ▲
        ▲                 ▼                  │ OpenFeign
        │          ┌───────────────┐         │ (passando pelo gateway)
        └──────────│ ms-emprestimo │─────────┘
                   │    :8082      │──▶ Postgres (ms_emprestimo, porta 5443)
                   └───────────────┘
```

Cada microsserviço é um projeto Gradle independente (tem seu próprio `build.gradle`, `gradlew` e banco).
Eles só se conhecem por HTTP.

---

## 1. O que você precisa instalar

| Ferramenta | Versão | Como conferir no terminal |
|------------|--------|---------------------------|
| **Java (JDK)** | 21 | `java -version` → deve mostrar `21` |
| **Docker** (Docker Desktop no Windows/Mac) | qualquer recente | `docker --version` e `docker compose version` |
| **Git** | qualquer | `git --version` |
| IntelliJ IDEA (opcional) | Community serve | — |

- Java 21: baixe o **Temurin 21** em https://adoptium.net (marque a opção de configurar o `JAVA_HOME` no instalador do Windows).
- Docker: https://www.docker.com/products/docker-desktop — depois de instalar, **abra o Docker Desktop** e espere ele ficar "running".
- **Não precisa instalar Gradle.** Cada projeto tem o `gradlew` (Gradle Wrapper), que baixa tudo sozinho na primeira execução (precisa de internet e pode demorar alguns minutos na primeira vez).

---

## 2. Rodando o projeto (passo a passo)

### 2.1 Baixar o código

```bash
git clone https://github.com/MaceloAlexandre/biblioteca-microsservicos.git
cd biblioteca-microsservicos
```

### 2.2 Subir os bancos de dados (Docker)

Cada microsserviço tem o seu banco. Na pasta raiz do projeto:

```bash
cd ms-livro
docker compose up -d
cd ../ms-emprestimo
docker compose up -d
cd ..
```

Confira se os dois containers estão rodando:

```bash
docker ps
```

Devem aparecer `ms_livro_db` (porta 5442) e `ms_emprestimo_db` (porta 5443).

### 2.3 Subir os 3 microsserviços

Abra **3 terminais**, um para cada serviço, todos a partir da pasta raiz do projeto.

**Linux / Mac:**

```bash
# Terminal 1
cd ms-livro && ./gradlew bootRun

# Terminal 2
cd ms-emprestimo && ./gradlew bootRun

# Terminal 3
cd ms-gateway && ./gradlew bootRun
```

**Windows (PowerShell ou CMD):**

```bat
:: Terminal 1
cd ms-livro
gradlew.bat bootRun

:: Terminal 2
cd ms-emprestimo
gradlew.bat bootRun

:: Terminal 3
cd ms-gateway
gradlew.bat bootRun
```

Cada serviço está pronto quando aparece no terminal uma linha parecida com:

```
Started MsLivroApplication in 4.9 seconds
```

> O terminal fica "parado" em `EXECUTING` (ex.: `80% EXECUTING`). **Isso é normal**: o serviço está rodando. Não feche o terminal.

### 2.4 Abrir o sistema

Acesse **http://localhost:8080** no navegador.

Na primeira execução, o `ms-livro` já cadastra **35 livros** automaticamente (classe `CargaInicial`), então a estante já aparece cheia.

### 2.5 Testar a API sem o front

O arquivo [`requisicoes.http`](requisicoes.http) tem todas as requisições prontas.
Abra no IntelliJ (já vem com suporte) ou no VS Code com a extensão **REST Client** e clique em *Send Request*.
Também dá para usar Postman/Insomnia com as mesmas URLs.

Exemplo rápido pelo terminal:

```bash
curl http://localhost:8080/api/livros
```

---

## 3. Rodando pelo IntelliJ (alternativa aos terminais)

1. `File > Open` e escolha a pasta **`ms-livro`** (abra cada serviço como um projeto separado, em janelas diferentes).
2. Espere o IntelliJ importar o Gradle (barra de progresso no canto inferior).
3. Confira o JDK: `File > Project Structure > SDK` = **21**.
4. Abra a classe `MsLivroApplication` e clique no ▶ verde ao lado do `main`.
5. Repita para `ms-emprestimo` (`MsEmprestimoApplication`) e `ms-gateway` (`MsGatewayApplication`).

Os bancos continuam precisando do passo **2.2** (Docker).

---

## 4. Parar e reiniciar

- Parar um serviço: `Ctrl + C` no terminal dele (ou ⏹ no IntelliJ).
- Parar os bancos (os dados continuam salvos):
  ```bash
  cd ms-livro && docker compose down
  cd ../ms-emprestimo && docker compose down
  ```
- **Zerar tudo** (apaga os dados; na próxima execução os 35 livros são cadastrados de novo):
  ```bash
  cd ms-livro && docker compose down -v
  cd ../ms-emprestimo && docker compose down -v
  ```

---

## 5. Problemas comuns

| Sintoma | Causa provável | Solução |
|---------|----------------|---------|
| `permission denied: ./gradlew` | Arquivo sem permissão de execução (Linux/Mac) | `chmod +x gradlew` dentro da pasta do serviço |
| `Cannot find a Java installation ... languageVersion=21` | Java errado ou `JAVA_HOME` apontando para outra versão | Instale o JDK 21 e confira com `java -version` |
| `Connection to localhost:5442 refused` | Banco não está rodando | Abra o Docker Desktop e rode o passo 2.2 |
| `Port 8080 was already in use` | Outro programa usando a porta | Feche o outro programa (ou o serviço que ficou aberto em outro terminal) |
| `port is already allocated` no `docker compose up` | Já existe algo nas portas 5442/5443 | Pare o container antigo com `docker ps` + `docker stop <id>` |
| Estante diz "o ms-livro está ligado?" | `ms-livro` ou `ms-gateway` desligado | Suba os dois |
| Erro **503** ao emprestar | `ms-livro` desligado (o Feign não conseguiu falar com ele) | Suba o `ms-livro` |
| Página não abre em `localhost:8080` | `ms-gateway` desligado | Suba o `ms-gateway` |
| Primeira execução muito lenta | Gradle baixando dependências | Normal, só na primeira vez |

---

## 6. Endpoints (sempre pelo gateway, porta 8080)

**Livros** — `/api/livros` → redirecionado para o `ms-livro`

| Método | Rota | Corpo | Descrição |
|--------|------|-------|-----------|
| GET    | `/api/livros` | — | Lista todos |
| GET    | `/api/livros/{id}` | — | Busca por id |
| POST   | `/api/livros` | `{ "titulo", "autor", "anoPublicacao" }` | Cadastra (201) |
| PUT    | `/api/livros/{id}` | `{ "titulo", "autor", "anoPublicacao" }` | Edita |
| DELETE | `/api/livros/{id}` | — | Exclui (204). Bloqueado (409) se o livro estiver emprestado |
| PUT    | `/api/livros/{id}/disponibilidade?disponivel=false` | — | Usado pelo `ms-emprestimo` para marcar emprestado/devolvido |

**Empréstimos** — `/api/emprestimos` → redirecionado para o `ms-emprestimo`

| Método | Rota | Corpo | Descrição |
|--------|------|-------|-----------|
| GET    | `/api/emprestimos` | — | Lista todos |
| GET    | `/api/emprestimos/{id}` | — | Busca por id |
| POST   | `/api/emprestimos` | `{ "livroId", "nomeLeitor", "dataDevolucao" }` | Empresta (201) |
| PUT    | `/api/emprestimos/{id}` | `{ "livroId", "nomeLeitor", "dataDevolucao" }` | Edita |
| DELETE | `/api/emprestimos/{id}` | — | Devolve o livro (exclui o empréstimo) |

Respostas de erro sempre no formato `{ "mensagem": "..." }`:

| Código | Quando |
|--------|--------|
| 400 | Dados inválidos (ex.: título vazio, data de devolução no passado) |
| 404 | Livro ou empréstimo não encontrado |
| 409 | Livro já emprestado / tentar excluir livro emprestado |
| 503 | `ms-emprestimo` não conseguiu falar com o `ms-livro` |

---

## 7. Como funciona (para estudar)

### 7.1 O Gateway

Arquivo: `ms-gateway/src/main/resources/application.properties`

O gateway não tem nenhuma regra em Java, só a classe `main`. Toda a configuração está nas rotas:

- requisição que começa com `/api/livros` → vai para `http://localhost:8081`
- requisição que começa com `/api/emprestimos` → vai para `http://localhost:8082`

Ele também serve o front-end (pasta `ms-gateway/src/main/resources/static`). Como front e API estão na mesma origem (`localhost:8080`), não precisamos configurar CORS.

### 7.2 O OpenFeign (o ponto principal do trabalho)

O `ms-emprestimo` precisa saber se um livro está disponível antes de emprestar. Para isso ele usa a interface `LivroClient`:

```java
@FeignClient(name = "ms-livro", url = "${ms-livro.url}", path = "/api/livros")
public interface LivroClient {
    @GetMapping("/{id}")
    LivroDTO buscarPorId(@PathVariable UUID id);

    @PutMapping("/{id}/disponibilidade")
    LivroDTO alterarDisponibilidade(@PathVariable UUID id, @RequestParam boolean disponivel);
}
```

É só uma interface: o Spring cria a implementação que faz a chamada HTTP. A URL (`ms-livro.url`) aponta para o **gateway**, igual ao exemplo de aula, então o próprio microsserviço também passa pela porta única. O `@EnableFeignClients` na classe `MsEmprestimoApplication` liga o recurso.

Fluxo no `EmprestimoService`:

**Cadastrar empréstimo**
1. `livroClient.buscarPorId(livroId)`: pergunta ao `ms-livro` se o livro existe.
   - não existe → **404** "Livro não encontrado."
   - `disponivel == false` → **409** "O livro X já está emprestado."
2. Salva o empréstimo com a data de hoje.
3. `livroClient.alterarDisponibilidade(livroId, false)`: marca o livro como emprestado.

**Editar empréstimo**
- Trocou de livro: verifica se o novo está disponível, libera o antigo e ocupa o novo.
- Mesmo livro: só confirma via Feign que ele ainda existe.

**Excluir empréstimo (devolução)**: apaga o empréstimo e marca o livro como disponível de novo.

Se o `ms-livro` estiver fora do ar, o Feign lança `FeignException`, que o `GlobalExceptionHandler` transforma em **503** com uma mensagem amigável.

O método é `@Transactional`: se a chamada ao `ms-livro` falhar depois de salvar, o empréstimo salvo é desfeito (rollback).

### 7.3 Organização de cada serviço

```
controller/   recebe a requisição HTTP e devolve a resposta
service/      regras de negócio
repository/   acesso ao banco (Spring Data JPA, sem SQL escrito à mão)
domain/       entidade JPA (vira tabela no banco)
dto/          records de entrada e saída, com validação (@NotBlank, @NotNull...)
mapper/       MapStruct: converte entidade <-> DTO
exceptions/   exceções + GlobalExceptionHandler (respostas {"mensagem": "..."})
client/       (só no ms-emprestimo) interface OpenFeign do ms-livro
config/       (só no ms-livro) CargaInicial: cadastra os livros iniciais
```

### 7.4 Ordem sugerida para ler o código

1. `ms-gateway/src/main/resources/application.properties` (rotas)
2. `ms-livro`: `domain/Livro` → `dto/` → `controller/LivroController` → `service/LivroService`
3. `ms-emprestimo`: `client/LivroClient` → `service/EmprestimoService` → `exceptions/GlobalExceptionHandler`
4. `ms-gateway/src/main/resources/static/app.js` (front: vê como ele chama `/api/livros` e `/api/emprestimos`)

### 7.5 Perguntas que podem cair na apresentação

- **Por que cada serviço tem seu próprio banco?** Para serem independentes: um serviço não acessa a tabela do outro, só conversa por HTTP.
- **Por que o gateway?** Para o cliente conhecer uma única URL (8080). Se um serviço mudar de porta, só o gateway muda.
- **O que o OpenFeign faz?** Transforma uma interface Java em um cliente HTTP, sem precisar escrever `RestTemplate`/`WebClient` à mão.
- **Como o ms-emprestimo sabe se o livro está disponível?** Consulta `GET /api/livros/{id}` via Feign e olha o campo `disponivel`.
- **E se o ms-livro cair?** O empréstimo não é feito e a API responde 503.
- **Por que DTO e não a entidade direto?** Para controlar o que entra e sai da API e validar a entrada.

---

## 8. Roteiro para a apresentação

1. **Arquitetura** (diagrama do topo): um banco por serviço e o gateway como porta única.
2. **ms-gateway**: mostrar o `application.properties`, só rotas.
3. **ms-livro**: controller → service → repository. Mostrar o campo `disponivel`.
4. **ms-emprestimo**: `LivroClient` (a interface Feign) e o `EmprestimoService`.
5. **Demo no front** (http://localhost:8080):
   - emprestar um livro → ele ganha a fita vermelha e inclina na estante;
   - tentar emprestar o mesmo livro pelo `requisicoes.http` → 409;
   - tentar excluir um livro emprestado → 409;
   - devolver → o livro volta ao normal;
   - (extra) derrubar o `ms-livro` (`Ctrl + C`) e tentar emprestar → 503.

---

## Tecnologias

Java 21 · Spring Boot 4 · Spring Data JPA · Bean Validation · Spring Cloud OpenFeign · Spring Cloud Gateway · PostgreSQL 18 (Docker) · Lombok · MapStruct · HTML/CSS/JavaScript puro no front-end
