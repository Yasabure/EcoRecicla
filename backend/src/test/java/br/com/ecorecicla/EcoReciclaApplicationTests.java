package br.com.ecorecicla;

import br.com.ecorecicla.model.RegistroResiduo;
import br.com.ecorecicla.repository.RegistroResiduoRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/*
 * Bateria de testes de integração para todos os endpoints REST do EcoRecicla.
 *
 * Usa H2 em memória (mesmo banco da aplicação) e MockMvc para simular
 * requisições HTTP sem precisar subir um servidor real.
 *
 * @BeforeEach garante que cada teste começa com exatamente 1 registro
 * no banco, tornando os resultados previsíveis e independentes entre si.
 */
@SpringBootTest
@AutoConfigureMockMvc
class EcoReciclaApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RegistroResiduoRepository repository;

    @Autowired
    private ObjectMapper objectMapper;

    private Long idExistente;

    @BeforeEach
    void prepararBancoDeTestes() {
        repository.deleteAll();
        RegistroResiduo registro = new RegistroResiduo("Curitiba", "PR", 310000.0, 38.8, 2024);
        idExistente = repository.save(registro).getId();
    }

    // ------------------------------------------------------------------ GET --

    @Test
    @DisplayName("GET /api/registros → 200 OK com lista de registros")
    void listarTodos_deveRetornar200ComLista() throws Exception {
        mockMvc.perform(get("/api/registros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].municipio", is("Curitiba")));
    }

    @Test
    @DisplayName("GET /api/registros/{id} com ID existente → 200 OK com o registro")
    void buscarPorId_existente_deveRetornar200() throws Exception {
        mockMvc.perform(get("/api/registros/{id}", idExistente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(idExistente.intValue())))
                .andExpect(jsonPath("$.municipio", is("Curitiba")))
                .andExpect(jsonPath("$.estado", is("PR")))
                .andExpect(jsonPath("$.quantidadeGerada", is(310000.0)))
                .andExpect(jsonPath("$.taxaReciclagem", is(38.8)))
                .andExpect(jsonPath("$.ano", is(2024)));
    }

    @Test
    @DisplayName("GET /api/registros/{id} com ID inexistente → 404 Not Found")
    void buscarPorId_inexistente_deveRetornar404() throws Exception {
        mockMvc.perform(get("/api/registros/9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/registros/estado/{estado} com resultados → 200 OK com lista filtrada")
    void buscarPorEstado_comResultados_deveRetornar200() throws Exception {
        mockMvc.perform(get("/api/registros/estado/PR"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].estado", is("PR")));
    }

    @Test
    @DisplayName("GET /api/registros/estado/{estado} sem resultados → 200 OK com lista vazia")
    void buscarPorEstado_semResultados_deveRetornar200ListaVazia() throws Exception {
        mockMvc.perform(get("/api/registros/estado/ZZ"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("GET /api/registros/abaixo-meta?meta=50 → 200 OK (Curitiba 38.8% está abaixo de 50)")
    void buscarAbaixoDaMeta_comResultado_deveRetornar200() throws Exception {
        mockMvc.perform(get("/api/registros/abaixo-meta").param("meta", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].municipio", is("Curitiba")));
    }

    @Test
    @DisplayName("GET /api/registros/abaixo-meta?meta=30 → 200 OK com lista vazia (Curitiba 38.8% está acima de 30)")
    void buscarAbaixoDaMeta_semResultado_deveRetornar200ListaVazia() throws Exception {
        mockMvc.perform(get("/api/registros/abaixo-meta").param("meta", "30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("GET /api/registros/acima-taxa?taxa=30 → 200 OK (Curitiba 38.8% está acima de 30)")
    void buscarAcimaDaTaxa_comResultado_deveRetornar200() throws Exception {
        mockMvc.perform(get("/api/registros/acima-taxa").param("taxa", "30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].municipio", is("Curitiba")));
    }

    @Test
    @DisplayName("GET /api/registros/acima-taxa?taxa=50 → 200 OK com lista vazia (Curitiba 38.8% está abaixo de 50)")
    void buscarAcimaDaTaxa_semResultado_deveRetornar200ListaVazia() throws Exception {
        mockMvc.perform(get("/api/registros/acima-taxa").param("taxa", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // ----------------------------------------------------------------- POST --

    @Test
    @DisplayName("POST /api/registros com dados válidos → 201 Created com o registro salvo")
    void cadastrar_dadosValidos_deveRetornar201() throws Exception {
        RegistroResiduo novo = new RegistroResiduo("Florianopolis", "SC", 95000.0, 42.3, 2024);

        mockMvc.perform(post("/api/registros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(novo)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.municipio", is("Florianopolis")))
                .andExpect(jsonPath("$.estado", is("SC")));
    }

    @Test
    @DisplayName("POST /api/registros com município vazio → 400 Bad Request")
    void cadastrar_municipioVazio_deveRetornar400() throws Exception {
        String json = "{\"municipio\":\"\",\"estado\":\"SC\",\"quantidadeGerada\":100.0,\"taxaReciclagem\":20.0,\"ano\":2024}";

        mockMvc.perform(post("/api/registros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/registros com taxa de reciclagem acima de 100 → 400 Bad Request")
    void cadastrar_taxaInvalida_deveRetornar400() throws Exception {
        String json = "{\"municipio\":\"Teste\",\"estado\":\"SP\",\"quantidadeGerada\":100.0,\"taxaReciclagem\":150.0,\"ano\":2024}";

        mockMvc.perform(post("/api/registros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/registros com ano anterior a 2000 → 400 Bad Request")
    void cadastrar_anoInvalido_deveRetornar400() throws Exception {
        String json = "{\"municipio\":\"Teste\",\"estado\":\"SP\",\"quantidadeGerada\":100.0,\"taxaReciclagem\":25.0,\"ano\":1999}";

        mockMvc.perform(post("/api/registros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    // ------------------------------------------------------------------ PUT --

    @Test
    @DisplayName("PUT /api/registros/{id} com ID existente → 200 OK com dados atualizados")
    void atualizar_existente_deveRetornar200() throws Exception {
        RegistroResiduo atualizado = new RegistroResiduo("Curitiba Atualizada", "PR", 320000.0, 40.0, 2025);

        mockMvc.perform(put("/api/registros/{id}", idExistente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(atualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(idExistente.intValue())))
                .andExpect(jsonPath("$.municipio", is("Curitiba Atualizada")))
                .andExpect(jsonPath("$.taxaReciclagem", is(40.0)))
                .andExpect(jsonPath("$.ano", is(2025)));
    }

    @Test
    @DisplayName("PUT /api/registros/{id} com ID inexistente → 404 Not Found")
    void atualizar_inexistente_deveRetornar404() throws Exception {
        RegistroResiduo atualizado = new RegistroResiduo("Municipio", "SP", 100.0, 25.0, 2024);

        mockMvc.perform(put("/api/registros/9999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(atualizado)))
                .andExpect(status().isNotFound());
    }

    // --------------------------------------------------------------- DELETE --

    @Test
    @DisplayName("DELETE /api/registros/{id} com ID existente → 204 No Content")
    void excluir_existente_deveRetornar204() throws Exception {
        mockMvc.perform(delete("/api/registros/{id}", idExistente))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("DELETE /api/registros/{id} com ID inexistente → 404 Not Found")
    void excluir_inexistente_deveRetornar404() throws Exception {
        mockMvc.perform(delete("/api/registros/9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /api/registros/{id} duas vezes → segundo DELETE retorna 404")
    void excluir_duasVezes_segundoDeveRetornar404() throws Exception {
        mockMvc.perform(delete("/api/registros/{id}", idExistente))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/registros/{id}", idExistente))
                .andExpect(status().isNotFound());
    }
}
