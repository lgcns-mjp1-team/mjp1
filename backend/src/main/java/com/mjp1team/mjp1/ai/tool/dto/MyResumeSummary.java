package com.mjp1team.mjp1.ai.tool.dto;

import com.mjp1team.mjp1.entity.CareerType;
import com.mjp1team.mjp1.entity.Resume;

import java.util.Arrays;
import java.util.List;

public record MyResumeSummary(
        String notice,
        String title,
        String careerType,
        String desiredJob,
        int careerYears,
        List<String> skills,
        String message
)
{
    public static MyResumeSummary from(Resume resume) {
        return new MyResumeSummary(
                OwnerNotice.TEXT,
                resume.getTitle(),
                resume.getCareerType() == CareerType.NEW ? "신입" : "경력",
                resume.getDesiredJob(),
                resume.getCareerYears(),
                splitSkills(resume.getSkills()),
                null);
    }

    public static MyResumeSummary notFound() {
        return new MyResumeSummary(OwnerNotice.TEXT, null, null,
                null, 0, List.of(), "등록된 이력서가 없습니다.");
    }

    public static MyResumeSummary denied(String message) {
        return new MyResumeSummary(null, null, null,
                null, 0, List.of(), message);
    }

    private static List<String> splitSkills(String skills) {
        if (skills ==null || skills.isBlank()) {
            return List.of();
        }
        return Arrays.stream(skills.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }
}
