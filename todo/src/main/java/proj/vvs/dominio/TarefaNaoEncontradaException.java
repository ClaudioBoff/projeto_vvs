package proj.vvs.dominio;

import java.util.UUID;

public class TarefaNaoEncontradaException extends TarefaException {

    private final UUID id;

    public TarefaNaoEncontradaException(UUID id) {
        super("Tarefa não encontrada.");
        this.id = id;
    }

    public UUID getId() {
        return id;
    }
}
