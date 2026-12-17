package com.mjp1team.mjp1.ai.tool.dto;

import java.util.List;

public record MyApplications(
        String notice,
        List<MyAppliedPosting> applications
) {
    public static MyApplications of(List<MyAppliedPosting> applications) {
        return new MyApplications(OwnerNotice.TEXT, applications);
    }

    public static MyApplications denied() {
        return new MyApplications(null, List.of());
    }
}
