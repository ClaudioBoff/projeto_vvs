package proj.vvs.dominio;

import java.time.Instant;
import java.util.UUID;

public class Tarefa {

    private final UUID id;
    private String titulo;
    private String descricao;
    private StatusTarefa status;
    private final Instant criadaEm;

    private Tarefa(UUID id, String titulo, String descricao, StatusTarefa status, Instant criadaEm) {
        this.id = id;
        this.titulo = titulo;
        this.descricao = descricao;
        this.status = status;
        this.criadaEm = criadaEm;
    }

    public static Tarefa nova(UUID id, String titulo, String descricao, Instant criadaEm) {
        return new Tarefa(id, titulo, descricao, StatusTarefa.PENDENTE, criadaEm);
    }

    public void atualizar(String titulo, String descricao) {
        this.titulo = titulo;
        this.descricao = descricao;
    }

    public void concluir() {
        if (status == StatusTarefa.CONCLUIDA) {
            throw new TarefaJaConcluidaException(id);
        }
        status = StatusTarefa.CONCLUIDA;
    }

    public UUID getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public StatusTarefa getStatus() {
        return status;
    }

    public Instant getCriadaEm() {
        return criadaEm;
    }
}
