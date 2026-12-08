package br.com.faculdadecatolicapb.ms_livro.repository;

import br.com.faculdadecatolicapb.ms_livro.domain.Livro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface LivroRepository extends JpaRepository<Livro, UUID> {
}
