package com.mjp1team.mjp1.ai.tool;

import com.mjp1team.mjp1.security.SecurityUtil;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserProvider {

    public Long currentMemberId() {
        return SecurityUtil.getCurrentMemberId();
    }
}
