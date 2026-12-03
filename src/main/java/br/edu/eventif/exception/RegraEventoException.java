package br.edu.eventif.exception;

public class RegraEventoException extends RuntimeException {

    private final String campo;

    public RegraEventoException(String campo, String mensagem) {
        super(mensagem);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
