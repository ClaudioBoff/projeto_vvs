package proj.vvs.api;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import proj.vvs.dominio.StatusTarefa;
import proj.vvs.dominio.Tarefa;
import proj.vvs.servico.TarefaService;

@Path("/tarefas")
@Produces(MediaType.APPLICATION_JSON)
public class TarefaResource {

    private final TarefaService service;

    @Inject
    public TarefaResource(TarefaService service) {
        this.service = service;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response criar(TarefaRequest pedido) {
        TarefaRequest dados = normalizar(pedido);
        Tarefa criada = service.criar(dados.titulo(), dados.descricao());
        URI local = URI.create("/tarefas/" + criada.getId());
        return Response.created(local).entity(TarefaResponse.de(criada)).build();
    }

    @GET
    public List<TarefaResponse> listar(@QueryParam("status") String status) {
        List<Tarefa> tarefas = selecionar(status);
        return tarefas.stream().map(TarefaResponse::de).toList();
    }

    @GET
    @Path("/{id}")
    public TarefaResponse buscar(@PathParam("id") UUID id) {
        return TarefaResponse.de(service.buscar(id));
    }

    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    public TarefaResponse atualizar(@PathParam("id") UUID id, TarefaRequest pedido) {
        TarefaRequest dados = normalizar(pedido);
        Tarefa atualizada = service.atualizar(id, dados.titulo(), dados.descricao());
        return TarefaResponse.de(atualizada);
    }

    @POST
    @Path("/{id}/concluir")
    public TarefaResponse concluir(@PathParam("id") UUID id) {
        return TarefaResponse.de(service.concluir(id));
    }

    @DELETE
    @Path("/{id}")
    public Response excluir(@PathParam("id") UUID id) {
        service.excluir(id);
        return Response.noContent().build();
    }

    private List<Tarefa> selecionar(String status) {
        if (status == null || status.isBlank()) {
            return service.listar();
        }
        return service.listarPorStatus(StatusTarefa.analisar(status));
    }

    private TarefaRequest normalizar(TarefaRequest pedido) {
        if (pedido == null) {
            return new TarefaRequest(null, null);
        }
        return pedido;
    }
}
