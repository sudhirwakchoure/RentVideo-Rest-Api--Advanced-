package com.rentvideo.video;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record VideoRequest(
        @NotBlank @Size(max = 255) String title,
        @NotBlank @Size(max = 255) String director,
        @NotBlank @Size(max = 100) String genre
) {
}
