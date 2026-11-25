package proj.vvs.dominio;

public abstract class TarefaException extends RuntimeException {

    protected TarefaException(String mensagem) {
        super(mensagem);
    }
}
