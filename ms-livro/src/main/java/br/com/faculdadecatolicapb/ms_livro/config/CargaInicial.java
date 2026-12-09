package br.com.faculdadecatolicapb.ms_livro.config;

import br.com.faculdadecatolicapb.ms_livro.domain.Livro;
import br.com.faculdadecatolicapb.ms_livro.repository.LivroRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class CargaInicial {

    @Bean
    CommandLineRunner popularAcervo(LivroRepository repository) {
        return args -> {
            if (repository.count() > 0) return;
            repository.saveAll(List.of(
                livro("Dom Casmurro", "Machado de Assis", 1899),
                livro("Memórias Póstumas de Brás Cubas", "Machado de Assis", 1881),
                livro("O Pequeno Príncipe", "Antoine de Saint-Exupéry", 1943),
                livro("O Castelo Animado", "Diana Wynne Jones", 1986),
                livro("Vidas Secas", "Graciliano Ramos", 1938),
                livro("O Hobbit", "J. R. R. Tolkien", 1937),
                livro("A Sociedade do Anel", "J. R. R. Tolkien", 1954),
                livro("As Duas Torres", "J. R. R. Tolkien", 1954),
                livro("O Retorno do Rei", "J. R. R. Tolkien", 1955),
                livro("O Silmarillion", "J. R. R. Tolkien", 1977),
                livro("Cem Anos de Solidão", "Gabriel García Márquez", 1967),
                livro("A Hora da Estrela", "Clarice Lispector", 1977),
                livro("O Serviço de Entregas da Kiki", "Eiko Kadono", 1985),
                livro("Capitães da Areia", "Jorge Amado", 1937),
                livro("1984", "George Orwell", 1949),
                livro("Grande Sertão: Veredas", "João Guimarães Rosa", 1956),
                livro("Ensaio sobre a Cegueira", "José Saramago", 1995),
                livro("Código Limpo", "Robert C. Martin", 2008),
                livro("O Codificador Limpo", "Robert C. Martin", 2011),
                livro("Arquitetura Limpa", "Robert C. Martin", 2017),
                livro("O Programador Pragmático", "Andrew Hunt e David Thomas", 1999),
                livro("Engenharia de IA", "Chip Huyen", 2025),
                livro("Competente o Suficiente", "Fabio Akita", 2026),
                livro("Refatoração", "Martin Fowler", 1999),
                livro("Padrões de Projeto", "Erich Gamma et al.", 1994),
                livro("Domain-Driven Design", "Eric Evans", 2003),
                livro("TDD: Desenvolvimento Guiado por Testes", "Kent Beck", 2002),
                livro("Trabalho Eficaz com Código Legado", "Michael Feathers", 2004),
                livro("Criando Microsserviços", "Sam Newman", 2015),
                livro("Designing Data-Intensive Applications", "Martin Kleppmann", 2017),
                livro("Fundamentos da Arquitetura de Software", "Mark Richards e Neal Ford", 2020),
                livro("Entendendo Algoritmos", "Aditya Bhargava", 2016),
                livro("Algoritmos: Teoria e Prática", "Thomas H. Cormen et al.", 1990),
                livro("O Mítico Homem-Mês", "Frederick P. Brooks Jr.", 1975),
                livro("Engenharia de Software Moderna", "Marco Tulio Valente", 2020),
                livro("O Programador Burro", "Macelo Alexandre Bezerra Viana", 2026),
                livro("Como derreter seu cérebro com IA", "Magnus Carlsen", 2026)
            ));
        };
    }

    private Livro livro(String titulo, String autor, int ano) {
        return new Livro(null, titulo, autor, ano, true);
    }
}
