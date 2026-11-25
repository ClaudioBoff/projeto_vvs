package proj.vvs.repositorio;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;

import proj.vvs.dominio.StatusTarefa;
import proj.vvs.dominio.Tarefa;

@ApplicationScoped
public class TarefaRepositoryMemoria implements TarefaRepository {

    private final Map<UUID, Tarefa> tarefas = new LinkedHashMap<>();

    @Override
    public synchronized void salvar(Tarefa tarefa) {
        tarefas.put(tarefa.getId(), tarefa);
    }

    @Override
    public synchronized Optional<Tarefa> buscarPorId(UUID id) {
        return Optional.ofNullable(tarefas.get(id));
    }

    @Override
    public synchronized List<Tarefa> listar() {
        return List.copyOf(tarefas.values());
    }

    @Override
    public synchronized List<Tarefa> listarPorStatus(StatusTarefa status) {
        List<Tarefa> filtradas = new ArrayList<>();
        for (Tarefa tarefa : tarefas.values()) {
            if (tarefa.getStatus() == status) {
                filtradas.add(tarefa);
            }
        }
        return List.copyOf(filtradas);
    }

    @Override
    public synchronized void excluir(UUID id) {
        tarefas.remove(id);
    }

    public synchronized void limpar() {
        tarefas.clear();
    }
}
