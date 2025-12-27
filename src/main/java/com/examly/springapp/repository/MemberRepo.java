package com.examly.springapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import com.examly.springapp.model.Member;

@Repository
public interface MemberRepo extends JpaRepository<Member, Integer> {
    List<Member> findByPhone(String phone);
    List<Member> findByEmail(String email);
}

