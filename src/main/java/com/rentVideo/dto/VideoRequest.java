package com.rentVideo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class VideoRequest {

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Director is required")
    private String director;

    @NotBlank(message = "Genre is required")
    private String genre;

    /**
     * Defaults to true (available). Admin can set to false to mark as unavailable.
     */
    private boolean availabilityStatus = true;
}

