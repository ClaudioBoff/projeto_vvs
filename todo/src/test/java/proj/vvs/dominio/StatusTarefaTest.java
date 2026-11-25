package proj.vvs.dominio;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class StatusTarefaTest {

    @Test
    void analisaValoresAceitos() {
        Assertions.assertEquals(StatusTarefa.PENDENTE, StatusTarefa.analisar("PENDENTE"));
        Assertions.assertEquals(StatusTarefa.CONCLUIDA, StatusTarefa.analisar("CONCLUIDA"));
    }

    @Test
    void rejeitaValorInvalido() {
        Assertions.assertThrows(TarefaInvalidaException.class, () -> StatusTarefa.analisar(null));
        Assertions.assertThrows(TarefaInvalidaException.class, () -> StatusTarefa.analisar("  "));
        Assertions.assertThrows(TarefaInvalidaException.class, () -> StatusTarefa.analisar("pendente"));
        Assertions.assertThrows(TarefaInvalidaException.class, () -> StatusTarefa.analisar("ABERTA"));
    }
}
