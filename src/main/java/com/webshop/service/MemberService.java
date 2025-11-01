package com.webshop.service;

import com.webshop.domain.member.Member;
import com.webshop.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    // 회원가입 처리
    public void register(Member member) {
        // 중복 아이디 검사
        if (memberRepository.existsByMemberId(member.getMemberId())) {
            throw new IllegalArgumentException("이미 존재하는 아이디입니다.");
        }

        // 중복 이메일 검사
        if (memberRepository.existsByEmail(member.getEmail())) {
            throw new IllegalArgumentException("이미 사용 중인 이메일입니다.");
        }

        // 비밀번호 암호화
        member.setPassword(passwordEncoder.encode(member.getPassword()));

        // ROLE 기본값 지정
        if (member.getRole() == null || member.getRole().isBlank()) {
            member.setRole("USER");
        }

        memberRepository.save(member);
    }
}
