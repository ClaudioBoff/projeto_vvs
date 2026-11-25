package proj.vvs.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import proj.vvs.dominio.TarefaTexto;
import proj.vvs.repositorio.TarefaRepositoryMemoria;

@QuarkusTest
class TarefaResourceTest {

    private static final String INEXISTENTE = "00000000-0000-0000-0000-000000000000";

    @Inject
    TarefaRepositoryMemoria repositorio;

    @BeforeEach
    void limpar() {
        repositorio.limpar();
    }

    @Test
    void listaVazia() {
        given()
                .when()
                .get("/tarefas")
                .then()
                .statusCode(200)
                .body("size()", is(0));
    }

    @Test
    void criaTarefaPendente() {
        given()
                .contentType(ContentType.JSON)
                .body(new TarefaRequest("  Estudar  ", "  VVS  "))
                .when()
                .post("/tarefas")
                .then()
                .statusCode(201)
                .body("titulo", is("Estudar"))
                .body("descricao", is("VVS"))
                .body("status", is("PENDENTE"))
                .body("id", notNullValue())
                .body("criadaEm", notNullValue())
                .header("Location", containsString("/tarefas/"));
    }

    @Test
    void rejeitaTituloEmBranco() {
        given()
                .contentType(ContentType.JSON)
                .body(new TarefaRequest("   ", "texto"))
                .when()
                .post("/tarefas")
                .then()
                .statusCode(400)
                .body("mensagem", is("Título é obrigatório."));
    }

    @Test
    void rejeitaTituloLongo() {
        given()
                .contentType(ContentType.JSON)
                .body(new TarefaRequest("a".repeat(TarefaTexto.TITULO_MAXIMO + 1), null))
                .when()
                .post("/tarefas")
                .then()
                .statusCode(400)
                .body("mensagem", containsString("120"));
    }

    @Test
    void rejeitaDescricaoLonga() {
        given()
                .contentType(ContentType.JSON)
                .body(new TarefaRequest("Ok", "b".repeat(TarefaTexto.DESCRICAO_MAXIMA + 1)))
                .when()
                .post("/tarefas")
                .then()
                .statusCode(400);
    }

    @Test
    void descricaoEmBrancoFicaNula() {
        given()
                .contentType(ContentType.JSON)
                .body(new TarefaRequest("Estudar", "   "))
                .when()
                .post("/tarefas")
                .then()
                .statusCode(201)
                .body("descricao", nullValue());
    }

    @Test
    void buscaPorIdEIdInexistente() {
        String id = criar("Estudar", "VVS");
        given()
                .when()
                .get("/tarefas/" + id)
                .then()
                .statusCode(200)
                .body("titulo", is("Estudar"));

        given()
                .when()
                .get("/tarefas/" + INEXISTENTE)
                .then()
                .statusCode(404)
                .body("mensagem", is("Tarefa não encontrada."))
                .body("id", is(INEXISTENTE));
    }

    @Test
    void corpoAusente() {
        given()
                .contentType(ContentType.JSON)
                .when()
                .post("/tarefas")
                .then()
                .statusCode(400)
                .body("mensagem", is("Título é obrigatório."))
                .body("id", nullValue());
    }

    @Test
    void uuidInvalido() {
        given()
                .when()
                .get("/tarefas/nao-e-uuid")
                .then()
                .statusCode(404);
    }

    @Test
    void atualizaSemMudarStatus() {
        String id = criar("Antigo", null);
        given()
                .contentType(ContentType.JSON)
                .body(new TarefaRequest("Novo", "Texto"))
                .when()
                .put("/tarefas/" + id)
                .then()
                .statusCode(200)
                .body("id", is(id))
                .body("titulo", is("Novo"))
                .body("descricao", is("Texto"))
                .body("status", is("PENDENTE"));
    }

    @Test
    void atualizacaoPreservaConclusao() {
        String id = criar("Antigo", null);
        given().when().post("/tarefas/" + id + "/concluir").then().statusCode(200);
        given()
                .contentType(ContentType.JSON)
                .body(new TarefaRequest("Depois", null))
                .when()
                .put("/tarefas/" + id)
                .then()
                .statusCode(200)
                .body("status", is("CONCLUIDA"))
                .body("titulo", is("Depois"));
    }

    @Test
    void concluirDuasVezesRetornaConflito() {
        String id = criar("Estudar", null);
        given()
                .when()
                .post("/tarefas/" + id + "/concluir")
                .then()
                .statusCode(200)
                .body("status", is("CONCLUIDA"));
        given()
                .when()
                .post("/tarefas/" + id + "/concluir")
                .then()
                .statusCode(409)
                .body("mensagem", is("Tarefa já está concluída."))
                .body("id", is(id));
    }

    @Test
    void filtraPorStatus() {
        String pendente = criar("Pendente", null);
        String concluida = criar("Concluida", null);
        given().when().post("/tarefas/" + concluida + "/concluir").then().statusCode(200);

        given()
                .when()
                .get("/tarefas?status=CONCLUIDA")
                .then()
                .statusCode(200)
                .body("id", hasItem(concluida))
                .body("id", not(hasItem(pendente)));

        given()
                .when()
                .get("/tarefas?status=PENDENTE")
                .then()
                .statusCode(200)
                .body("id", hasItem(pendente))
                .body("id", not(hasItem(concluida)));
    }

    @Test
    void statusEmBrancoListaTodas() {
        criar("Uma", null);
        given()
                .when()
                .get("/tarefas?status=")
                .then()
                .statusCode(200)
                .body("size()", is(1));
    }

    @Test
    void statusInvalido() {
        given()
                .when()
                .get("/tarefas?status=ABERTA")
                .then()
                .statusCode(400)
                .body("mensagem", is("Status inválido."));
        given()
                .when()
                .get("/tarefas?status=pendente")
                .then()
                .statusCode(400);
    }

    @Test
    void operacoesEmIdInexistente() {
        given()
                .contentType(ContentType.JSON)
                .body(new TarefaRequest("Nova", null))
                .when()
                .put("/tarefas/" + INEXISTENTE)
                .then()
                .statusCode(404);
        given().when().delete("/tarefas/" + INEXISTENTE).then().statusCode(404);
        given().when().post("/tarefas/" + INEXISTENTE + "/concluir").then().statusCode(404);
    }

    @Test
    void excluiTarefa() {
        String id = criar("Estudar", null);
        given().when().delete("/tarefas/" + id).then().statusCode(204);
        given().when().get("/tarefas/" + id).then().statusCode(404);
        given().when().get("/tarefas").then().body("size()", is(0));
    }

    @Test
    void jsonInvalido() {
        given()
                .contentType(ContentType.JSON)
                .body("{")
                .when()
                .post("/tarefas")
                .then()
                .statusCode(400);
    }

    private String criar(String titulo, String descricao) {
        return given()
                .contentType(ContentType.JSON)
                .body(new TarefaRequest(titulo, descricao))
                .when()
                .post("/tarefas")
                .then()
                .statusCode(201)
                .extract()
                .path("id");
    }
}
