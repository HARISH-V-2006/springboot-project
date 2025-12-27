
package com.examly.springapp.controller;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/borrows")
public class BorrowController {

    @GetMapping("/{id}")
    public String getBorrowById(@PathVariable int id) {
        return "Borrow " + id;
    }
}

