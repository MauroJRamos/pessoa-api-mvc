package br.com.pessoaapi.service;

import br.com.pessoaapi.dto.PageResponse;
import br.com.pessoaapi.dto.PessoaDTO;
import br.com.pessoaapi.exception.CpfJaCadastradoException;
import br.com.pessoaapi.exception.PessoaNaoEncontradaException;
import br.com.pessoaapi.model.Pessoa;
import br.com.pessoaapi.repository.PessoaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

/**
 * SERVICE — camada de negócio.
 *
 * É aqui que ficam as regras: validações de negócio, orquestração,
 * conversão entre DTO e Model.
 *
 * O Controller não deve conhecer o Model diretamente.
 * O Repository não deve conhecer os DTOs.
 * O Service é o intermediário que conhece os dois.
 *
 * @Service      → registra como bean gerenciado pelo Spring
 * @Transactional → garante que operações de escrita sejam atômicas
 * @Slf4j        → injeta o logger automaticamente via Lombok
 * @RequiredArgsConstructor → gera construtor com os campos final (injeção de dependência)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PessoaService {

    private final PessoaRepository pessoaRepository;

    /**
     * Cria uma nova pessoa.
     * Valida CPF duplicado antes de persistir.
     */
    @Transactional
    public PessoaDTO.Response criar(PessoaDTO.Request request) {
        log.debug("Criando pessoa com CPF: {}", request.getCpf());

        // Regra de negócio: CPF deve ser único no sistema
        if (pessoaRepository.existsByCpf(request.getCpf())) {
            throw new CpfJaCadastradoException(request.getCpf());
        }

        Pessoa pessoa = toModel(request);
        Pessoa salva = pessoaRepository.save(pessoa);

        log.info("Pessoa criada com sucesso. ID: {}", salva.getId());
        return toResponse(salva);
    }

    /**
     * Busca uma pessoa pelo ID.
     * Lança exceção (404) se não encontrar.
     */
    @Transactional(readOnly = true)
    public PessoaDTO.Response buscarPorId(Long id) {
        log.debug("Buscando pessoa com ID: {}", id);

        Pessoa pessoa = pessoaRepository.findById(id)
                .orElseThrow(() -> new PessoaNaoEncontradaException(id));

        return toResponse(pessoa);
    }


    @Transactional(readOnly = true)
    public PageResponse<PessoaDTO.Response> listar(
            int pagina, int tamanho, String ordenarPor, String direcao,
            String nome, String cidade) {

        Sort.Direction dir = "desc".equalsIgnoreCase(direcao)
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(pagina, tamanho, Sort.by(dir, ordenarPor));

        Page<Pessoa> page;

        if (nome != null && !nome.isBlank()) {
            page = pessoaRepository.findByNomeContainingIgnoreCase(nome, pageable);
        } else if (cidade != null && !cidade.isBlank()) {
            page = pessoaRepository.findByCidadeIgnoreCase(cidade, pageable);
        } else {
            page = pessoaRepository.findAll(pageable);
        }

        return PageResponse.de(page.map(this::toResponse));
    }

    /**
     * Atualiza os dados de uma pessoa existente.
     * Valida que o novo CPF não pertence a outra pessoa.
     */
    @Transactional
    public PessoaDTO.Response atualizar(Long id, PessoaDTO.Request request) {
        log.debug("Atualizando pessoa com ID: {}", id);

        Pessoa pessoa = pessoaRepository.findById(id)
                .orElseThrow(() -> new PessoaNaoEncontradaException(id));

        // Verifica duplicidade de CPF excluindo a própria pessoa
        if (pessoaRepository.existsByCpfAndIdNot(request.getCpf(), id)) {
            throw new CpfJaCadastradoException(request.getCpf());
        }

        // Atualiza os campos
        atualizarCampos(pessoa, request);
        Pessoa atualizada = pessoaRepository.save(pessoa);

        log.info("Pessoa atualizada com sucesso. ID: {}", atualizada.getId());
        return toResponse(atualizada);
    }

    /**
     * Remove uma pessoa pelo ID.
     */
    @Transactional
    public void deletar(Long id) {
        log.debug("Deletando pessoa com ID: {}", id);

        if (!pessoaRepository.existsById(id)) {
            throw new PessoaNaoEncontradaException(id);
        }

        pessoaRepository.deleteById(id);
        log.info("Pessoa deletada com sucesso. ID: {}", id);
    }

    // -------------------------------------------------------------------------
    // Métodos privados de conversão (manual — sem biblioteca de mapper por ora)
    // Futuramente: extraímos para uma classe PessoaMapper ou usamos MapStruct
    // -------------------------------------------------------------------------

    /**
     * Converte Request DTO → Model (entidade JPA)
     */
    private Pessoa toModel(PessoaDTO.Request request) {
        return Pessoa.builder()
                .nome(request.getNome())
                .cpf(request.getCpf())
                .email(request.getEmail())
                .telefone(request.getTelefone())
                .dataNascimento(request.getDataNascimento())
                .logradouro(request.getLogradouro())
                .numero(request.getNumero())
                .bairro(request.getBairro())
                .cidade(request.getCidade())
                .estado(request.getEstado())
                .cep(request.getCep())
                .build();
    }

    /**
     * Converte Model → Response DTO
     */
    private PessoaDTO.Response toResponse(Pessoa pessoa) {
        return PessoaDTO.Response.builder()
                .id(pessoa.getId())
                .nome(pessoa.getNome())
                .cpf(pessoa.getCpf())
                .email(pessoa.getEmail())
                .telefone(pessoa.getTelefone())
                .dataNascimento(pessoa.getDataNascimento())
                .logradouro(pessoa.getLogradouro())
                .numero(pessoa.getNumero())
                .bairro(pessoa.getBairro())
                .cidade(pessoa.getCidade())
                .estado(pessoa.getEstado())
                .cep(pessoa.getCep())
                .criadoEm(pessoa.getCriadoEm())
                .atualizadoEm(pessoa.getAtualizadoEm())
                .build();
    }

    /**
     * Atualiza os campos da entidade existente com os dados do request.
     * Não cria uma nova instância — modifica a que o JPA já está rastreando.
     */
    private void atualizarCampos(Pessoa pessoa, PessoaDTO.Request request) {
        pessoa.setNome(request.getNome());
        pessoa.setCpf(request.getCpf());
        pessoa.setEmail(request.getEmail());
        pessoa.setTelefone(request.getTelefone());
        pessoa.setDataNascimento(request.getDataNascimento());
        pessoa.setLogradouro(request.getLogradouro());
        pessoa.setNumero(request.getNumero());
        pessoa.setBairro(request.getBairro());
        pessoa.setCidade(request.getCidade());
        pessoa.setEstado(request.getEstado());
        pessoa.setCep(request.getCep());
    }
}
