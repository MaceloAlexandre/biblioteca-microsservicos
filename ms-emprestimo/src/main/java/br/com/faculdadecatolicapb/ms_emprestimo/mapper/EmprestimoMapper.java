package br.com.faculdadecatolicapb.ms_emprestimo.mapper;

import br.com.faculdadecatolicapb.ms_emprestimo.domain.Emprestimo;
import br.com.faculdadecatolicapb.ms_emprestimo.dto.EmprestimoRequestDTO;
import br.com.faculdadecatolicapb.ms_emprestimo.dto.EmprestimoResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EmprestimoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dataEmprestimo", ignore = true)
    Emprestimo toEntity(EmprestimoRequestDTO dto);

    EmprestimoResponseDTO toDTO(Emprestimo entity);
}
