package br.com.exemplo.service;

import br.com.exemplo.model.Produto;
import br.com.exemplo.repository.ProdutoRepository;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class ProdutoService {

    @Inject
    ProdutoRepository produtoRepository;

    public List<Produto> listarTodos() {
        return produtoRepository.listAll();
    }

    public List<Produto> listarTodos(Page page) {
        return produtoRepository.findAll().page(page).list();
    }

    public long countTodos() {
        return produtoRepository.count();
    }

    public Optional<Produto> buscarPorId(Long id) {
        return produtoRepository.findByIdOptional(id);
    }

    @Transactional
    public Produto criar(Produto produto) {
        produtoRepository.persist(produto);
        return produto;
    }

    @Transactional
    public Optional<Produto> atualizar(Long id, Produto produtoAtualizado) {
        Optional<Produto> produtoOptional = produtoRepository.findByIdOptional(id);
        if (produtoOptional.isPresent()) {
            Produto produto = produtoOptional.get();
            produto.setNome(produtoAtualizado.getNome());
            produto.setDescricao(produtoAtualizado.getDescricao());
            produto.setPreco(produtoAtualizado.getPreco());
            produto.setQuantidadeEstoque(produtoAtualizado.getQuantidadeEstoque());
            produto.setCategoria(produtoAtualizado.getCategoria());
            produtoRepository.persist(produto);
            return Optional.of(produto);
        }
        return Optional.empty();
    }

    @Transactional
    public boolean deletar(Long id) {
        return produtoRepository.deleteById(id);
    }

    public List<Produto> buscarPorCategoria(String categoria) {
        return produtoRepository.buscarPorCategoria(categoria);
    }

    public List<Produto> buscarPorCategoria(String categoria, Page page) {
        return produtoRepository.buscarPorCategoria(categoria, page);
    }

    public long countPorCategoria(String categoria) {
        return produtoRepository.countPorCategoria(categoria);
    }

    public List<Produto> buscarPorNome(String nome) {
        return produtoRepository.buscarPorNome(nome);
    }

    public List<Produto> buscarPorNome(String nome, Page page) {
        return produtoRepository.buscarPorNome(nome, page);
    }

    public long countPorNome(String nome) {
        return produtoRepository.countPorNome(nome);
    }

    public List<Produto> buscarProdutosComEstoqueBaixo(Integer limite) {
        return produtoRepository.buscarProdutosComEstoqueBaixo(limite);
    }

    public List<Produto> buscarProdutosComEstoqueBaixo(Integer limite, Page page) {
        return produtoRepository.buscarProdutosComEstoqueBaixo(limite, page);
    }

    public long countProdutosComEstoqueBaixo(Integer limite) {
        return produtoRepository.countProdutosComEstoqueBaixo(limite);
    }
}
