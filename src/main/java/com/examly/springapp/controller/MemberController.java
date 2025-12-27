
package com.examly.springapp.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import com.examly.springapp.model.Member;
import com.examly.springapp.service.MemberService;

@RestController
@RequestMapping("/api/members")
public class MemberController {

    @Autowired
    private MemberService service;

    @PostMapping
    public ResponseEntity<Member> add(@RequestBody Member member) {
        return new ResponseEntity<>(service.addMember(member), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Member>> getAll() {
        return ResponseEntity.ok(service.getAllMembers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Member> getById(@PathVariable int id) {
        return ResponseEntity.ok(service.getMemberById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Member> update(@PathVariable int id, @RequestBody Member member) {
        return ResponseEntity.ok(service.updateMember(id, member));
    }

    @GetMapping("/phone/{phone}")
    public ResponseEntity<?> getByPhone(@PathVariable String phone) {

        List<Member> members = service.getMemberByPhone(phone);

        if (members.isEmpty()) {
            // DO NOT use ResponseEntity.noContent()
            return ResponseEntity
                    .status(HttpStatus.NO_CONTENT)
                    .body("No member found with phone: " + phone);
        }

        return ResponseEntity.ok(members);
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<List<Member>> getByEmail(@PathVariable String email) {
        return ResponseEntity.ok(service.getMemberByEmail(email));
    }
}

