package proj.vvs.dominio;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class TarefaTextoTest {

    @Test
    void tituloObrigatorio() {
        Assertions.assertThrows(TarefaInvalidaException.class, () -> TarefaTexto.titulo(null));
        Assertions.assertThrows(TarefaInvalidaException.class, () -> TarefaTexto.titulo("   "));
    }

    @Test
    void tituloRemoveEspacosERespeitaLimite() {
        Assertions.assertEquals("Estudar", TarefaTexto.titulo("  Estudar  "));
        String noLimite = "a".repeat(TarefaTexto.TITULO_MAXIMO);
        Assertions.assertEquals(noLimite, TarefaTexto.titulo(noLimite));
    }

    @Test
    void tituloAcimaDoLimite() {
        String longo = "a".repeat(TarefaTexto.TITULO_MAXIMO + 1);
        TarefaInvalidaException erro = Assertions.assertThrows(
                TarefaInvalidaException.class, () -> TarefaTexto.titulo(longo));
        Assertions.assertEquals(
                "Título deve ter no máximo " + TarefaTexto.TITULO_MAXIMO + " caracteres.",
                erro.getMessage());
    }

    @Test
    void descricaoVaziaViraNula() {
        Assertions.assertNull(TarefaTexto.descricao(null));
        Assertions.assertNull(TarefaTexto.descricao("   "));
    }

    @Test
    void descricaoRemoveEspacosERespeitaLimite() {
        Assertions.assertEquals("VVS", TarefaTexto.descricao("  VVS  "));
        String noLimite = "b".repeat(TarefaTexto.DESCRICAO_MAXIMA);
        Assertions.assertEquals(noLimite, TarefaTexto.descricao(noLimite));
    }

    @Test
    void descricaoAcimaDoLimite() {
        String longa = "b".repeat(TarefaTexto.DESCRICAO_MAXIMA + 1);
        Assertions.assertThrows(TarefaInvalidaException.class, () -> TarefaTexto.descricao(longa));
    }
}
