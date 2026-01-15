package br.com.exemplo.config;

import br.com.exemplo.model.Produto;
import br.com.exemplo.repository.ProdutoRepository;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;

@Singleton
public class DataInitializer {

    @Inject
    ProdutoRepository produtoRepository;

    @Transactional
    public void init(@Observes StartupEvent ev) {
        // Verifica se já existem produtos
        if (produtoRepository.count() > 0) {
            return;
        }

        // Cria produtos de exemplo
        criarProduto("Notebook Dell", "Notebook Dell Inspiron 15 com 8GB RAM", 
                new BigDecimal("3299.90"), 15, "Eletrônicos");
        criarProduto("Mouse Logitech", "Mouse sem fio Logitech MX Master 3", 
                new BigDecimal("399.90"), 30, "Periféricos");
        criarProduto("Teclado Mecânico", "Teclado mecânico RGB com switches azuis", 
                new BigDecimal("599.90"), 20, "Periféricos");
        criarProduto("Monitor LG 27\"", "Monitor LG UltraWide 27 polegadas 4K", 
                new BigDecimal("1899.90"), 10, "Monitores");
        criarProduto("Webcam HD", "Webcam Full HD 1080p com microfone integrado", 
                new BigDecimal("249.90"), 25, "Periféricos");
        criarProduto("SSD 1TB", "SSD SATA 1TB de alta velocidade", 
                new BigDecimal("499.90"), 40, "Armazenamento");
        criarProduto("Memória RAM 16GB", "Kit memória RAM DDR4 16GB 3200MHz", 
                new BigDecimal("399.90"), 35, "Componentes");
    }

    private void criarProduto(String nome, String descricao, BigDecimal preco, 
                             Integer quantidade, String categoria) {
        Produto produto = new Produto();
        produto.setNome(nome);
        produto.setDescricao(descricao);
        produto.setPreco(preco);
        produto.setQuantidadeEstoque(quantidade);
        produto.setCategoria(categoria);
        produtoRepository.persist(produto);
    }
}
