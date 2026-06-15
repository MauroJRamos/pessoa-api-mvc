package br.com.pessoaapi.service;

import br.com.pessoaapi.dto.PessoaDTO;
import br.com.pessoaapi.exception.CpfJaCadastradoException;
import br.com.pessoaapi.exception.PessoaNaoEncontradaException;
import br.com.pessoaapi.model.Pessoa;
import br.com.pessoaapi.repository.PessoaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Testes unitarios do PessoaService.
 *
 * @ExtendWith(MockitoExtension.class) — inicializa os mocks sem subir o Spring.
 * @Mock — cria um mock do repository (nao bate no banco).
 * @InjectMocks — cria o Service injetando os mocks automaticamente.
 *
 * Estrutura com @Nested organiza os testes por metodo testado —
 * facil de encontrar e leitura limpa no relatorio do JUnit.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PessoaService")
class PessoaServiceTest {

    @Mock
    private PessoaRepository pessoaRepository;

    @InjectMocks
    private PessoaService pessoaService;

    private PessoaDTO.Request requestValido;
    private Pessoa pessoaSalva;

    @BeforeEach
    void setUp() {
        requestValido = PessoaDTO.Request.builder()
                .nome("Joao da Silva")
                .cpf("12345678901")
                .email("joao@email.com")
                .telefone("47991234567")
                .dataNascimento(LocalDate.of(1990, 5, 15))
                .cidade("Blumenau")
                .estado("SC")
                .build();

        pessoaSalva = Pessoa.builder()
                .id(1L)
                .nome("Joao da Silva")
                .cpf("12345678901")
                .email("joao@email.com")
                .telefone("47991234567")
                .dataNascimento(LocalDate.of(1990, 5, 15))
                .cidade("Blumenau")
                .estado("SC")
                .criadoEm(LocalDateTime.now())
                .atualizadoEm(LocalDateTime.now())
                .build();
    }

    @Nested
    @DisplayName("criar()")
    class Criar {

        @Test
        @DisplayName("deve criar pessoa quando CPF nao existe")
        void deveCriarPessoaQuandoCpfNaoExiste() {
            when(pessoaRepository.existsByCpf("12345678901")).thenReturn(false);
            when(pessoaRepository.save(any(Pessoa.class))).thenReturn(pessoaSalva);

            PessoaDTO.Response response = pessoaService.criar(requestValido);

            assertThat(response.getId()).isEqualTo(1L);
            assertThat(response.getNome()).isEqualTo("Joao da Silva");
            assertThat(response.getCpf()).isEqualTo("12345678901");
            verify(pessoaRepository).save(any(Pessoa.class));
        }

        @Test
        @DisplayName("deve lancar CpfJaCadastradoException quando CPF ja existe")
        void deveLancarExcecaoQuandoCpfJaExiste() {
            when(pessoaRepository.existsByCpf("12345678901")).thenReturn(true);

            assertThatThrownBy(() -> pessoaService.criar(requestValido))
                    .isInstanceOf(CpfJaCadastradoException.class)
                    .hasMessageContaining("12345678901");

            verify(pessoaRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("buscarPorId()")
    class BuscarPorId {

        @Test
        @DisplayName("deve retornar pessoa quando ID existe")
        void deveRetornarPessoaQuandoIdExiste() {
            when(pessoaRepository.findById(1L)).thenReturn(Optional.of(pessoaSalva));

            PessoaDTO.Response response = pessoaService.buscarPorId(1L);

            assertThat(response.getId()).isEqualTo(1L);
            assertThat(response.getEmail()).isEqualTo("joao@email.com");
        }

        @Test
        @DisplayName("deve lancar PessoaNaoEncontradaException quando ID nao existe")
        void deveLancarExcecaoQuandoIdNaoExiste() {
            when(pessoaRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> pessoaService.buscarPorId(99L))
                    .isInstanceOf(PessoaNaoEncontradaException.class)
                    .hasMessageContaining("99");
        }
    }

    @Nested
    @DisplayName("listar()")
    class Listar {

        @Test
        @DisplayName("deve retornar pagina de pessoas")
        void deveRetornarPaginaDePessoas() {
            var page = new PageImpl<>(List.of(pessoaSalva));
            when(pessoaRepository.findAll(any(Pageable.class))).thenReturn(page);

            var result = pessoaService.listar(0, 10, "nome", "asc", null, null);

            assertThat(result.getTotalElementos()).isEqualTo(1);
            assertThat(result.getConteudo()).hasSize(1);
            assertThat(result.getConteudo().get(0).getNome()).isEqualTo("Joao da Silva");
        }

        @Test
        @DisplayName("deve filtrar por nome quando parametro nome e informado")
        void deveFiltrarPorNome() {
            var page = new PageImpl<>(List.of(pessoaSalva));
            when(pessoaRepository.findByNomeContainingIgnoreCase(eq("joao"), any(Pageable.class)))
                    .thenReturn(page);

            var result = pessoaService.listar(0, 10, "nome", "asc", "joao", null);

            assertThat(result.getConteudo()).hasSize(1);
            verify(pessoaRepository).findByNomeContainingIgnoreCase(eq("joao"), any(Pageable.class));
            verify(pessoaRepository, never()).findAll(any(Pageable.class));
        }
    }

    @Nested
    @DisplayName("deletar()")
    class Deletar {

        @Test
        @DisplayName("deve deletar pessoa quando ID existe")
        void deveDeletarQuandoIdExiste() {
            when(pessoaRepository.existsById(1L)).thenReturn(true);

            pessoaService.deletar(1L);

            verify(pessoaRepository).deleteById(1L);
        }

        @Test
        @DisplayName("deve lancar excecao ao deletar ID inexistente")
        void deveLancarExcecaoAoDeletarIdInexistente() {
            when(pessoaRepository.existsById(99L)).thenReturn(false);

            assertThatThrownBy(() -> pessoaService.deletar(99L))
                    .isInstanceOf(PessoaNaoEncontradaException.class);

            verify(pessoaRepository, never()).deleteById(any());
        }
    }
}
