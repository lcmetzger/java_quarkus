package br.com.exemplo.resource;

import br.com.exemplo.model.Produto;
import br.com.exemplo.service.ProdutoService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Path("/api/download")
public class DownloadResource {

    @Inject
    ProdutoService produtoService;

    // GET - Download de lista de produtos em formato CSV
    @GET
    @Path("/produtos-csv")
    @Produces("text/csv")
    public Response downloadProdutosCSV() {
        List<Produto> produtos = produtoService.listarTodos();
        
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintWriter writer = new PrintWriter(baos, true, StandardCharsets.UTF_8);
        
        // Cabeçalho CSV
        writer.println("ID,Nome,Descrição,Preço,Quantidade em estoque,Categoria,Data de criação");
        
        // Dados dos produtos
        for (Produto produto : produtos) {
            writer.printf("%d,\"%s\",\"%s\",%.2f,%d,\"%s\",%s%n",
                produto.getId(),
                produto.getNome() != null ? produto.getNome() : "",
                produto.getDescricao() != null ? produto.getDescricao() : "",
                produto.getPreco() != null ? produto.getPreco() : 0.0,
                produto.getQuantidadeEstoque() != null ? produto.getQuantidadeEstoque() : 0,
                produto.getCategoria() != null ? produto.getCategoria() : "",
                produto.getDataCriacao() != null ? produto.getDataCriacao().toString() : ""
            );
        }
        
        writer.close();
        byte[] csvBytes = baos.toByteArray();
        
        return Response.ok(new ByteArrayInputStream(csvBytes))
                .header("Content-Disposition", "attachment; filename=\"produtos.csv\"")
                .header("Content-Type", "text/csv; charset=UTF-8")
                .build();
    }

    // GET - Download de lista de produtos em formato TXT
    @GET
    @Path("/produtos-txt")
    @Produces("text/plain")
    public Response downloadProdutosTXT() {
        List<Produto> produtos = produtoService.listarTodos();
        
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintWriter writer = new PrintWriter(baos, true, StandardCharsets.UTF_8);
        
        writer.println("========================================");
        writer.println("RELATÓRIO DE PRODUTOS");
        writer.println("========================================");
        writer.println();
        
        for (Produto produto : produtos) {
            writer.println("ID: " + produto.getId());
            writer.println("Nome: " + (produto.getNome() != null ? produto.getNome() : ""));
            writer.println("Descrição: " + (produto.getDescricao() != null ? produto.getDescricao() : ""));
            writer.println("Preço: R$ " + (produto.getPreco() != null ? produto.getPreco() : "0.00"));
            writer.println("Quantidade em Estoque: " + (produto.getQuantidadeEstoque() != null ? produto.getQuantidadeEstoque() : 0));
            writer.println("Categoria: " + (produto.getCategoria() != null ? produto.getCategoria() : "Sem categoria"));
            writer.println("Data de Criação: " + (produto.getDataCriacao() != null ? produto.getDataCriacao() : ""));
            writer.println("----------------------------------------");
        }
        
        writer.println();
        writer.println("Total de produtos: " + produtos.size());
        
        writer.close();
        byte[] txtBytes = baos.toByteArray();
        
        return Response.ok(new ByteArrayInputStream(txtBytes))
                .header("Content-Disposition", "attachment; filename=\"produtos.txt\"")
                .header("Content-Type", "text/plain; charset=UTF-8")
                .build();
    }

    // GET - Download de exemplo de arquivo JSON
    @GET
    @Path("/exemplo-json")
    @Produces(MediaType.APPLICATION_JSON)
    public Response downloadExemploJSON() {
        String jsonExemplo = """
            {
              "exemplo": "Este é um arquivo JSON de exemplo",
              "data": "2024-01-01",
              "itens": [
                {"id": 1, "nome": "Item 1"},
                {"id": 2, "nome": "Item 2"}
              ]
            }
            """;
        
        byte[] jsonBytes = jsonExemplo.getBytes(StandardCharsets.UTF_8);
        
        return Response.ok(new ByteArrayInputStream(jsonBytes))
                .header("Content-Disposition", "attachment; filename=\"exemplo.json\"")
                .header("Content-Type", "application/json; charset=UTF-8")
                .build();
    }
}
