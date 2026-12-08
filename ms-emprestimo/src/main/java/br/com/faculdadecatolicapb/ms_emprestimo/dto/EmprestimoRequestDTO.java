package br.com.faculdadecatolicapb.ms_emprestimo.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record EmprestimoRequestDTO(
    @NotNull(message = "O livro é obrigatório.")
    UUID livroId,

    @NotBlank(message = "O nome do leitor é obrigatório.")
    @Size(max = 100, message = "O nome do leitor pode ter no máximo 100 caracteres.")
    String nomeLeitor,

    @NotNull(message = "A data de devolução é obrigatória.")
    @FutureOrPresent(message = "A data de devolução não pode estar no passado.")
    LocalDate dataDevolucao
) { }
