package br.com.baozi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.com.baozi.model.Produto;

@Repository
public interface ProdutoRepository extends JpaRepository<Produto, Long> {
}
