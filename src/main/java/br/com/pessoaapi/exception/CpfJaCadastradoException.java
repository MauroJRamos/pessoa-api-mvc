package br.com.pessoaapi.exception;

public class CpfJaCadastradoException extends RuntimeException {

    public CpfJaCadastradoException(String cpf) {
        super("Já existe uma pessoa cadastrada com o CPF: " + cpf);
    }
}
