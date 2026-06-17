package com.rentVideo.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "videos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Video {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String director;

    @Column(nullable = false)
    private String genre;

    /**
     * Indicates whether the video is available for rent.
     * Defaults to true (all videos are available to rent by assumption).
     * Admin can toggle this flag to make a video unavailable (e.g., discontinued).
     */
    @Column(nullable = false)
    @Builder.Default
    private boolean availabilityStatus = true;
}

