package br.com.faculdadecatolicapb.ms_emprestimo.service;

import br.com.faculdadecatolicapb.ms_emprestimo.client.LivroClient;
import br.com.faculdadecatolicapb.ms_emprestimo.domain.Emprestimo;
import br.com.faculdadecatolicapb.ms_emprestimo.dto.EmprestimoRequestDTO;
import br.com.faculdadecatolicapb.ms_emprestimo.dto.EmprestimoResponseDTO;
import br.com.faculdadecatolicapb.ms_emprestimo.dto.LivroDTO;
import br.com.faculdadecatolicapb.ms_emprestimo.exceptions.LivroIndisponivelException;
import br.com.faculdadecatolicapb.ms_emprestimo.exceptions.ResourceNotFoundException;
import br.com.faculdadecatolicapb.ms_emprestimo.mapper.EmprestimoMapper;
import br.com.faculdadecatolicapb.ms_emprestimo.repository.EmprestimoRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmprestimoService {
    private final EmprestimoRepository emprestimoRepository;
    private final EmprestimoMapper emprestimoMapper;
    private final LivroClient livroClient;

    public List<EmprestimoResponseDTO> buscarTodos() {
        return emprestimoRepository.findAll()
                .stream()
                .map(emprestimoMapper::toDTO)
                .toList();
    }

    public EmprestimoResponseDTO buscarPorId(UUID id) {
        return emprestimoMapper.toDTO(buscarEmprestimo(id));
    }

    @Transactional
    public EmprestimoResponseDTO cadastrar(EmprestimoRequestDTO dto) {
        verificarDisponibilidade(dto.livroId());

        Emprestimo emprestimo = emprestimoMapper.toEntity(dto);
        emprestimo.setDataEmprestimo(LocalDate.now());
        emprestimo = emprestimoRepository.save(emprestimo);

        livroClient.alterarDisponibilidade(dto.livroId(), false);
        return emprestimoMapper.toDTO(emprestimo);
    }

    @Transactional
    public EmprestimoResponseDTO editar(UUID id, EmprestimoRequestDTO dto) {
        Emprestimo emprestimo = buscarEmprestimo(id);
        UUID livroAnterior = emprestimo.getLivroId();
        boolean trocouDeLivro = !livroAnterior.equals(dto.livroId());

        if (trocouDeLivro) {
            verificarDisponibilidade(dto.livroId());
        } else {
            buscarLivro(dto.livroId());
        }

        emprestimo.setLivroId(dto.livroId());
        emprestimo.setNomeLeitor(dto.nomeLeitor());
        emprestimo.setDataDevolucao(dto.dataDevolucao());
        emprestimo = emprestimoRepository.save(emprestimo);

        if (trocouDeLivro) {
            livroClient.alterarDisponibilidade(livroAnterior, true);
            livroClient.alterarDisponibilidade(dto.livroId(), false);
        }
        return emprestimoMapper.toDTO(emprestimo);
    }

    @Transactional
    public void deletar(UUID id) {
        Emprestimo emprestimo = buscarEmprestimo(id);
        emprestimoRepository.delete(emprestimo);
        livroClient.alterarDisponibilidade(emprestimo.getLivroId(), true);
    }

    private void verificarDisponibilidade(UUID livroId) {
        LivroDTO livro = buscarLivro(livroId);
        if (!livro.disponivel()) {
            throw new LivroIndisponivelException(livro.titulo());
        }
    }

    private LivroDTO buscarLivro(UUID livroId) {
        try {
            return livroClient.buscarPorId(livroId);
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Livro não encontrado.");
        }
    }

    private Emprestimo buscarEmprestimo(UUID id) {
        return emprestimoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Empréstimo não encontrado."));
    }
}
