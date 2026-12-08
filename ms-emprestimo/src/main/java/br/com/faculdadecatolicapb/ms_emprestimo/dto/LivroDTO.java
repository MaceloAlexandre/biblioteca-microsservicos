package br.com.faculdadecatolicapb.ms_emprestimo.dto;

import java.util.UUID;

public record LivroDTO(
    UUID id,
    String titulo,
    boolean disponivel
) { }
