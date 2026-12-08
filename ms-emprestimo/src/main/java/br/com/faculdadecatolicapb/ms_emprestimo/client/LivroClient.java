package br.com.faculdadecatolicapb.ms_emprestimo.client;

import br.com.faculdadecatolicapb.ms_emprestimo.dto.LivroDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.UUID;

@FeignClient(name = "ms-livro", url = "${ms-livro.url}", path = "/api/livros")
public interface LivroClient {

    @GetMapping("/{id}")
    LivroDTO buscarPorId(@PathVariable UUID id);

    @PutMapping("/{id}/disponibilidade")
    LivroDTO alterarDisponibilidade(@PathVariable UUID id, @RequestParam boolean disponivel);
}
