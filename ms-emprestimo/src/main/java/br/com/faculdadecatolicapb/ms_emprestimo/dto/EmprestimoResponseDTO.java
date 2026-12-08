package br.com.faculdadecatolicapb.ms_emprestimo.dto;

import java.time.LocalDate;
import java.util.UUID;

public record EmprestimoResponseDTO(
    UUID id,
    UUID livroId,
    String nomeLeitor,
    LocalDate dataEmprestimo,
    LocalDate dataDevolucao
) { }
