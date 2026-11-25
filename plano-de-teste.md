# Plano de teste — Gerenciador de Tarefas (To-Do API)

## 1. Objetivo

Verificar e validar a API REST de tarefas em `todo/`: cadastro, listagem, busca por id, alteração, conclusão, exclusão e filtro por status. O comportamento esperado é o de um gerenciador em memória, sem interface gráfica e sem banco de dados.

## 2. Escopo

### O que será testado

- Regras de domínio: título obrigatório (máximo de 120 caracteres), descrição opcional (máximo de 500), status inicial `PENDENTE` e conclusão única.
- Serviço de tarefas, com o repositório isolado por mock.
- Repositório em memória: inclusão, busca, ordem de listagem, filtro, exclusão e limpeza.
- API REST `/tarefas`, com serviço e repositório reais, nos cenários de sucesso, erro e borda.
- Fluxos completos da aplicação empacotada, do ponto de vista de quem consome a API.

### O que não será testado

- Interface gráfica. O sistema aprovado é uma API.
- Persistência em banco. O armazenamento é um mapa em memória e os dados somem quando o processo encerra.
- Autenticação, autorização e cadastro de usuários. A API não tem esses recursos.
- Build nativo (GraalVM) e imagens Docker geradas pelo modelo inicial do Quarkus.
- Testes de carga e de segurança. Ficam fora desta entrega.

## 3. Estratégia

| Nível | O que exercita | Ferramenta | Onde está |
| --- | --- | --- | --- |
| Estático | Estilo e complexidade do código Java de produção e de teste | Checkstyle 10.21.4, na fase `validate` do Maven | `todo/config/checkstyle/checkstyle.xml` |
| Unitário | Uma classe por vez. O serviço recebe um repositório falso; domínio e repositório em memória não usam mock | JUnit 5 e Mockito 5.24.0, sem subir o Quarkus | `todo/src/test/java/proj/vvs/dominio`, `repositorio`, `servico` |
| Componente | A API REST com serviço, repositório em memória e serialização JSON | `@QuarkusTest` e REST Assured | `todo/src/test/java/proj/vvs/api/TarefaResourceTest.java` |
| Sistema | A aplicação empacotada, em caixa-preta, pela rede | Playwright 1.65.1, só a API, sem navegador | `sistema/tests/tarefas.spec.ts` |
| Cobertura | Linhas e ramos executados | Extensão `quarkus-jacoco` (JaCoCo 0.8.15) | `docs/relatorios/jacoco/index.html` |

O mock fica restrito ao `TarefaRepository` nos testes de `TarefaService`. Relógio, validação de texto e a entidade `Tarefa` são objetos reais. Cada teste de componente limpa o repositório antes de rodar, para um caso não contaminar o outro.

### Contrato exercitado

| Operação | Pedido | Resposta |
| --- | --- | --- |
| Criar | `POST /tarefas` | 201, status `PENDENTE`, cabeçalho `Location` |
| Listar | `GET /tarefas` | 200 e a lista, vazia quando não há tarefas |
| Filtrar | `GET /tarefas?status=PENDENTE` ou `CONCLUIDA` | 200 só com aquele status |
| Buscar | `GET /tarefas/{id}` | 200 ou 404 |
| Alterar | `PUT /tarefas/{id}` | 200; muda título e descrição; preserva id, data e status |
| Concluir | `POST /tarefas/{id}/concluir` | 200 na primeira vez; 409 se já estiver concluída |
| Excluir | `DELETE /tarefas/{id}` | 204 ou 404 |

Título em branco e texto acima do limite respondem 400. Status diferente de `PENDENTE` e `CONCLUIDA` responde 400. Id inexistente responde 404, com a mensagem e o id no corpo. UUID malformado também responde 404, tratado pelo runtime JAX-RS. Status ausente ou em branco na query lista todas as tarefas. Corpo JSON ausente na criação responde 400.

## 4. Critérios de entrada

Os testes começam quando:

- o código em `todo/` compila com `maven.compiler.release` 25;
- o JDK usado pelo Maven é o 25;
- `mvnw.cmd verify` consegue baixar as dependências;
- para o teste de sistema, o jar `todo/target/quarkus-app/quarkus-run.jar` está no ar em `http://127.0.0.1:8080` e a pasta `sistema/` tem as dependências instaladas (`npm install`).

## 5. Critérios de saída

A verificação desta entrega está concluída quando:

- `mvnw.cmd verify`, executado em `todo/`, termina com sucesso;
- o Checkstyle não registra violação em `docs/relatorios/checkstyle-result.xml`;
- os 30 testes unitários e os 18 testes de componente passam;
- o relatório JaCoCo é gerado em `docs/relatorios/jacoco/`;
- os 2 testes de sistema do Playwright passam e o relatório HTML fica em `docs/relatorios/playwright/`.

## 6. Riscos e mitigação

| Risco | Efeito | Mitigação |
| --- | --- | --- |
| Estado em memória compartilhado entre testes | Um teste vê tarefa criada por outro | `@BeforeEach` limpa o repositório. A suíte de sistema roda em série, com um worker, e apaga as tarefas que cria. A aplicação de sistema deve subir vazia. |
| Porta 8080 ocupada | O teste de sistema não alcança a API | Encerrar o processo que usa a porta, ou subir o jar com outra porta e exportar `BASE_URL`. |
| Teste de sistema fora do `mvn verify` | Quem só roda o Maven não executa o Playwright | O comando está neste plano e a evidência fica versionada em `docs/relatorios/playwright/`. |
| Aviso do Mockito ao anexar o agent | O log do Surefire mostra um warning do JDK | Os testes terminam com sucesso. Declarar o jar do Mockito como `-javaagent` no Surefire quebra a JVM, porque esse jar não é um agent. O aviso não é falha de teste. |
| Regra nova do Checkstyle | O `verify` falha por estilo | O conjunto em `todo/config/checkstyle/checkstyle.xml` é pequeno (imports, chaves, tamanho, complexidade e nomes). Violação se corrige no código. O relatório atual não tem violações. |
| Construtor privado de `TarefaTexto` sem cobertura | O JaCoCo não marca duas linhas | A classe só oferece métodos estáticos. O construtor lança `UnsupportedOperationException` para impedir instância e não faz parte do comportamento da API. |

O relatório JaCoCo marca 141 de 145 linhas (97%). As quatro linhas sem marca são o construtor privado de `TarefaTexto` e dois ramos defensivos (`StatusTarefa.analisar` com valor nulo ou em branco, e `TarefaService.listarPorStatus` com status nulo). Esses ramos são assertados nos testes unitários `StatusTarefaTest` e `TarefaServiceTest`. A extensão de cobertura do Quarkus contabiliza as classes carregadas com a aplicação no ar; o filtro HTTP em branco é resolvido no resource, antes de chamar `analisar`, então esses ramos não passam pelo class loader medido no HTML. A evidência deles é a suíte unitária, que faz parte do `mvn verify`.

## 7. Cronograma

Atividades desta entrega, na ordem em que são repetidas a cada mudança. Execução em 24/11/2026.

| Ordem | Atividade | Conclusão |
| --- | --- | --- |
| 1 | Implementar domínio, serviço, repositório em memória e resource REST | API substitui o `GET /hello` do modelo Quarkus |
| 2 | Escrever este plano com escopo, estratégia, critérios, riscos e ambiente | `plano-de-teste.md` na raiz do repositório |
| 3 | Integrar o Checkstyle ao `mvn verify` e corrigir o que ele apontar | Relatório sem violações |
| 4 | Implementar testes unitários e publicar o JaCoCo | 30 testes e relatório HTML |
| 5 | Implementar testes de componente com REST Assured | 18 testes no mesmo `mvn verify` |
| 6 | Implementar testes de sistema com Playwright e guardar o relatório | 2 testes e HTML em `docs/relatorios/playwright/` |

## 8. Ambiente e ferramentas

| Item | Versão ou caminho |
| --- | --- |
| Repositório | raiz `projeto_vvs`; aplicação em `todo/`; testes de sistema em `sistema/` |
| Linguagem | Java, bytecode 25 (`maven.compiler.release`) |
| JDK do build | 25.0.3, em `C:\Program Files\Java\jdk-25.0.3` |
| Framework | Quarkus 3.40.1.2 |
| API | REST / JAX-RS (`quarkus-rest` e `quarkus-rest-jackson`) |
| Build | Maven, via `todo/mvnw.cmd` |
| Teste unitário | JUnit 5 (`quarkus-junit`) e Mockito 5.24.0 |
| Teste de componente | REST Assured, gerenciado pelo BOM do Quarkus |
| Cobertura | `quarkus-jacoco`, JaCoCo 0.8.15 |
| Análise estática | maven-checkstyle-plugin 3.6.0 e Checkstyle 10.21.4 |
| Teste de sistema | Playwright 1.65.1 e Node.js 20.20.2 |
| Sistema operacional da execução | Windows |

### Como reproduzir

Na pasta `todo/`:

```text
mvnw.cmd verify
```

Esse comando roda o Checkstyle, os testes unitários, os testes de componente e grava:

- `docs/relatorios/checkstyle-result.xml`
- `docs/relatorios/jacoco/index.html`

Para o teste de sistema, com a porta 8080 livre, em um terminal:

```text
cd todo
mvnw.cmd package -DskipTests
java -jar target/quarkus-app/quarkus-run.jar
```

Em outro terminal:

```text
cd sistema
npm install
npm test
```

O relatório fica em `docs/relatorios/playwright/index.html`. A suíte usa `BASE_URL` quando a API não está em `http://127.0.0.1:8080`.

## 9. Evidências desta execução

- `mvn verify`: sucesso, 48 testes (30 unitários e 18 de componente), 0 falhas.
- Checkstyle: `docs/relatorios/checkstyle-result.xml` sem violações.
- JaCoCo: 141 de 145 linhas cobertas. Relatório em `docs/relatorios/jacoco/index.html`.
- Playwright: 2 testes aprovados (fluxo principal e fluxos alternativos). Relatório em `docs/relatorios/playwright/index.html`.
