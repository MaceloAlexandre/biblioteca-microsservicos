package br.com.faculdadecatolicapb.ms_livro.service;

import br.com.faculdadecatolicapb.ms_livro.domain.Livro;
import br.com.faculdadecatolicapb.ms_livro.dto.LivroRequestDTO;
import br.com.faculdadecatolicapb.ms_livro.dto.LivroResponseDTO;
import br.com.faculdadecatolicapb.ms_livro.exceptions.BusinessException;
import br.com.faculdadecatolicapb.ms_livro.exceptions.ResourceNotFoundException;
import br.com.faculdadecatolicapb.ms_livro.mapper.LivroMapper;
import br.com.faculdadecatolicapb.ms_livro.repository.LivroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LivroService {
    private final LivroRepository livroRepository;
    private final LivroMapper livroMapper;

    public List<LivroResponseDTO> buscarTodos() {
        return livroRepository.findAll()
                .stream()
                .map(livroMapper::toDTO)
                .toList();
    }

    public LivroResponseDTO buscarPorId(UUID id) {
        return livroMapper.toDTO(buscarLivro(id));
    }

    @Transactional
    public LivroResponseDTO cadastrar(LivroRequestDTO dto) {
        Livro livro = livroRepository.save(livroMapper.toEntity(dto));
        return livroMapper.toDTO(livro);
    }

    @Transactional
    public LivroResponseDTO editar(UUID id, LivroRequestDTO dto) {
        Livro livro = buscarLivro(id);
        livro.setTitulo(dto.titulo());
        livro.setAutor(dto.autor());
        livro.setAnoPublicacao(dto.anoPublicacao());
        return livroMapper.toDTO(livroRepository.save(livro));
    }

    @Transactional
    public void deletar(UUID id) {
        Livro livro = buscarLivro(id);
        if (!livro.isDisponivel()) {
            throw new BusinessException("Não é possível excluir um livro que está emprestado.");
        }
        livroRepository.delete(livro);
    }

    @Transactional
    public LivroResponseDTO alterarDisponibilidade(UUID id, boolean disponivel) {
        Livro livro = buscarLivro(id);
        livro.setDisponivel(disponivel);
        return livroMapper.toDTO(livroRepository.save(livro));
    }

    private Livro buscarLivro(UUID id) {
        return livroRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Livro não encontrado."));
    }
}
