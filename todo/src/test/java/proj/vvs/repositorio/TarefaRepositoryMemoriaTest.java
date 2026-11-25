package proj.vvs.repositorio;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import proj.vvs.dominio.StatusTarefa;
import proj.vvs.dominio.Tarefa;

class TarefaRepositoryMemoriaTest {

    private TarefaRepositoryMemoria repositorio;

    @BeforeEach
    void preparar() {
        repositorio = new TarefaRepositoryMemoria();
    }

    @Test
    void salvaEBuscaPorId() {
        Tarefa tarefa = pendente("Estudar");
        repositorio.salvar(tarefa);
        Assertions.assertTrue(repositorio.buscarPorId(tarefa.getId()).isPresent());
        Assertions.assertTrue(repositorio.buscarPorId(UUID.randomUUID()).isEmpty());
    }

    @Test
    void listaNaOrdemDeInclusao() {
        Tarefa primeira = pendente("Primeira");
        Tarefa segunda = pendente("Segunda");
        repositorio.salvar(primeira);
        repositorio.salvar(segunda);

        Assertions.assertEquals(2, repositorio.listar().size());
        Assertions.assertSame(primeira, repositorio.listar().get(0));
        Assertions.assertSame(segunda, repositorio.listar().get(1));
    }

    @Test
    void filtraPorStatus() {
        Tarefa aberta = pendente("Aberta");
        Tarefa feita = pendente("Feita");
        feita.concluir();
        repositorio.salvar(aberta);
        repositorio.salvar(feita);

        Assertions.assertEquals(1, repositorio.listarPorStatus(StatusTarefa.PENDENTE).size());
        Assertions.assertSame(aberta, repositorio.listarPorStatus(StatusTarefa.PENDENTE).get(0));
        Assertions.assertSame(feita, repositorio.listarPorStatus(StatusTarefa.CONCLUIDA).get(0));
    }

    @Test
    void excluiELimpa() {
        Tarefa tarefa = pendente("Estudar");
        repositorio.salvar(tarefa);
        repositorio.excluir(tarefa.getId());
        repositorio.excluir(UUID.randomUUID());
        Assertions.assertTrue(repositorio.listar().isEmpty());

        repositorio.salvar(pendente("Outra"));
        repositorio.limpar();
        Assertions.assertTrue(repositorio.listar().isEmpty());
    }

    private Tarefa pendente(String titulo) {
        return Tarefa.nova(UUID.randomUUID(), titulo, null, Instant.parse("2026-11-24T15:00:00Z"));
    }
}
