
package com.examly.springapp.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import com.examly.springapp.model.BookCategory;
import com.examly.springapp.service.BookCategoryService;

@RestController
@RequestMapping("/api/book-categories")
public class BookCategoryController {

    @Autowired
    private BookCategoryService service;

    @PostMapping
    public ResponseEntity<BookCategory> add(@RequestBody(required = false) BookCategory category) {
        if (category == null) return ResponseEntity.badRequest().build();
        return new ResponseEntity<>(service.addCategory(category), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<BookCategory>> getAll() {
        List<BookCategory> list = service.getAllCategories();
        if (list.isEmpty()) return ResponseEntity.noContent().build();
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable int id) {
        BookCategory cat = service.getCategoryById(id);
        if (cat == null)
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Book category not found");
        return ResponseEntity.ok(cat);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BookCategory> update(@PathVariable int id, @RequestBody BookCategory c) {
        return ResponseEntity.ok(service.updateCategory(id, c));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable int id) {}

    @GetMapping("/page/{page}/{size}")
    public Page<BookCategory> paginate(@PathVariable int page, @PathVariable int size) {
        return service.getCategoriesWithPagination(page, size);
    }
}

