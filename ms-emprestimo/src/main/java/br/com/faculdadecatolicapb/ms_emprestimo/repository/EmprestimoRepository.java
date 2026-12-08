package br.com.faculdadecatolicapb.ms_emprestimo.repository;

import br.com.faculdadecatolicapb.ms_emprestimo.domain.Emprestimo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, UUID> {
}
