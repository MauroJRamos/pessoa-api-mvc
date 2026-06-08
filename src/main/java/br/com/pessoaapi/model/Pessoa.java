package br.com.pessoaapi.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * MODEL — representa a tabela "pessoas" no banco de dados.
 *
 * No padrão MVC essa classe faz dois papéis ao mesmo tempo:
 *   1. Entidade JPA (@Entity) — mapeada para o banco
 *   2. Modelo de domínio — contém os dados do negócio
 *
 * Isso é simples e funciona bem para projetos menores.
 * Quando o sistema cresce, separamos em Entity + Domain (como no projeto anterior).
 *
 * Lombok:
 *   @Getter / @Setter  → gera os métodos automaticamente
 *   @NoArgsConstructor → construtor vazio (exigido pelo JPA)
 *   @AllArgsConstructor → construtor com todos os campos
 *   @Builder           → padrão Builder para criação de objetos
 */
@Entity
@Table(name = "pessoas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Pessoa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Nome é obrigatório")
    @Size(min = 2, max = 150, message = "Nome deve ter entre 2 e 150 caracteres")
    @Column(nullable = false, length = 150)
    private String nome;

    @NotBlank(message = "CPF é obrigatório")
    @Size(min = 11, max = 11, message = "CPF deve ter exatamente 11 dígitos (sem pontuação)")
    @Column(nullable = false, unique = true, length = 11)
    private String cpf;

    @NotBlank(message = "E-mail é obrigatório")
    @Email(message = "E-mail inválido")
    @Column(nullable = false, length = 200)
    private String email;

    @Size(max = 20, message = "Telefone deve ter no máximo 20 caracteres")
    @Column(length = 20)
    private String telefone;

    @Past(message = "Data de nascimento deve ser uma data passada")
    private LocalDate dataNascimento;

    // Endereço como campos simples — no futuro podemos extrair para @Embedded
    @Size(max = 200)
    private String logradouro;

    @Size(max = 10)
    private String numero;

    @Size(max = 100)
    private String bairro;

    @Size(max = 100)
    private String cidade;

    @Size(max = 2)
    private String estado;

    @Size(max = 8)
    private String cep;

    // Auditoria básica — quem e quando criou/atualizou
    @Column(nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    private LocalDateTime atualizadoEm;

    /**
     * @PrePersist — executado automaticamente pelo JPA antes de um INSERT.
     * Garante que criadoEm sempre seja preenchido, sem depender do cliente.
     */
    @PrePersist
    private void prePersist() {
        this.criadoEm = LocalDateTime.now();
        this.atualizadoEm = LocalDateTime.now();
    }

    /**
     * @PreUpdate — executado automaticamente pelo JPA antes de um UPDATE.
     */
    @PreUpdate
    private void preUpdate() {
        this.atualizadoEm = LocalDateTime.now();
    }
}
