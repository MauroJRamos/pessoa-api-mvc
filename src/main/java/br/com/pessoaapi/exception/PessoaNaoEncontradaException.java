package br.com.pessoaapi.exception;

/**
 * EXCEÇÕES DE NEGÓCIO — erros que têm significado no contexto da aplicação.
 *
 * Usamos RuntimeException (unchecked) para não poluir as assinaturas dos métodos
 * com "throws" em toda a cadeia de chamadas.
 *
 * Cada exceção representa uma situação de negócio específica:
 *   - PessoaNaoEncontradaException → 404
 *   - CpfJaCadastradoException     → 409 Conflict
 *
 * O GlobalExceptionHandler vai interceptar essas exceções e converter
 * para respostas HTTP adequadas — sem precisar de try/catch nos controllers.
 *
 * Conexão → Módulo 5 (Exceções): hierarquia, checked vs unchecked,
 * onde lançar e onde capturar.
 */
public class PessoaNaoEncontradaException extends RuntimeException {

    public PessoaNaoEncontradaException(Long id) {
        super("Pessoa não encontrada com ID: " + id);
    }

    public PessoaNaoEncontradaException(String cpf) {
        super("Pessoa não encontrada com CPF: " + cpf);
    }
}
