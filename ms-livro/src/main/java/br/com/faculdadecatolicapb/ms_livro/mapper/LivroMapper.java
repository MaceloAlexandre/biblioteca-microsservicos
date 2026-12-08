package br.com.faculdadecatolicapb.ms_livro.mapper;

import br.com.faculdadecatolicapb.ms_livro.domain.Livro;
import br.com.faculdadecatolicapb.ms_livro.dto.LivroRequestDTO;
import br.com.faculdadecatolicapb.ms_livro.dto.LivroResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface LivroMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "disponivel", ignore = true)
    Livro toEntity(LivroRequestDTO dto);

    LivroResponseDTO toDTO(Livro entity);
}
