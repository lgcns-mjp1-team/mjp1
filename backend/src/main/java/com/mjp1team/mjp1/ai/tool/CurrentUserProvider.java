package com.mjp1team.mjp1.ai.tool;

import org.springframework.stereotype.Component;

@Component
public class CurrentUserProvider {
    private static final Long DEMO_MEMBER_ID = 1L;

    public Long currentMemberId() {
        return DEMO_MEMBER_ID;
    }
}
