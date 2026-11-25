package proj.vvs.dominio;

public final class TarefaTexto {

    public static final int TITULO_MAXIMO = 120;
    public static final int DESCRICAO_MAXIMA = 500;

    private TarefaTexto() {
        throw new UnsupportedOperationException();
    }

    public static String titulo(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new TarefaInvalidaException("Título é obrigatório.");
        }
        String texto = valor.trim();
        if (texto.length() > TITULO_MAXIMO) {
            throw new TarefaInvalidaException(
                    "Título deve ter no máximo " + TITULO_MAXIMO + " caracteres.");
        }
        return texto;
    }

    public static String descricao(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        String texto = valor.trim();
        if (texto.length() > DESCRICAO_MAXIMA) {
            throw new TarefaInvalidaException(
                    "Descrição deve ter no máximo " + DESCRICAO_MAXIMA + " caracteres.");
        }
        return texto;
    }
}
