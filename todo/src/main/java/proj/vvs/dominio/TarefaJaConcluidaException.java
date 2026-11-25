package proj.vvs.dominio;

import java.util.UUID;

public class TarefaJaConcluidaException extends TarefaException {

    private final UUID id;

    public TarefaJaConcluidaException(UUID id) {
        super("Tarefa já está concluída.");
        this.id = id;
    }

    public UUID getId() {
        return id;
    }
}
