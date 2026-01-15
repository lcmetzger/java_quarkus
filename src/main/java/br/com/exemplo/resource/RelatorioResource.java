package br.com.exemplo.resource;

import br.com.exemplo.dto.Resource;
import br.com.exemplo.model.Produto;
import br.com.exemplo.service.ProdutoService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Path("/api/relatorios")
@Produces(MediaType.APPLICATION_JSON)
public class RelatorioResource {

    @Inject
    ProdutoService produtoService;

    @Context
    UriInfo uriInfo;

    // GET - Relatório geral de produtos
    @GET
    @Path("/geral")
    public Response relatorioGeral() {
        List<Produto> produtos = produtoService.listarTodos();
        
        Map<String, Object> relatorio = new HashMap<>();
        relatorio.put("totalProdutos", produtos.size());
        
        // Calcular estatísticas
        BigDecimal valorTotalEstoque = BigDecimal.ZERO;
        int totalEstoque = 0;
        Map<String, Integer> produtosPorCategoria = new HashMap<>();
        
        for (Produto produto : produtos) {
            BigDecimal valorProduto = produto.getPreco()
                    .multiply(BigDecimal.valueOf(produto.getQuantidadeEstoque()));
            valorTotalEstoque = valorTotalEstoque.add(valorProduto);
            totalEstoque += produto.getQuantidadeEstoque();
            
            String categoria = produto.getCategoria() != null ? produto.getCategoria() : "Sem categoria";
            produtosPorCategoria.put(categoria, 
                produtosPorCategoria.getOrDefault(categoria, 0) + 1);
        }
        
        relatorio.put("valorTotalEstoque", valorTotalEstoque);
        relatorio.put("totalItensEstoque", totalEstoque);
        relatorio.put("produtosPorCategoria", produtosPorCategoria);
        relatorio.put("produtos", produtos);
        
        // Envolver em Resource com HATEOAS
        Resource<Map<String, Object>> resource = new Resource<>(relatorio);
        String baseUri = uriInfo.getBaseUri().toString() + "api";
        resource.addLink(baseUri + "/relatorios/geral", "self", "GET");
        resource.addLink(baseUri + "/relatorios/estoque-baixo", "estoque-baixo", "GET");
        resource.addLink(baseUri + "/produtos", "produtos", "GET");
        
        return Response.ok(resource).build();
    }

    // GET - Relatório de produtos com estoque baixo
    @GET
    @Path("/estoque-baixo")
    public Response relatorioEstoqueBaixo(@QueryParam("limite") @DefaultValue("10") Integer limite) {
        List<Produto> produtos = produtoService.buscarProdutosComEstoqueBaixo(limite);
        
        Map<String, Object> relatorio = new HashMap<>();
        relatorio.put("limite", limite);
        relatorio.put("totalProdutos", produtos.size());
        relatorio.put("produtos", produtos);
        
        // Envolver em Resource com HATEOAS
        Resource<Map<String, Object>> resource = new Resource<>(relatorio);
        String baseUri = uriInfo.getBaseUri().toString() + "api";
        resource.addLink(baseUri + "/relatorios/estoque-baixo?limite=" + limite, "self", "GET");
        resource.addLink(baseUri + "/relatorios/geral", "geral", "GET");
        resource.addLink(baseUri + "/produtos", "produtos", "GET");
        
        return Response.ok(resource).build();
    }

    // GET - Relatório por categoria
    @GET
    @Path("/categoria/{categoria}")
    public Response relatorioPorCategoria(@PathParam("categoria") String categoria) {
        List<Produto> produtos = produtoService.buscarPorCategoria(categoria);
        
        Map<String, Object> relatorio = new HashMap<>();
        relatorio.put("categoria", categoria);
        relatorio.put("totalProdutos", produtos.size());
        
        BigDecimal valorTotal = BigDecimal.ZERO;
        for (Produto produto : produtos) {
            valorTotal = valorTotal.add(produto.getPreco()
                    .multiply(BigDecimal.valueOf(produto.getQuantidadeEstoque())));
        }
        
        relatorio.put("valorTotal", valorTotal);
        relatorio.put("produtos", produtos);
        
        // Envolver em Resource com HATEOAS
        Resource<Map<String, Object>> resource = new Resource<>(relatorio);
        String baseUri = uriInfo.getBaseUri().toString() + "api";
        resource.addLink(baseUri + "/relatorios/categoria/" + categoria, "self", "GET");
        resource.addLink(baseUri + "/relatorios/geral", "geral", "GET");
        resource.addLink(baseUri + "/produtos/categoria/" + categoria, "produtos-categoria", "GET");
        resource.addLink(baseUri + "/produtos", "produtos", "GET");
        
        return Response.ok(resource).build();
    }
}
