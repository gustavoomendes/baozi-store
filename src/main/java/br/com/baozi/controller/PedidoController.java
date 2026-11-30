package br.com.baozi.controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.baozi.model.Cliente;
import br.com.baozi.model.Pedido;
import br.com.baozi.model.Produto;
import br.com.baozi.repository.ClienteRepository;
import br.com.baozi.repository.PedidoRepository;
import br.com.baozi.repository.ProdutoRepository;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final ProdutoRepository produtoRepository;

    public PedidoController(PedidoRepository pedidoRepository,
                            ClienteRepository clienteRepository,
                            ProdutoRepository produtoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        this.produtoRepository = produtoRepository;
    }

    // POST /pedidos - registra um pedido (cliente + produto + quantidade)
    @PostMapping
    public ResponseEntity<?> criar(@Valid @RequestBody Pedido pedido) {
        ResponseEntity<?> erro = vincularClienteEProduto(pedido);
        if (erro != null) {
            return erro;
        }
        pedido.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoRepository.save(pedido));
    }

    // GET /pedidos - lista todos os pedidos
    @GetMapping
    public List<Pedido> listarTodos() {
        return pedidoRepository.findAll();
    }

    // GET /pedidos/{id} - consulta um pedido pelo ID
    @GetMapping("/{id}")
    public ResponseEntity<Pedido> buscarPorId(@PathVariable Long id) {
        return pedidoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // PUT /pedidos/{id} - atualiza um pedido existente (opcional)
    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @Valid @RequestBody Pedido dados) {
        if (!pedidoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        ResponseEntity<?> erro = vincularClienteEProduto(dados);
        if (erro != null) {
            return erro;
        }
        dados.setId(id);
        return ResponseEntity.ok(pedidoRepository.save(dados));
    }

    // DELETE /pedidos/{id} - apaga um pedido
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> apagar(@PathVariable Long id) {
        if (!pedidoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        pedidoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Busca no banco o cliente e o produto informados pelo ID no corpo do pedido.
     * Retorna uma resposta de erro se algum deles nao existir, ou null se estiver tudo certo.
     */
    private ResponseEntity<?> vincularClienteEProduto(Pedido pedido) {
        Long clienteId = pedido.getCliente().getId();
        Long produtoId = pedido.getProduto().getId();

        Optional<Cliente> cliente = clienteId == null ? Optional.empty() : clienteRepository.findById(clienteId);
        if (cliente.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Cliente com id " + clienteId + " nao encontrado"));
        }
        Optional<Produto> produto = produtoId == null ? Optional.empty() : produtoRepository.findById(produtoId);
        if (produto.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Produto com id " + produtoId + " nao encontrado"));
        }
        pedido.setCliente(cliente.get());
        pedido.setProduto(produto.get());
        return null;
    }
}
