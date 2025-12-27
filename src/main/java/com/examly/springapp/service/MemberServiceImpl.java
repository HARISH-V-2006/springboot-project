
package com.examly.springapp.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.examly.springapp.model.Member;
import com.examly.springapp.repository.MemberRepo;

@Service
public class MemberServiceImpl implements MemberService {

    @Autowired
    private MemberRepo repo;

    public Member addMember(Member member) {
        return repo.save(member);
    }

    public List<Member> getAllMembers() {
        return repo.findAll();
    }

    public Member getMemberById(int id) {
        return repo.findById(id).orElse(null);
    }

    public Member updateMember(int id, Member member) {
        Member existing = repo.findById(id).orElse(null);
        if (existing != null) {
            existing.setName(member.getName());
            existing.setPhone(member.getPhone());
            existing.setEmail(member.getEmail());
            return repo.save(existing);
        }
        return null;
    }

    public List<Member> getMemberByPhone(String phone) {
        return repo.findByPhone(phone);
    }

    public List<Member> getMemberByEmail(String email) {
        return repo.findByEmail(email);
    }
}

