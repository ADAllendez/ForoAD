package com.example.ForoAD.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TopicCreate(
        @NotBlank @Size(max = 200) String title,
        @NotBlank String message,
        @NotBlank String course
) {}