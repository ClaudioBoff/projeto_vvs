package proj.vvs.servico;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import proj.vvs.dominio.StatusTarefa;
import proj.vvs.dominio.Tarefa;
import proj.vvs.dominio.TarefaInvalidaException;
import proj.vvs.dominio.TarefaNaoEncontradaException;
import proj.vvs.dominio.TarefaTexto;
import proj.vvs.repositorio.TarefaRepository;

@ApplicationScoped
public class TarefaService {

    private final TarefaRepository repositorio;
    private final Relogio relogio;

    @Inject
    public TarefaService(TarefaRepository repositorio, Relogio relogio) {
        this.repositorio = repositorio;
        this.relogio = relogio;
    }

    public Tarefa criar(String titulo, String descricao) {
        Tarefa tarefa = Tarefa.nova(
                UUID.randomUUID(),
                TarefaTexto.titulo(titulo),
                TarefaTexto.descricao(descricao),
                relogio.agora());
        repositorio.salvar(tarefa);
        return tarefa;
    }

    public List<Tarefa> listar() {
        return repositorio.listar();
    }

    public List<Tarefa> listarPorStatus(StatusTarefa status) {
        if (status == null) {
            throw new TarefaInvalidaException("Status inválido.");
        }
        return repositorio.listarPorStatus(status);
    }

    public Tarefa buscar(UUID id) {
        return repositorio.buscarPorId(id)
                .orElseThrow(() -> new TarefaNaoEncontradaException(id));
    }

    public Tarefa atualizar(UUID id, String titulo, String descricao) {
        Tarefa tarefa = buscar(id);
        tarefa.atualizar(TarefaTexto.titulo(titulo), TarefaTexto.descricao(descricao));
        repositorio.salvar(tarefa);
        return tarefa;
    }

    public Tarefa concluir(UUID id) {
        Tarefa tarefa = buscar(id);
        tarefa.concluir();
        repositorio.salvar(tarefa);
        return tarefa;
    }

    public void excluir(UUID id) {
        buscar(id);
        repositorio.excluir(id);
    }
}
