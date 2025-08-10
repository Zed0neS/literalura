package com.alura.literalura.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.alura.literalura.model.Author;
import com.alura.literalura.model.Book;
import com.alura.literalura.repository.AuthorRepository;
import com.alura.literalura.repository.BookRepository;

import com.fasterxml.jackson.databind.JsonNode;

@Service
public class GutendexService {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private BookRepository bookRepository;

    private final String API_URL = "https://gutendex.com/books/?search=";

    public List<Book> searchAndSaveBooksByTitle(String title) {
        String searchTerm = title.replace(" ", "+");
        String url = API_URL + searchTerm;

        ResponseEntity<JsonNode> response = restTemplate.getForEntity(url, JsonNode.class);

        JsonNode root = response.getBody();

        if (root == null || !root.has("results")) return Collections.emptyList();

        List<Book> booksSaved = new ArrayList<>();

        for (JsonNode bookNode : root.get("results")) {
            Long bookId = bookNode.get("id").asLong();
            if (bookRepository.existsById(bookId)) continue;

            String bookTitle = bookNode.get("title").asText();

            if (!bookTitle.trim().equalsIgnoreCase(title.trim())) {
                continue;
            }

            String language = bookNode.get("languages").get(0).asText();
            int downloadCount = bookNode.get("download_count").asInt();

            JsonNode authorsNode = bookNode.get("authors");
            if (authorsNode == null || authorsNode.size() == 0) continue;

            JsonNode firstAuthorNode = authorsNode.get(0);
            String authorName = firstAuthorNode.get("name").asText();
            Integer birthYear = firstAuthorNode.has("birth_year") && !firstAuthorNode.get("birth_year").isNull()
                    ? firstAuthorNode.get("birth_year").asInt() : null;
            Integer deathYear = firstAuthorNode.has("death_year") && !firstAuthorNode.get("death_year").isNull()
                    ? firstAuthorNode.get("death_year").asInt() : null;

            Optional<Author> authorOpt = authorRepository.findByNameIgnoreCase(authorName);

            Author author = authorOpt.orElseGet(() -> {
                Author newAuthor = new Author();
                newAuthor.setName(authorName);
                newAuthor.setBirthYear(birthYear);
                newAuthor.setDeathYear(deathYear);
                return authorRepository.save(newAuthor);
            });

            Book book = new Book();
            book.setId(bookId);
            book.setTitle(bookTitle);
            book.setLanguage(language);
            book.setDownloadCount(downloadCount);
            book.setAuthor(author);

            bookRepository.save(book);
            booksSaved.add(book);
        }

        return booksSaved;
    }
}


