package com.rentVideo;

import com.rentVideo.dto.VideoRequest;
import com.rentVideo.dto.VideoResponse;
import com.rentVideo.entity.Video;
import com.rentVideo.exception.ResourceNotFoundException;
import com.rentVideo.repository.VideoRepository;
import com.rentVideo.service.VideoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VideoServiceTest {

    @Mock private VideoRepository videoRepository;

    @InjectMocks private VideoService videoService;

    private Video video;

    @BeforeEach
    void setUp() {
        video = Video.builder()
                .id(1L)
                .title("The Matrix")
                .director("Wachowski Sisters")
                .genre("Sci-Fi")
                .availabilityStatus(true)
                .build();
    }

    @Test
    void getAllVideos_ShouldReturnAllVideos() {
        when(videoRepository.findAll()).thenReturn(List.of(video));

        List<VideoResponse> result = videoService.getAllVideos();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("The Matrix");
    }

    @Test
    void getVideoById_ShouldReturnVideo_WhenExists() {
        when(videoRepository.findById(1L)).thenReturn(Optional.of(video));

        VideoResponse result = videoService.getVideoById(1L);

        assertThat(result.getTitle()).isEqualTo("The Matrix");
        assertThat(result.getDirector()).isEqualTo("Wachowski Sisters");
    }

    @Test
    void getVideoById_ShouldThrow_WhenNotFound() {
        when(videoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> videoService.getVideoById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void createVideo_ShouldSaveAndReturnVideo() {
        VideoRequest request = new VideoRequest();
        request.setTitle("Interstellar");
        request.setDirector("Christopher Nolan");
        request.setGenre("Sci-Fi");
        request.setAvailabilityStatus(true);

        Video savedVideo = Video.builder()
                .id(2L).title("Interstellar")
                .director("Christopher Nolan")
                .genre("Sci-Fi")
                .availabilityStatus(true)
                .build();

        when(videoRepository.save(any(Video.class))).thenReturn(savedVideo);

        VideoResponse result = videoService.createVideo(request);

        assertThat(result.getTitle()).isEqualTo("Interstellar");
        assertThat(result.getId()).isEqualTo(2L);
        verify(videoRepository).save(any(Video.class));
    }

    @Test
    void deleteVideo_ShouldSucceed_WhenVideoExists() {
        when(videoRepository.existsById(1L)).thenReturn(true);

        videoService.deleteVideo(1L);

        verify(videoRepository).deleteById(1L);
    }

    @Test
    void deleteVideo_ShouldThrow_WhenVideoNotFound() {
        when(videoRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> videoService.deleteVideo(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");

        verify(videoRepository, never()).deleteById(anyLong());
    }
}

