
package com.examly.springapp.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import com.examly.springapp.model.Book;
import com.examly.springapp.service.BookService;

@RestController
@RequestMapping("/api/books")
public class BookController {

    @Autowired
    private BookService service;

    @PostMapping
    public ResponseEntity<Book> add(@RequestBody Book book) {
        Book saved = service.addBook(book);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Book>> getAll() {
        return ResponseEntity.ok(service.getAllBooks());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Book> getById(@PathVariable int id) {
        return ResponseEntity.ok(service.getBookById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Book> update(@PathVariable int id, @RequestBody Book book) {
        return ResponseEntity.ok(service.updateBook(id, book));
    }

    @GetMapping("/category/{name}")
    public ResponseEntity<List<Book>> byCategory(@PathVariable String name) {
        return ResponseEntity.ok(service.getBooksByCategoryName(name));
    }

    @GetMapping("/title/{title}")
    public ResponseEntity<?> byTitle(@PathVariable String title) {
        List<Book> books = service.getBooksByTitle(title);
        if (books.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("No book found with title: " + title);
        }
        return ResponseEntity.ok(books);
    }
}

