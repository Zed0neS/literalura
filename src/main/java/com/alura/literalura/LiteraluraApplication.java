package com.alura.literalura;

import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.alura.literalura.model.Author;
import com.alura.literalura.model.Book;
import com.alura.literalura.repository.AuthorRepository;
import com.alura.literalura.repository.BookRepository;
import com.alura.literalura.service.GutendexService;

@SpringBootApplication
public class LiteraluraApplication implements CommandLineRunner {

	@Autowired
    private GutendexService gutendexService;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private AuthorRepository authorRepository;

    private Scanner scanner = new Scanner(System.in);
	
	public static void main(String[] args) {
		SpringApplication.run(LiteraluraApplication.class, args);
	}

    @Override
    public void run(String... args) throws Exception {
        int option = -1;

        while (option != 0) {
            System.out.println("\nEscolha o número da sua opção:");
            System.out.println("1 - Buscar livro pelo título");
            System.out.println("2 - Listar todos os livros registrados");
            System.out.println("3 - Listar todos os autores registrados");
            System.out.println("4 - Listar autores vivos em um determinado ano");
            System.out.println("5 - Listar livros por idioma");
            System.out.println("0 - Sair");

            try {
                option = scanner.nextInt();
                scanner.nextLine();
            } catch (InputMismatchException e) {
                System.out.println("Entrada inválida. Por favor, digite um número.");
                scanner.nextLine();
                option = -1;
                continue;
            }

            switch (option) {
                case 1:
                    System.out.print("Digite o título para buscar: ");
                    String title = scanner.nextLine().trim();
                    List<Book> books = gutendexService.searchAndSaveBooksByTitle(title);
                    if (books.isEmpty()) {
                        System.out.println("Nenhum livro encontrado ou já cadastrado.");
                    } else {
                        books.forEach(b -> {
                            System.out.println("----- Livro -----");
                            System.out.println("Título: " + b.getTitle());
                            System.out.println("Autor: " + b.getAuthor().getName());
                            System.out.println("Idioma: " + b.getLanguage());
                            System.out.println("Downloads: " + b.getDownloadCount());
                            System.out.println("----------------------");
                        });
                    }
                    break;

                case 2:
                    List<Book> allBooks = bookRepository.findAll();
                    if (allBooks.isEmpty()) {
                        System.out.println("Nenhum livro registrado.");
                        break;
                    }
                    allBooks.forEach(b -> {
                        System.out.println("----- Livro -----");
                        System.out.println("Título: " + b.getTitle());
                        System.out.println("Autor: " + b.getAuthor().getName());
                        System.out.println("Idioma: " + b.getLanguage());
                        System.out.println("Downloads: " + b.getDownloadCount());
                        System.out.println("----------------------");
                    });
                    break;

                case 3:
                    List<Author> authors = authorRepository.findAll();
                    if (authors.isEmpty()) {
                        System.out.println("Nenhum autor registrado.");
                        break;
                    }
                    authors.forEach(a -> {
                        System.out.println("----- Autor -----");
                        System.out.println("Nome: " + a.getName());
                        System.out.println("Ano de nascimento: " + (a.getBirthYear() != null ? a.getBirthYear() : "Desconhecido"));
                        System.out.println("Ano de falecimento: " + (a.getDeathYear() != null ? a.getDeathYear() : "Vivo"));
                        System.out.println("Livros: " + a.getBooks().stream().map(Book::getTitle).toList());
                        System.out.println("----------------------");
                    });
                    break;

                case 4:
                    System.out.print("Digite o ano para verificar autores vivos: ");
                    int year = scanner.nextInt();
                    scanner.nextLine();

                    List<Author> aliveAuthors = authorRepository
                        .findByBirthYearLessThanEqualAndDeathYearGreaterThanOrDeathYearIsNull(year, year);

                    if (aliveAuthors.isEmpty()) {
                        System.out.println("Nenhum autor vivo encontrado para o ano " + year);
                    } else {
                        aliveAuthors.forEach(a -> {
                            System.out.println("----- Autor -----");
                            System.out.println("Nome: " + a.getName());
                            System.out.println("Ano de nascimento: " + a.getBirthYear());
                            System.out.println("Ano de falecimento: " + (a.getDeathYear() != null ? a.getDeathYear() : "Vivo"));
                            System.out.println("Livros: " + a.getBooks().stream().map(Book::getTitle).toList());
                            System.out.println("----------------------");
                        });
                    }
                    break;

                case 5:
                    System.out.println("Escolha o idioma: es - espanhol; en - inglês; fr - francês; pt - português");
                    String lang = scanner.nextLine().trim().toLowerCase();

                    List<Book> booksByLang = bookRepository.findByLanguage(lang);
                    if (booksByLang.isEmpty()) {
                        System.out.println("Nenhum livro registrado no idioma: " + lang);
                    } else {
                        booksByLang.forEach(b -> {
                            System.out.println("----- Livro -----");
                            System.out.println("Título: " + b.getTitle());
                            System.out.println("Autor: " + b.getAuthor().getName());
                            System.out.println("Idioma: " + b.getLanguage());
                            System.out.println("Downloads: " + b.getDownloadCount());
                            System.out.println("----------------------");
                        });
                    }
                    break;

                case 0:
                    System.out.println("Saindo...");
                    break;

                default:
                    System.out.println("Opção inválida.");
            }
        }

        scanner.close();
    }
}
