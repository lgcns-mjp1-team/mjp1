package com.mjp1team.mjp1.dto.member;

import com.mjp1team.mjp1.entity.Member;
import com.mjp1team.mjp1.entity.Role;

import java.time.LocalDateTime;

public record MemberResponse(Long id, String email, String name, Role role, LocalDateTime createdAt) {
    public static MemberResponse  from(Member member){
        return new MemberResponse(member.getId(), member.getEmail(), member.getName(), member.getRole(), member.getCreatedAt());
    }
}
