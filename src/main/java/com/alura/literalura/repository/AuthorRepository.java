package com.alura.literalura.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

import com.alura.literalura.model.Author;

@Repository
public interface AuthorRepository extends JpaRepository<Author, Long> {
    Optional<Author> findByNameIgnoreCase(String name);
    List<Author> findByBirthYearLessThanEqualAndDeathYearGreaterThan(Integer birthYear, Integer deathYear);
    List<Author> findByBirthYearLessThanEqualAndDeathYearIsNull(Integer birthYear);
    List<Author> findByBirthYearLessThanEqualAndDeathYearGreaterThanOrDeathYearIsNull(Integer birthYear, Integer deathYear);    
}
