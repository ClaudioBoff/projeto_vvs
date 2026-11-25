package proj.vvs.dominio;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class TarefaTest {

    @Test
    void novaTarefaComecaPendente() {
        UUID id = UUID.randomUUID();
        Instant agora = Instant.parse("2026-11-24T15:00:00Z");
        Tarefa tarefa = Tarefa.nova(id, "Estudar", "VVS", agora);

        Assertions.assertEquals(id, tarefa.getId());
        Assertions.assertEquals("Estudar", tarefa.getTitulo());
        Assertions.assertEquals("VVS", tarefa.getDescricao());
        Assertions.assertEquals(StatusTarefa.PENDENTE, tarefa.getStatus());
        Assertions.assertEquals(agora, tarefa.getCriadaEm());
    }

    @Test
    void atualizarNaoMudaIdentidadeNemStatus() {
        Tarefa tarefa = Tarefa.nova(UUID.randomUUID(), "Antigo", null, Instant.parse("2026-11-24T15:00:00Z"));
        tarefa.concluir();
        UUID id = tarefa.getId();
        Instant criadaEm = tarefa.getCriadaEm();

        tarefa.atualizar("Novo", "Texto");

        Assertions.assertEquals(id, tarefa.getId());
        Assertions.assertEquals(criadaEm, tarefa.getCriadaEm());
        Assertions.assertEquals(StatusTarefa.CONCLUIDA, tarefa.getStatus());
        Assertions.assertEquals("Novo", tarefa.getTitulo());
        Assertions.assertEquals("Texto", tarefa.getDescricao());
    }

    @Test
    void concluirDuasVezesLancaExcecao() {
        UUID id = UUID.randomUUID();
        Tarefa tarefa = Tarefa.nova(id, "Estudar", null, Instant.parse("2026-11-24T15:00:00Z"));
        tarefa.concluir();
        Assertions.assertEquals(StatusTarefa.CONCLUIDA, tarefa.getStatus());

        TarefaJaConcluidaException erro = Assertions.assertThrows(
                TarefaJaConcluidaException.class, tarefa::concluir);
        Assertions.assertEquals(id, erro.getId());
    }
}
