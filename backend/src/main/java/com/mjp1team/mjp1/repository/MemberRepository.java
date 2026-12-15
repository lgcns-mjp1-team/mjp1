package com.mjp1team.mjp1.repository;

import com.mjp1team.mjp1.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MemberRepository extends JpaRepository <Member, Long> {
    Optional<Member> findByEmail(String email);
    boolean existsByEmail(String email);
}
