package com.senai.aula13compnuvemapi;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.senai.aula13compnuvemapi.controller.ProdutoController;

class ProdutoControllerTests {

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new ProdutoController()).build();
    }

    @Test
    void listaOsProdutosIniciais() throws Exception {
        mvc.perform(get("/produtos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].nome").value("Notebook"));
    }

    @Test
    void cadastraProdutoGerandoId() throws Exception {
        mvc.perform(post("/produtos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Mac M6\",\"quantidade\":3,\"preco\":12000}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.quantidade").value(3));

        mvc.perform(post("/produtos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Iphone 18\",\"preco\":8000}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5));

        mvc.perform(get("/produtos")).andExpect(jsonPath("$.length()").value(5));
    }

    @Test
    void recusaProdutoSemNome() throws Exception {
        mvc.perform(post("/produtos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"preco\":10}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void atualizaQuantidadeEPrecoMantendoNome() throws Exception {
        mvc.perform(put("/produtos/2").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantidade\":80,\"preco\":120}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Mouse"))
                .andExpect(jsonPath("$.quantidade").value(80))
                .andExpect(jsonPath("$.preco").value(120.0));
    }

    @Test
    void removeProdutoEDepoisRetorna404() throws Exception {
        mvc.perform(delete("/produtos/1")).andExpect(status().isOk());
        mvc.perform(get("/produtos/1")).andExpect(status().isNotFound());
        mvc.perform(delete("/produtos/1")).andExpect(status().isNotFound());
    }
}
