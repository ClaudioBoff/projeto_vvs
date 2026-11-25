package proj.vvs.api;

import java.util.UUID;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import proj.vvs.dominio.TarefaException;
import proj.vvs.dominio.TarefaJaConcluidaException;
import proj.vvs.dominio.TarefaNaoEncontradaException;

@Provider
public class TarefaExceptionMapper implements ExceptionMapper<TarefaException> {

    @Override
    public Response toResponse(TarefaException exception) {
        int status = Response.Status.BAD_REQUEST.getStatusCode();
        UUID id = null;
        if (exception instanceof TarefaNaoEncontradaException naoEncontrada) {
            status = Response.Status.NOT_FOUND.getStatusCode();
            id = naoEncontrada.getId();
        } else if (exception instanceof TarefaJaConcluidaException jaConcluida) {
            status = Response.Status.CONFLICT.getStatusCode();
            id = jaConcluida.getId();
        }
        ErroResponse erro = new ErroResponse(exception.getMessage(), id);
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(erro)
                .build();
    }
}
