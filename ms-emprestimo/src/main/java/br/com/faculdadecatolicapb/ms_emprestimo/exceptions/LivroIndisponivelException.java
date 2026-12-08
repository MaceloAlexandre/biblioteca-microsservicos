package br.com.faculdadecatolicapb.ms_emprestimo.exceptions;

public class LivroIndisponivelException extends RuntimeException {
    public LivroIndisponivelException(String titulo) {
        super("O livro \"" + titulo + "\" já está emprestado.");
    }
}
