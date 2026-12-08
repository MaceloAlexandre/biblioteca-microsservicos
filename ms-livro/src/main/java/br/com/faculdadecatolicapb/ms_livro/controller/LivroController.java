package br.com.faculdadecatolicapb.ms_livro.controller;

import br.com.faculdadecatolicapb.ms_livro.dto.LivroRequestDTO;
import br.com.faculdadecatolicapb.ms_livro.dto.LivroResponseDTO;
import br.com.faculdadecatolicapb.ms_livro.service.LivroService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/livros")
@RequiredArgsConstructor
public class LivroController {
    private final LivroService livroService;

    @GetMapping
    public ResponseEntity<List<LivroResponseDTO>> buscarTodos() {
        return ResponseEntity.ok(livroService.buscarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<LivroResponseDTO> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(livroService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<LivroResponseDTO> cadastrar(@Valid @RequestBody LivroRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(livroService.cadastrar(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<LivroResponseDTO> editar(@PathVariable UUID id, @Valid @RequestBody LivroRequestDTO dto) {
        return ResponseEntity.ok(livroService.editar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable UUID id) {
        livroService.deletar(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/disponibilidade")
    public ResponseEntity<LivroResponseDTO> alterarDisponibilidade(@PathVariable UUID id, @RequestParam boolean disponivel) {
        return ResponseEntity.ok(livroService.alterarDisponibilidade(id, disponivel));
    }
}
