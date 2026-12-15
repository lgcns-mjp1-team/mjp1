package com.mjp1team.mjp1.service;

import com.mjp1team.mjp1.dto.auth.SignupRequest;
import com.mjp1team.mjp1.dto.auth.SignupResponse;
import com.mjp1team.mjp1.entity.Member;
import com.mjp1team.mjp1.exception.BusinessException;
import com.mjp1team.mjp1.exception.ErrorCode;
import com.mjp1team.mjp1.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
//    private final JwtTokenProvider jwtTokenProvider;


    @Transactional
    public SignupResponse signup(SignupRequest request){
        if(memberRepository.existsByEmail(request.email())){
            throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);
        }

        Member member = Member.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))  // 평문 저장 금지
                .name(request.name())
                .role(request.role())
                .build();

        return new SignupResponse(memberRepository.save(member).getId());
    }

}
