package br.com.pessoaapi.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO — Data Transfer Object.
 *
 * Por que usar DTOs e não enviar/receber a entidade diretamente?
 *
 *   1. SEGURANÇA: evita expor campos internos (ex: criadoEm, id gerado)
 *   2. CONTROLE: você decide exatamente o que entra e o que sai da API
 *   3. EVOLUÇÃO: pode mudar o banco sem quebrar o contrato da API
 *
 * Separamos em Request (o que entra) e Response (o que sai).
 * Essa é uma boa prática de mercado — mesmo no MVC simples.
 */
public class PessoaDTO {

    /**
     * REQUEST — dados que o cliente envia para criar ou atualizar uma pessoa.
     * As validações ficam aqui, não na entidade.
     */
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Dados para criacao ou atualizacao de uma pessoa")
    public static class Request {

        @NotBlank(message = "Nome é obrigatório")
        @Size(min = 2, max = 150, message = "Nome deve ter entre 2 e 150 caracteres")
        @Schema(description = "Nome completo", example = "Joao da Silva")
        private String nome;

        @NotBlank(message = "CPF é obrigatório")
        @Size(min = 11, max = 11, message = "CPF deve ter exatamente 11 dígitos (sem pontuação)")
        @Schema(description = "CPF sem pontuacao", example = "12345678901")
        private String cpf;

        @NotBlank(message = "E-mail é obrigatório")
        @Email(message = "E-mail inválido")
        @Schema(description = "Email valido", example = "joao@email.com")
        private String email;

        private String telefone;

        @Past(message = "Data de nascimento deve ser uma data passada")
        private LocalDate dataNascimento;

        private String logradouro;
        private String numero;
        private String bairro;
        private String cidade;

        @Size(max = 2, message = "Estado deve ter 2 letras (ex: SC)")
        @Schema(description = "Estado com 2 letras", example = "SC")
        private String estado;

        @Size(max = 8, message = "CEP deve ter 8 dígitos (sem traço)")
        private String cep;
    }

    /**
     * RESPONSE — dados que a API devolve para o cliente.
     * Inclui o id e os campos de auditoria, que o cliente não envia mas quer receber.
     */
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {

        private Long id;
        private String nome;
        private String cpf;
        private String email;
        private String telefone;
        private LocalDate dataNascimento;
        private String logradouro;
        private String numero;
        private String bairro;
        private String cidade;
        private String estado;
        private String cep;
        private LocalDateTime criadoEm;
        private LocalDateTime atualizadoEm;
    }
}
