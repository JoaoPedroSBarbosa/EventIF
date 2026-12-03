package br.edu.eventif.exception;

public class AcessoNegadoEventoException extends RuntimeException {
    public AcessoNegadoEventoException(Long id) { super("Acesso negado ao evento: " + id); }
}
