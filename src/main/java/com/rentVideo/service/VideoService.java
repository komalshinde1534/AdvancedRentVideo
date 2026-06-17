package com.rentVideo.service;

import com.rentVideo.dto.VideoRequest;
import com.rentVideo.dto.VideoResponse;
import com.rentVideo.entity.Video;
import com.rentVideo.exception.ResourceNotFoundException;
import com.rentVideo.repository.VideoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VideoService {

    private final VideoRepository videoRepository;

    public List<VideoResponse> getAllVideos() {
        return videoRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public List<VideoResponse> getAvailableVideos() {
        return videoRepository.findByAvailabilityStatusTrue().stream()
                .map(this::toResponse)
                .toList();
    }

    public VideoResponse getVideoById(Long id) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + id));
        return toResponse(video);
    }

    public VideoResponse createVideo(VideoRequest request) {
        Video video = Video.builder()
                .title(request.getTitle())
                .director(request.getDirector())
                .genre(request.getGenre())
                .availabilityStatus(request.isAvailabilityStatus())
                .build();
        return toResponse(videoRepository.save(video));
    }

    public VideoResponse updateVideo(Long id, VideoRequest request) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + id));
        video.setTitle(request.getTitle());
        video.setDirector(request.getDirector());
        video.setGenre(request.getGenre());
        video.setAvailabilityStatus(request.isAvailabilityStatus());
        return toResponse(videoRepository.save(video));
    }

    public void deleteVideo(Long id) {
        if (!videoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Video not found with id: " + id);
        }
        videoRepository.deleteById(id);
    }

    public VideoResponse toResponse(Video video) {
        return VideoResponse.builder()
                .id(video.getId())
                .title(video.getTitle())
                .director(video.getDirector())
                .genre(video.getGenre())
                .availabilityStatus(video.isAvailabilityStatus())
                .build();
    }
}

