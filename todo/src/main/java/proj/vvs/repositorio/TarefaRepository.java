package proj.vvs.repositorio;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import proj.vvs.dominio.StatusTarefa;
import proj.vvs.dominio.Tarefa;

public interface TarefaRepository {

    void salvar(Tarefa tarefa);

    Optional<Tarefa> buscarPorId(UUID id);

    List<Tarefa> listar();

    List<Tarefa> listarPorStatus(StatusTarefa status);

    void excluir(UUID id);
}
