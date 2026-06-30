package br.com.pessoaapi.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import br.com.pessoaapi.dto.PessoaDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

/**
 * Testes de integracao — sobe o contexto Spring completo com H2.
 *
 * @SpringBootTest — sobe a aplicacao completa.
 * @AutoConfigureMockMvc — injeta o MockMvc para simular requisicoes HTTP.
 * @ActiveProfiles("dev") — usa H2 em memoria, sem precisar do PostgreSQL.
 * @DirtiesContext — recria o contexto apos cada classe para isolar os testes.
 */
@WithMockUser(roles = "ADMIN")
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@DisplayName("PessoaController — Integracao")
class PessoaControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String BASE_URL = "/api/v1/pessoas";

    private PessoaDTO.Request requestValido() {
        return PessoaDTO.Request.builder()
                .nome("Integracao Teste")
                .cpf("98765432100")
                .email("integracao@email.com")
                .telefone("47999000000")
                .dataNascimento(LocalDate.of(1992, 3, 10))
                .cidade("Blumenau")
                .estado("SC")
                .build();
    }

    @Test
    @DisplayName("POST /pessoas — 201 ao criar pessoa valida")
    void deveCriarPessoaValida() throws Exception {
        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nome").value("Integracao Teste"))
                .andExpect(jsonPath("$.cpf").value("98765432100"));
    }

    @Test
    @DisplayName("POST /pessoas — 400 ao enviar dados invalidos")
    void deveRetornar400QuandoDadosInvalidos() throws Exception {
        var requestInvalido = PessoaDTO.Request.builder()
                .nome("A")
                .cpf("123")
                .email("invalido")
                .build();

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestInvalido)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Erro de validação"))
                .andExpect(jsonPath("$.erros").isMap());
    }

    @Test
    @DisplayName("GET /pessoas/{id} — 404 quando ID nao existe")
    void deveRetornar404QuandoIdInexistente() throws Exception {
        mockMvc.perform(get(BASE_URL + "/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Pessoa não encontrada"));
    }

    @Test
    @DisplayName("GET /pessoas — retorna pagina com estrutura correta")
    void deveRetornarPaginaComEstrutura() throws Exception {
        mockMvc.perform(get(BASE_URL)
                        .param("pagina", "0")
                        .param("tamanho", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo").isArray())
                .andExpect(jsonPath("$.paginaAtual").value(0))
                .andExpect(jsonPath("$.tamanhoPagina").value(5))
                .andExpect(jsonPath("$.totalElementos").isNumber());
    }

    @Test
    @DisplayName("POST /pessoas — 409 ao duplicar CPF")
    void deveRetornar409QuandoCpfDuplicado() throws Exception {
        var request = PessoaDTO.Request.builder()
                .nome("Duplicado Teste")
                .cpf("11122233344")
                .email("dup@email.com")
                .build();

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Conflito de dados"));
    }

    @Test
    @DisplayName("DELETE /pessoas/{id} — 204 ao deletar pessoa existente")
    void deveDeletarPessoaExistente() throws Exception {
        var result = mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isCreated())
                .andReturn();

        var body = objectMapper.readTree(result.getResponse().getContentAsString());
        var id = body.get("id").asLong();

        mockMvc.perform(delete(BASE_URL + "/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(BASE_URL + "/" + id))
                .andExpect(status().isNotFound());
    }
}
