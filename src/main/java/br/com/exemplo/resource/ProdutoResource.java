package br.com.exemplo.resource;

import br.com.exemplo.dto.Link;
import br.com.exemplo.dto.PageInfo;
import br.com.exemplo.dto.PagedResponse;
import br.com.exemplo.dto.Resource;
import br.com.exemplo.model.Produto;
import br.com.exemplo.service.ProdutoService;
import io.quarkus.panache.common.Page;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.List;
import java.util.Optional;

@Path("/api/produtos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProdutoResource {

    @Inject
    ProdutoService produtoService;

    @Context
    UriInfo uriInfo;

    // GET - Listar todos os produtos (com paginação)
    @GET
    public Response listarTodos(
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("10") int size) {
        
        Page panachePage = Page.of(page, size);
        List<Produto> produtos = produtoService.listarTodos(panachePage);
        long total = produtoService.countTodos();
        
        PageInfo pageInfo = new PageInfo(page, size, total);
        PagedResponse<Produto> pagedResponse = new PagedResponse<>(produtos, pageInfo);
        
        // Adicionar links HATEOAS
        String baseUri = uriInfo.getBaseUri().toString() + "api/produtos";
        String currentPageUri = baseUri + "?page=" + page + "&size=" + size;
        
        // Link da página atual (rel: self)
        pagedResponse.addLink(currentPageUri, "self", "GET");
        
        // Link da primeira página (rel: first)
        pagedResponse.addLink(baseUri + "?page=0&size=" + size, "first", "GET");
        
        // Link da próxima página (rel: next) - apenas se houver próxima
        if (pageInfo.isHasNext()) {
            pagedResponse.addLink(baseUri + "?page=" + (page + 1) + "&size=" + size, "next", "GET");
        }
        
        // Link da página anterior (rel: prev) - apenas se houver anterior
        if (pageInfo.isHasPrevious()) {
            pagedResponse.addLink(baseUri + "?page=" + (page - 1) + "&size=" + size, "prev", "GET");
        }
        
        // Link da última página (rel: last) - apenas se houver páginas
        if (pageInfo.getTotalPages() > 0) {
            pagedResponse.addLink(baseUri + "?page=" + (pageInfo.getTotalPages() - 1) + "&size=" + size, "last", "GET");
        }
        
        // Link para criar novo produto (POST com tipo)
        pagedResponse.addLink(baseUri, "create", "POST", MediaType.APPLICATION_JSON);
        
        return Response.ok(pagedResponse).build();
    }

    // GET - Buscar produto por ID
    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        Optional<Produto> produto = produtoService.buscarPorId(id);
        if (produto.isPresent()) {
            Resource<Produto> resource = new Resource<>(produto.get());
            
            // Adicionar links HATEOAS
            String baseUri = uriInfo.getBaseUri().toString() + "api/produtos";
            String produtoUri = baseUri + "/" + id;
            
            // Link do recurso atual (rel: self)
            resource.addLink(produtoUri, "self", "GET");
            
            // Link da lista de produtos (rel: collection)
            resource.addLink(baseUri, "collection", "GET");
            
            // Link de atualização (rel: update) para indicar envio de JSON
            resource.addLink(produtoUri, "update", "PUT", MediaType.APPLICATION_JSON);
            
            // Link de exclusão (rel: delete), sem body
            resource.addLink(produtoUri, "delete", "DELETE");
            
            return Response.ok(resource).build();
        }
        
        Resource<String> errorResource = new Resource<>("Produto não encontrado");
        errorResource.addLink(uriInfo.getBaseUri().toString() + "api/produtos", "collection", "GET");
        return Response.status(Response.Status.NOT_FOUND)
                .entity(errorResource)
                .build();
    }

    // GET - Buscar produtos por categoria (com paginação)
    @GET
    @Path("/categoria/{categoria}")
    public Response buscarPorCategoria(
            @PathParam("categoria") String categoria,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("10") int size) {
        
        Page panachePage = Page.of(page, size);
        List<Produto> produtos = produtoService.buscarPorCategoria(categoria, panachePage);
        long total = produtoService.countPorCategoria(categoria);
        
        PageInfo pageInfo = new PageInfo(page, size, total);
        PagedResponse<Produto> pagedResponse = new PagedResponse<>(produtos, pageInfo);
        
        // Adicionar links HATEOAS
        String baseUri = uriInfo.getBaseUri().toString() + "api/produtos/categoria/" + categoria;
        String currentPageUri = baseUri + "?page=" + page + "&size=" + size;
        
        // Link da página atual (rel: self)
        pagedResponse.addLink(currentPageUri, "self", "GET");
        
        // Link da primeira página (rel: first)
        pagedResponse.addLink(baseUri + "?page=0&size=" + size, "first", "GET");
        
        // Link da próxima página (rel: next)
        if (pageInfo.isHasNext()) {
            pagedResponse.addLink(baseUri + "?page=" + (page + 1) + "&size=" + size, "next", "GET");
        }
        
        // Link da página anterior (rel: prev)
        if (pageInfo.isHasPrevious()) {
            pagedResponse.addLink(baseUri + "?page=" + (page - 1) + "&size=" + size, "prev", "GET");
        }
        
        // Link da última página (rel: last)
        if (pageInfo.getTotalPages() > 0) {
            pagedResponse.addLink(baseUri + "?page=" + (pageInfo.getTotalPages() - 1) + "&size=" + size, "last", "GET");
        }
        
        // Link para a coleção principal (rel: collection)
        pagedResponse.addLink(uriInfo.getBaseUri().toString() + "api/produtos", "collection", "GET");
        
        return Response.ok(pagedResponse).build();
    }

    // GET - Buscar produtos por nome (com paginação)
    @GET
    @Path("/buscar")
    public Response buscarPorNome(
            @QueryParam("nome") String nome,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("10") int size) {
        
        if (nome == null || nome.trim().isEmpty()) {
            Resource<String> errorResource = new Resource<>("Parâmetro 'nome' é obrigatório");
            errorResource.addLink(uriInfo.getBaseUri().toString() + "api/produtos", "collection", "GET");
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(errorResource)
                    .build();
        }
        
        Page panachePage = Page.of(page, size);
        List<Produto> produtos = produtoService.buscarPorNome(nome, panachePage);
        long total = produtoService.countPorNome(nome);
        
        PageInfo pageInfo = new PageInfo(page, size, total);
        PagedResponse<Produto> pagedResponse = new PagedResponse<>(produtos, pageInfo);
        
        // Adicionar links HATEOAS
        String baseUri = uriInfo.getBaseUri().toString() + "api/produtos/buscar?nome=" + nome;
        String currentPageUri = baseUri + "&page=" + page + "&size=" + size;
        
        // Link da página atual (rel: self)
        pagedResponse.addLink(currentPageUri, "self", "GET");
        
        // Link da primeira página (rel: first)
        pagedResponse.addLink(baseUri + "&page=0&size=" + size, "first", "GET");
        
        // Link da próxima página (rel: next)
        if (pageInfo.isHasNext()) {
            pagedResponse.addLink(baseUri + "&page=" + (page + 1) + "&size=" + size, "next", "GET");
        }
        
        // Link da página anterior (rel: prev)
        if (pageInfo.isHasPrevious()) {
            pagedResponse.addLink(baseUri + "&page=" + (page - 1) + "&size=" + size, "prev", "GET");
        }
        
        // Link da última página (rel: last)
        if (pageInfo.getTotalPages() > 0) {
            pagedResponse.addLink(baseUri + "&page=" + (pageInfo.getTotalPages() - 1) + "&size=" + size, "last", "GET");
        }
        
        // Link para a coleção principal (rel: collection)
        pagedResponse.addLink(uriInfo.getBaseUri().toString() + "api/produtos", "collection", "GET");
        
        return Response.ok(pagedResponse).build();
    }

    // POST - Criar novo produto
    @POST
    public Response criar(@Valid Produto produto) {
        try {
            Produto produtoCriado = produtoService.criar(produto);
            Resource<Produto> resource = new Resource<>(produtoCriado);
            
            // Adicionar links HATEOAS
            String baseUri = uriInfo.getBaseUri().toString() + "api/produtos";
            String produtoUri = baseUri + "/" + produtoCriado.getId();
            URI location = URI.create(produtoUri);
            
            // Link do recurso criado (rel: self)
            resource.addLink(produtoUri, "self", "GET");
            
            // Link da lista de produtos (rel: collection)
            resource.addLink(baseUri, "collection", "GET");
            
            // Link de atualização (rel: update) com tipo
            resource.addLink(produtoUri, "update", "PUT", MediaType.APPLICATION_JSON);
            
            // Link de exclusão (rel: delete), sem body
            resource.addLink(produtoUri, "delete", "DELETE");
            
            return Response.created(location)
                    .entity(resource)
                    .build();
        } catch (Exception e) {
            Resource<String> errorResource = new Resource<>("Erro ao criar produto: " + e.getMessage());
            errorResource.addLink(uriInfo.getBaseUri().toString() + "api/produtos", "collection", "GET");
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(errorResource)
                    .build();
        }
    }

    // PUT - Atualizar produto existente
    @PUT
    @Path("/{id}")
    public Response atualizar(@PathParam("id") Long id, @Valid Produto produto) {
        Optional<Produto> produtoAtualizado = produtoService.atualizar(id, produto);
        if (produtoAtualizado.isPresent()) {
            Resource<Produto> resource = new Resource<>(produtoAtualizado.get());
            
            // Adicionar links HATEOAS
            String baseUri = uriInfo.getBaseUri().toString() + "api/produtos";
            String produtoUri = baseUri + "/" + id;
            
            // Link do recurso atualizado (rel: self)
            resource.addLink(produtoUri, "self", "GET");
            
            // Link da lista de produtos (rel: collection)
            resource.addLink(baseUri, "collection", "GET");
            
            // Link de atualização (rel: update) com tipo
            resource.addLink(produtoUri, "update", "PUT", MediaType.APPLICATION_JSON);
            
            // Link de exclusão (rel: delete), sem body
            resource.addLink(produtoUri, "delete", "DELETE");
            
            return Response.ok(resource).build();
        }
        
        Resource<String> errorResource = new Resource<>("Produto não encontrado");
        errorResource.addLink(uriInfo.getBaseUri().toString() + "api/produtos", "collection", "GET");
        return Response.status(Response.Status.NOT_FOUND)
                .entity(errorResource)
                .build();
    }

    // DELETE - Deletar produto
    @DELETE
    @Path("/{id}")
    public Response deletar(@PathParam("id") Long id) {
        boolean deletado = produtoService.deletar(id);
        if (deletado) {
            Resource<String> resource = new Resource<>("Produto deletado com sucesso");
            // Após deletar, o único link relevante é o da coleção
            resource.addLink(uriInfo.getBaseUri().toString() + "api/produtos", "collection", "GET");
            return Response.ok(resource).build();
        }
        
        Resource<String> errorResource = new Resource<>("Produto não encontrado");
        errorResource.addLink(uriInfo.getBaseUri().toString() + "api/produtos", "collection", "GET");
        return Response.status(Response.Status.NOT_FOUND)
                .entity(errorResource)
                .build();
    }
}
