package com.ota.stay.member.controller;

import com.ota.stay.common.dto.ApiResponse;
import com.ota.stay.common.security.CustomUserDetails;
import com.ota.stay.member.dto.MemberResponse;
import com.ota.stay.member.dto.SignupRequest;
import com.ota.stay.member.service.MemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberController {
    private final MemberService memberService;

    @PostMapping("/signup")
    public ApiResponse<MemberResponse> signup(@Valid @RequestBody SignupRequest request) {
        return ApiResponse.ok(memberService.signup(request));
    }

    @GetMapping("/me")
    public ApiResponse<MemberResponse> getMe(@AuthenticationPrincipal CustomUserDetails userDetails) {
        return ApiResponse.ok(memberService.getMe(userDetails.getId()));
    }
}
