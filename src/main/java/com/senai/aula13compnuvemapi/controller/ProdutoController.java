package com.senai.aula13compnuvemapi.controller;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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

import com.senai.aula13compnuvemapi.models.Produto;

@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    private final List<Produto> produtos = new ArrayList<>();
    private int proximoId = 1;

    public ProdutoController() {
        adicionar(new Produto(null, "Notebook", 10, 3500.0));
        adicionar(new Produto(null, "Mouse", 50, 100.0));
        adicionar(new Produto(null, "Teclado", 30, 250.0));
    }

    // GET /produtos -> lista todos
    @GetMapping
    public synchronized List<Produto> listarProdutos() {
        return new ArrayList<>(produtos);
    }

    // GET /produtos/{id} -> busca um produto
    @GetMapping("/{id}")
    public synchronized ResponseEntity<?> buscarProduto(@PathVariable int id) {
        Produto produto = buscarPorId(id);
        if (produto == null) {
            return naoEncontrado(id);
        }
        return ResponseEntity.ok(produto);
    }

    // POST /produtos -> cadastra (o id é gerado se não for enviado)
    @PostMapping
    public synchronized ResponseEntity<?> adicionarProduto(@RequestBody Produto produto) {
        if (produto.getNome() == null || produto.getNome().isBlank() || produto.getPreco() == null) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Os campos nome e preco são obrigatórios"));
        }
        Produto salvo = adicionar(produto);
        return ResponseEntity.created(URI.create("/produtos/" + salvo.getId())).body(salvo);
    }

    // PUT /produtos/{id} -> atualiza os campos enviados (nome, quantidade, preco)
    @PutMapping("/{id}")
    public synchronized ResponseEntity<?> atualizarProduto(@PathVariable int id, @RequestBody Produto dados) {
        Produto produto = buscarPorId(id);
        if (produto == null) {
            return naoEncontrado(id);
        }
        if (dados.getNome() != null && !dados.getNome().isBlank()) {
            produto.setNome(dados.getNome());
        }
        if (dados.getQuantidade() != null) {
            produto.setQuantidade(dados.getQuantidade());
        }
        if (dados.getPreco() != null) {
            produto.setPreco(dados.getPreco());
        }
        return ResponseEntity.ok(produto);
    }

    // DELETE /produtos/{id} -> remove
    @DeleteMapping("/{id}")
    public synchronized ResponseEntity<?> removerProduto(@PathVariable int id) {
        boolean removido = produtos.removeIf(p -> p.getId() == id);
        if (!removido) {
            return naoEncontrado(id);
        }
        return ResponseEntity.ok(Map.of("mensagem", "Produto " + id + " removido com sucesso"));
    }

    private Produto adicionar(Produto produto) {
        Integer id = produto.getId();
        if (id == null || id <= 0 || buscarPorId(id) != null) {
            id = proximoId;
        }
        produto.setId(id);
        proximoId = Math.max(proximoId, id + 1);
        produtos.add(produto);
        return produto;
    }

    private Produto buscarPorId(int id) {
        for (Produto p : produtos) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    private ResponseEntity<Map<String, String>> naoEncontrado(int id) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("erro", "Produto " + id + " não encontrado"));
    }
}
