package com.ota.stay.auth.service;

import com.ota.stay.auth.dto.LoginRequest;
import com.ota.stay.auth.dto.RefreshRequest;
import com.ota.stay.auth.dto.TokenResponse;
import com.ota.stay.common.exception.BusinessException;
import com.ota.stay.common.exception.ErrorCode;
import com.ota.stay.common.security.JwtProvider;
import com.ota.stay.member.domain.Member;
import com.ota.stay.member.service.MemberService;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final MemberService memberService;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;

    public TokenResponse login(LoginRequest request) {
        Member member = memberService.getByEmail(request.getEmail());

        if (!passwordEncoder.matches(request.getPassword(), member.getPassword())) {
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS);
        }

        return TokenResponse.builder()
                .accessToken(jwtProvider.createAccessToken(member.getId(), member.getEmail(), member.getRole().name()))
                .refreshToken(jwtProvider.createRefreshToken(member.getId(), member.getEmail(), member.getRole().name()))
                .build();
    }

    public TokenResponse refresh(RefreshRequest request) {
        if (!jwtProvider.validateToken(request.getRefreshToken())) {
            throw new BusinessException(ErrorCode.TOKEN_EXPIRED);
        }

        Claims claims = jwtProvider.parseToken(request.getRefreshToken());
        Long memberId = claims.get("memberId", Long.class);
        String email = claims.getSubject();
        String role = claims.get("role", String.class);

        return TokenResponse.builder()
                .accessToken(jwtProvider.createAccessToken(memberId, email, role))
                .refreshToken(jwtProvider.createRefreshToken(memberId, email, role))
                .build();
    }
}
