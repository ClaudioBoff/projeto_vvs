package proj.vvs.servico;

import java.time.Instant;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class RelogioSistema implements Relogio {

    @Override
    public Instant agora() {
        return Instant.now();
    }
}
