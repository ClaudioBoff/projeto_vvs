package proj.vvs.api;

import java.time.Instant;
import java.util.UUID;

import proj.vvs.dominio.StatusTarefa;
import proj.vvs.dominio.Tarefa;

public record TarefaResponse(
        UUID id,
        String titulo,
        String descricao,
        StatusTarefa status,
        Instant criadaEm) {

    public static TarefaResponse de(Tarefa tarefa) {
        return new TarefaResponse(
                tarefa.getId(),
                tarefa.getTitulo(),
                tarefa.getDescricao(),
                tarefa.getStatus(),
                tarefa.getCriadaEm());
    }
}
