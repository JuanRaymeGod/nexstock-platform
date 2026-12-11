package com.nexstock.catalog.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record CategoryResponse(
    UUID id,
    String name,
    String description,
    boolean active,
    LocalDateTime createdAt
) {}
