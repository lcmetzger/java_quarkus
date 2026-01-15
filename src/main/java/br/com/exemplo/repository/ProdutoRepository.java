package br.com.exemplo.repository;

import br.com.exemplo.model.Produto;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class ProdutoRepository implements PanacheRepository<Produto> {

    public List<Produto> buscarPorCategoria(String categoria) {
        return find("categoria", categoria).list();
    }

    public List<Produto> buscarPorCategoria(String categoria, Page page) {
        return find("categoria", categoria).page(page).list();
    }

    public long countPorCategoria(String categoria) {
        return count("categoria", categoria);
    }

    public List<Produto> buscarPorNome(String nome) {
        return find("nome LIKE ?1", "%" + nome + "%").list();
    }

    public List<Produto> buscarPorNome(String nome, Page page) {
        return find("nome LIKE ?1", "%" + nome + "%").page(page).list();
    }

    public long countPorNome(String nome) {
        return count("nome LIKE ?1", "%" + nome + "%");
    }

    public List<Produto> buscarProdutosComEstoqueBaixo(Integer limite) {
        return find("quantidadeEstoque <= ?1", limite).list();
    }

    public List<Produto> buscarProdutosComEstoqueBaixo(Integer limite, Page page) {
        return find("quantidadeEstoque <= ?1", limite).page(page).list();
    }

    public long countProdutosComEstoqueBaixo(Integer limite) {
        return count("quantidadeEstoque <= ?1", limite);
    }
}
