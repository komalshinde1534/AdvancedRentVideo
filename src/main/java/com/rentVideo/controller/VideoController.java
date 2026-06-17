package com.rentVideo.controller;

import com.rentVideo.dto.VideoRequest;
import com.rentVideo.dto.VideoResponse;
import com.rentVideo.service.VideoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/videos")
@RequiredArgsConstructor
public class VideoController {

    private final VideoService videoService;

    /**
     * PRIVATE (any authenticated user) - Get all videos.
     * GET /videos
     */
    @GetMapping
    public ResponseEntity<List<VideoResponse>> getAllVideos() {
        return ResponseEntity.ok(videoService.getAllVideos());
    }

    /**
     * PRIVATE (any authenticated user) - Get only available videos.
     * GET /videos/available
     */
    @GetMapping("/available")
    public ResponseEntity<List<VideoResponse>> getAvailableVideos() {
        return ResponseEntity.ok(videoService.getAvailableVideos());
    }

    /**
     * PRIVATE (any authenticated user) - Get a video by ID.
     * GET /videos/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<VideoResponse> getVideoById(@PathVariable Long id) {
        return ResponseEntity.ok(videoService.getVideoById(id));
    }

    /**
     * PRIVATE (ADMIN only) - Create a new video.
     * POST /videos
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<VideoResponse> createVideo(@Valid @RequestBody VideoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(videoService.createVideo(request));
    }

    /**
     * PRIVATE (ADMIN only) - Update an existing video.
     * PUT /videos/{id}
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<VideoResponse> updateVideo(@PathVariable Long id,
                                                      @Valid @RequestBody VideoRequest request) {
        return ResponseEntity.ok(videoService.updateVideo(id, request));
    }

    /**
     * PRIVATE (ADMIN only) - Delete a video.
     * DELETE /videos/{id}
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteVideo(@PathVariable Long id) {
        videoService.deleteVideo(id);
        return ResponseEntity.noContent().build();
    }
}

