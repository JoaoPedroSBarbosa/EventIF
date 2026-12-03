package br.edu.eventif.exception;

public class EventoNaoEncontradoException extends RuntimeException {

    public EventoNaoEncontradoException(Long id) {
        super("Evento não encontrado: " + id);
    }
}
