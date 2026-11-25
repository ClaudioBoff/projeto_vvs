package proj.vvs.dominio;

public enum StatusTarefa {
    PENDENTE,
    CONCLUIDA;

    public static StatusTarefa analisar(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new TarefaInvalidaException("Status inválido.");
        }
        try {
            return StatusTarefa.valueOf(valor);
        } catch (IllegalArgumentException excecao) {
            throw new TarefaInvalidaException("Status inválido.");
        }
    }
}
