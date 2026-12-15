package com.mjp1team.mjp1.dto.auth;

import com.mjp1team.mjp1.entity.Role;

public record LoginResponse(String accessToken, Long memberId, String name, Role role) {}