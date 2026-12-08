package br.com.faculdadecatolicapb.ms_livro.dto;

import java.util.UUID;

public record LivroResponseDTO(
    UUID id,
    String titulo,
    String autor,
    Integer anoPublicacao,
    boolean disponivel
) { }
