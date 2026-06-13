package br.com.pessoaapi.repository;

import br.com.pessoaapi.model.Pessoa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * REPOSITORY — camada de acesso a dados.
 *
 * JpaRepository<Pessoa, Long> já entrega pronto:
 *   save(), findById(), findAll(), deleteById(), existsById(), count()...
 *
 * Você só precisa declarar métodos adicionais seguindo a convenção de nomes
 * do Spring Data — ele gera a query automaticamente.
 *
 * Exemplos de convenção:
 *   findByNome(String nome)           → WHERE nome = ?
 *   findByNomeContaining(String texto) → WHERE nome LIKE %texto%
 *   existsByCpf(String cpf)           → SELECT EXISTS(WHERE cpf = ?)
 *
 * Conexão futura → Módulo 8 (JPA/JPQL): quando a convenção não basta,
 * usamos @Query com JPQL ou SQL nativo.
 */
@Repository
public interface PessoaRepository extends JpaRepository<Pessoa, Long> {

    // Verifica se já existe uma pessoa com esse CPF (usado na validação de duplicidade)
    boolean existsByCpf(String cpf);

    // Verifica duplicidade de CPF excluindo a própria pessoa (útil no update)
    boolean existsByCpfAndIdNot(String cpf, Long id);

    // Busca por nome ignorando maiúsculas/minúsculas (busca parcial)
    Page<Pessoa> findByNomeContainingIgnoreCase(String nome, Pageable pageable);

    // Busca exata por CPF
    Optional<Pessoa> findByCpf(String cpf);

    // Busca por cidade
    Page<Pessoa> findByCidadeIgnoreCase(String cidade, Pageable pageable);
}
