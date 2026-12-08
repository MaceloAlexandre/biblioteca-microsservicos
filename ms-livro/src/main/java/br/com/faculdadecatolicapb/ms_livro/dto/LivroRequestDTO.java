package br.com.faculdadecatolicapb.ms_livro.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record LivroRequestDTO(
    @NotBlank(message = "O título é obrigatório.")
    @Size(max = 150, message = "O título pode ter no máximo 150 caracteres.")
    String titulo,

    @NotBlank(message = "O autor é obrigatório.")
    @Size(max = 100, message = "O autor pode ter no máximo 100 caracteres.")
    String autor,

    @NotNull(message = "O ano de publicação é obrigatório.")
    @Positive(message = "O ano de publicação deve ser maior que 0.")
    Integer anoPublicacao
) { }
