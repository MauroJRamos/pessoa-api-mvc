package br.com.pessoaapi.controller;

import br.com.pessoaapi.dto.PageResponse;
import br.com.pessoaapi.dto.PessoaDTO;
import br.com.pessoaapi.service.PessoaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * CONTROLLER — camada de apresentação/entrada.
 *
 * Responsabilidades:
 *   1. Receber a requisição HTTP
 *   2. Validar o formato dos dados de entrada (@Valid)
 *   3. Delegar a lógica para o Service
 *   4. Devolver o ResponseEntity com o status HTTP correto
 *
 * O controller NÃO deve conter regras de negócio.
 * Se você se pegar escrevendo "if" de regra de negócio aqui, move pro Service.
 *
 * Convenção de status HTTP:
 *   GET    200 OK          (listagem e busca)
 *   POST   201 Created     (criação)
 *   PUT    200 OK          (atualização completa)
 *   DELETE 204 No Content  (remoção — sem corpo na resposta)
 */
@RestController
@RequestMapping("/api/v1/pessoas")
@RequiredArgsConstructor
public class PessoaController {

    private final PessoaService pessoaService;

    /**
     * POST /api/v1/pessoas
     * Cria uma nova pessoa.
     * @Valid aciona as anotações de validação do DTO (ex: @NotBlank, @Email)
     */
    @PostMapping
    public ResponseEntity<PessoaDTO.Response> criar(@RequestBody @Valid PessoaDTO.Request request) {
        PessoaDTO.Response response = pessoaService.criar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * GET /api/v1/pessoas/{id}
     * Busca uma pessoa pelo ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<PessoaDTO.Response> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(pessoaService.buscarPorId(id));
    }

    /**
     * GET /api/v1/pessoas
     * Lista todas as pessoas.
     * Aceita filtro opcional por nome: GET /api/v1/pessoas?nome=João
     */
    @GetMapping
    public ResponseEntity<PageResponse<PessoaDTO.Response>> listar(
            @RequestParam(defaultValue = "0")    int pagina,
            @RequestParam(defaultValue = "10")   int tamanho,
            @RequestParam(defaultValue = "nome") String ordenarPor,
            @RequestParam(defaultValue = "asc")  String direcao,
            @RequestParam(required = false)      String nome,
            @RequestParam(required = false)      String cidade) {

        return ResponseEntity.ok(
                pessoaService.listar(pagina, tamanho, ordenarPor, direcao, nome, cidade));
    }

    /**
     * PUT /api/v1/pessoas/{id}
     * Atualiza todos os dados de uma pessoa.
     */
    @PutMapping("/{id}")
    public ResponseEntity<PessoaDTO.Response> atualizar(
            @PathVariable Long id,
            @RequestBody @Valid PessoaDTO.Request request) {

        return ResponseEntity.ok(pessoaService.atualizar(id, request));
    }

    /**
     * DELETE /api/v1/pessoas/{id}
     * Remove uma pessoa. Retorna 204 sem corpo.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        pessoaService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
