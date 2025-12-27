
package com.examly.springapp.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import com.examly.springapp.model.BookCategory;
import com.examly.springapp.repository.BookCategoryRepo;

@Service
public class BookCategoryServiceImpl implements BookCategoryService {

    @Autowired
    private BookCategoryRepo repo;

    public BookCategory addCategory(BookCategory category) {
        return repo.save(category);
    }

    public List<BookCategory> getAllCategories() {
        return repo.findAll();
    }

    public BookCategory getCategoryById(int id) {
        return repo.findById(id).orElse(null);
    }

    public BookCategory updateCategory(int id, BookCategory category) {
        BookCategory existing = repo.findById(id).orElse(null);
        if (existing != null) {
            existing.setCategoryName(category.getCategoryName());
            return repo.save(existing);
        }
        return null;
    }

    public Page<BookCategory> getCategoriesWithPagination(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("categoryId"));
        return repo.findAll(pageable);
    }
}

