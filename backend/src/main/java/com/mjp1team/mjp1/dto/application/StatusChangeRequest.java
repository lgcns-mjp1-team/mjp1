package com.mjp1team.mjp1.dto.application;

import com.mjp1team.mjp1.entity.ApplicationStatus;
import jakarta.validation.constraints.NotNull;

public record StatusChangeRequest(@NotNull ApplicationStatus status) {}