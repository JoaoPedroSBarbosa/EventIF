package br.edu.eventif.exception;

public class EmailJaCadastradoException extends RuntimeException {

    public EmailJaCadastradoException() {
        super("E-mail já cadastrado");
    }

    public EmailJaCadastradoException(Throwable cause) {
        super("E-mail já cadastrado", cause);
    }
}
