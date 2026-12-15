package com.mjp1team.mjp1.controller;


import com.mjp1team.mjp1.dto.ApiResponse;
import com.mjp1team.mjp1.dto.member.MemberResponse;
import com.mjp1team.mjp1.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @GetMapping("/me")
    public ApiResponse<MemberResponse> me(@AuthenticationPrincipal Long memberId){
        return ApiResponse.ok(memberService.getMe(memberId));
    }
}
