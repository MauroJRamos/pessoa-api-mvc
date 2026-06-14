package br.com.pessoaapi.controller;

import br.com.pessoaapi.dto.PageResponse;
import br.com.pessoaapi.dto.PessoaDTO;
import br.com.pessoaapi.service.PessoaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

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
@Tag(name = "Pessoas", description = "Gerenciamento de cadastro de pessoas")
public class PessoaController {

    private final PessoaService pessoaService;

    /**
     * POST /api/v1/pessoas
     * Cria uma nova pessoa.
     * @Valid aciona as anotações de validação do DTO (ex: @NotBlank, @Email)
     */
    @Operation(summary = "Criar pessoa", description = "Cadastra uma nova pessoa no sistema")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Pessoa criada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados invalidos"),
            @ApiResponse(responseCode = "409", description = "CPF ja cadastrado")
    })
    @PostMapping
    public ResponseEntity<PessoaDTO.Response> criar(@RequestBody @Valid PessoaDTO.Request request) {
        PessoaDTO.Response response = pessoaService.criar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * GET /api/v1/pessoas/{id}
     * Busca uma pessoa pelo ID.
     */
    @Operation(summary = "Buscar por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pessoa encontrada"),
            @ApiResponse(responseCode = "404", description = "Pessoa nao encontrada")
    })
    @GetMapping("/{id}")
    public ResponseEntity<PessoaDTO.Response> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(pessoaService.buscarPorId(id));
    }

    /**
     * GET /api/v1/pessoas
     * Lista todas as pessoas.
     * Aceita filtro opcional por nome: GET /api/v1/pessoas?nome=João
     */
    @Operation(summary = "Listar pessoas", description = "Lista paginada com filtros opcionais por nome e cidade")
    @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
    @GetMapping
    public ResponseEntity<PageResponse<PessoaDTO.Response>> listar(
            @Parameter(description = "Indice da pagina (comeca em 0)") @RequestParam(defaultValue = "0") int pagina,
            @Parameter(description = "Registros por pagina") @RequestParam(defaultValue = "10") int tamanho,
            @Parameter(description = "Campo para ordenacao") @RequestParam(defaultValue = "nome") String ordenarPor,
            @Parameter(description = "asc ou desc") @RequestParam(defaultValue = "asc") String direcao,
            @Parameter(description = "Filtro parcial por nome") @RequestParam(required = false) String nome,
            @Parameter(description = "Filtro por cidade") @RequestParam(required = false) String cidade) {

        return ResponseEntity.ok(
                pessoaService.listar(pagina, tamanho, ordenarPor, direcao, nome, cidade));
    }

    /**
     * PUT /api/v1/pessoas/{id}
     * Atualiza todos os dados de uma pessoa.
     */
    @Operation(summary = "Atualizar pessoa")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pessoa atualizada"),
            @ApiResponse(responseCode = "404", description = "Pessoa nao encontrada"),
            @ApiResponse(responseCode = "409", description = "CPF ja cadastrado por outra pessoa")
    })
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
    @Operation(summary = "Deletar pessoa")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Pessoa deletada"),
            @ApiResponse(responseCode = "404", description = "Pessoa nao encontrada")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        pessoaService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
