package proj.vvs.servico;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import proj.vvs.dominio.StatusTarefa;
import proj.vvs.dominio.Tarefa;
import proj.vvs.dominio.TarefaInvalidaException;
import proj.vvs.dominio.TarefaJaConcluidaException;
import proj.vvs.dominio.TarefaNaoEncontradaException;
import proj.vvs.dominio.TarefaTexto;
import proj.vvs.repositorio.TarefaRepository;

@ExtendWith(MockitoExtension.class)
class TarefaServiceTest {

    private static final Instant AGORA = Instant.parse("2026-11-24T15:00:00Z");

    @Mock
    private TarefaRepository repositorio;

    private TarefaService service;

    @BeforeEach
    void preparar() {
        Relogio relogio = () -> AGORA;
        service = new TarefaService(repositorio, relogio);
    }

    @Test
    void criarPersisteTarefaPendenteComDataDoRelogio() {
        Tarefa criada = service.criar("  Estudar  ", "  VVS  ");

        ArgumentCaptor<Tarefa> captor = ArgumentCaptor.forClass(Tarefa.class);
        verify(repositorio).salvar(captor.capture());
        Tarefa salva = captor.getValue();
        Assertions.assertSame(criada, salva);
        Assertions.assertEquals("Estudar", salva.getTitulo());
        Assertions.assertEquals("VVS", salva.getDescricao());
        Assertions.assertEquals(StatusTarefa.PENDENTE, salva.getStatus());
        Assertions.assertEquals(AGORA, salva.getCriadaEm());
        Assertions.assertNotNull(salva.getId());
    }

    @Test
    void criarComTituloInvalidoNaoSalva() {
        Assertions.assertThrows(TarefaInvalidaException.class, () -> service.criar("  ", "x"));
        String longo = "a".repeat(TarefaTexto.TITULO_MAXIMO + 1);
        Assertions.assertThrows(TarefaInvalidaException.class, () -> service.criar(longo, null));
        verify(repositorio, never()).salvar(any());
    }

    @Test
    void criarComDescricaoLongaNaoSalva() {
        String longa = "b".repeat(TarefaTexto.DESCRICAO_MAXIMA + 1);
        Assertions.assertThrows(TarefaInvalidaException.class, () -> service.criar("Ok", longa));
        verify(repositorio, never()).salvar(any());
    }

    @Test
    void descricaoEmBrancoFicaNula() {
        service.criar("Estudar", "   ");
        ArgumentCaptor<Tarefa> captor = ArgumentCaptor.forClass(Tarefa.class);
        verify(repositorio).salvar(captor.capture());
        Assertions.assertNull(captor.getValue().getDescricao());
    }

    @Test
    void buscarInexistente() {
        UUID id = UUID.randomUUID();
        when(repositorio.buscarPorId(id)).thenReturn(Optional.empty());
        TarefaNaoEncontradaException erro = Assertions.assertThrows(
                TarefaNaoEncontradaException.class, () -> service.buscar(id));
        Assertions.assertEquals(id, erro.getId());
    }

    @Test
    void atualizarInexistenteNaoSalva() {
        UUID id = UUID.randomUUID();
        when(repositorio.buscarPorId(id)).thenReturn(Optional.empty());
        Assertions.assertThrows(TarefaNaoEncontradaException.class, () -> service.atualizar(id, "Nova", null));
        verify(repositorio, never()).salvar(any());
    }

    @Test
    void atualizarPreservaStatusEIdentidade() {
        UUID id = UUID.randomUUID();
        Tarefa tarefa = Tarefa.nova(id, "Antigo", "Desc", AGORA);
        tarefa.concluir();
        when(repositorio.buscarPorId(id)).thenReturn(Optional.of(tarefa));

        Tarefa atualizada = service.atualizar(id, " Novo ", " Outra ");

        Assertions.assertEquals(id, atualizada.getId());
        Assertions.assertEquals(AGORA, atualizada.getCriadaEm());
        Assertions.assertEquals(StatusTarefa.CONCLUIDA, atualizada.getStatus());
        Assertions.assertEquals("Novo", atualizada.getTitulo());
        Assertions.assertEquals("Outra", atualizada.getDescricao());
        verify(repositorio).salvar(tarefa);
    }

    @Test
    void atualizarComTituloInvalidoMantemDados() {
        UUID id = UUID.randomUUID();
        Tarefa tarefa = Tarefa.nova(id, "Antigo", null, AGORA);
        when(repositorio.buscarPorId(id)).thenReturn(Optional.of(tarefa));

        Assertions.assertThrows(TarefaInvalidaException.class, () -> service.atualizar(id, " ", null));
        Assertions.assertEquals("Antigo", tarefa.getTitulo());
        verify(repositorio, never()).salvar(any());
    }

    @Test
    void concluirInexistente() {
        UUID id = UUID.randomUUID();
        when(repositorio.buscarPorId(id)).thenReturn(Optional.empty());
        Assertions.assertThrows(TarefaNaoEncontradaException.class, () -> service.concluir(id));
        verify(repositorio, never()).salvar(any());
    }

    @Test
    void concluirDuasVezes() {
        UUID id = UUID.randomUUID();
        Tarefa tarefa = Tarefa.nova(id, "Estudar", null, AGORA);
        when(repositorio.buscarPorId(id)).thenReturn(Optional.of(tarefa));

        Assertions.assertEquals(StatusTarefa.CONCLUIDA, service.concluir(id).getStatus());
        TarefaJaConcluidaException erro = Assertions.assertThrows(
                TarefaJaConcluidaException.class, () -> service.concluir(id));
        Assertions.assertEquals(id, erro.getId());
    }

    @Test
    void excluirInexistenteNaoRemove() {
        UUID id = UUID.randomUUID();
        when(repositorio.buscarPorId(id)).thenReturn(Optional.empty());
        Assertions.assertThrows(TarefaNaoEncontradaException.class, () -> service.excluir(id));
        verify(repositorio, never()).excluir(any());
    }

    @Test
    void excluirExistente() {
        UUID id = UUID.randomUUID();
        Tarefa tarefa = Tarefa.nova(id, "Estudar", null, AGORA);
        when(repositorio.buscarPorId(id)).thenReturn(Optional.of(tarefa));
        service.excluir(id);
        verify(repositorio).excluir(id);
    }

    @Test
    void listarDelegaAoRepositorio() {
        when(repositorio.listar()).thenReturn(List.of());
        Assertions.assertTrue(service.listar().isEmpty());
    }

    @Test
    void listarPorStatusNulo() {
        Assertions.assertThrows(TarefaInvalidaException.class, () -> service.listarPorStatus(null));
        verify(repositorio, never()).listarPorStatus(any());
    }

    @Test
    void listarPorStatusDelega() {
        when(repositorio.listarPorStatus(StatusTarefa.PENDENTE)).thenReturn(List.of());
        Assertions.assertTrue(service.listarPorStatus(StatusTarefa.PENDENTE).isEmpty());
    }
}
