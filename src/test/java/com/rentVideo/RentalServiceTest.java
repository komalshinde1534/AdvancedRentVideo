package com.rentVideo;

import com.rentVideo.dto.RentalResponse;
import com.rentVideo.entity.Rental;
import com.rentVideo.entity.User;
import com.rentVideo.entity.Video;
import com.rentVideo.enums.RentalStatus;
import com.rentVideo.enums.Role;
import com.rentVideo.exception.RentalLimitExceededException;
import com.rentVideo.exception.ResourceNotFoundException;
import com.rentVideo.exception.VideoNotAvailableException;
import com.rentVideo.repository.RentalRepository;
import com.rentVideo.repository.VideoRepository;
import com.rentVideo.service.RentalService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RentalServiceTest {

    @Mock private RentalRepository rentalRepository;
    @Mock private VideoRepository videoRepository;

    @InjectMocks private RentalService rentalService;

    private User customer;
    private Video video;

    @BeforeEach
    void setUp() {
        customer = User.builder()
                .id(1L)
                .email("customer@example.com")
                .firstName("Jane")
                .lastName("Smith")
                .role(Role.CUSTOMER)
                .build();

        video = Video.builder()
                .id(10L)
                .title("Inception")
                .director("Christopher Nolan")
                .genre("Sci-Fi")
                .availabilityStatus(true)
                .build();
    }

    @Test
    void rentVideo_ShouldSucceed_WhenUnderLimit() {
        when(rentalRepository.countByUserAndStatus(customer, RentalStatus.ACTIVE)).thenReturn(1L);
        when(videoRepository.findById(10L)).thenReturn(Optional.of(video));
        when(rentalRepository.findByUserAndVideoAndStatus(customer, video, RentalStatus.ACTIVE))
                .thenReturn(Optional.empty());

        Rental saved = Rental.builder()
                .id(1L).user(customer).video(video)
                .rentalDate(LocalDateTime.now())
                .status(RentalStatus.ACTIVE)
                .build();
        when(rentalRepository.save(any(Rental.class))).thenReturn(saved);

        RentalResponse response = rentalService.rentVideo(10L, customer);

        assertThat(response).isNotNull();
        assertThat(response.getStatus()).isEqualTo(RentalStatus.ACTIVE);
        assertThat(response.getVideoTitle()).isEqualTo("Inception");
        verify(rentalRepository).save(any(Rental.class));
    }

    @Test
    void rentVideo_ShouldThrow_WhenActiveRentalsAtLimit() {
        when(rentalRepository.countByUserAndStatus(customer, RentalStatus.ACTIVE)).thenReturn(2L);

        assertThatThrownBy(() -> rentalService.rentVideo(10L, customer))
                .isInstanceOf(RentalLimitExceededException.class)
                .hasMessageContaining("2 active rentals");
    }

    @Test
    void rentVideo_ShouldThrow_WhenVideoNotFound() {
        when(rentalRepository.countByUserAndStatus(customer, RentalStatus.ACTIVE)).thenReturn(0L);
        when(videoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> rentalService.rentVideo(99L, customer))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void rentVideo_ShouldThrow_WhenVideoNotAvailable() {
        video.setAvailabilityStatus(false);
        when(rentalRepository.countByUserAndStatus(customer, RentalStatus.ACTIVE)).thenReturn(0L);
        when(videoRepository.findById(10L)).thenReturn(Optional.of(video));

        assertThatThrownBy(() -> rentalService.rentVideo(10L, customer))
                .isInstanceOf(VideoNotAvailableException.class)
                .hasMessageContaining("Inception");
    }

    @Test
    void returnVideo_ShouldSucceed_WhenActiveRentalExists() {
        Rental activeRental = Rental.builder()
                .id(1L).user(customer).video(video)
                .rentalDate(LocalDateTime.now().minusDays(2))
                .status(RentalStatus.ACTIVE)
                .build();

        when(videoRepository.findById(10L)).thenReturn(Optional.of(video));
        when(rentalRepository.findByUserAndVideoAndStatus(customer, video, RentalStatus.ACTIVE))
                .thenReturn(Optional.of(activeRental));

        Rental returned = Rental.builder()
                .id(1L).user(customer).video(video)
                .rentalDate(activeRental.getRentalDate())
                .returnDate(LocalDateTime.now())
                .status(RentalStatus.RETURNED)
                .build();
        when(rentalRepository.save(any(Rental.class))).thenReturn(returned);

        RentalResponse response = rentalService.returnVideo(10L, customer);

        assertThat(response.getStatus()).isEqualTo(RentalStatus.RETURNED);
        assertThat(response.getReturnDate()).isNotNull();
    }

    @Test
    void returnVideo_ShouldThrow_WhenNoActiveRental() {
        when(videoRepository.findById(10L)).thenReturn(Optional.of(video));
        when(rentalRepository.findByUserAndVideoAndStatus(customer, video, RentalStatus.ACTIVE))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> rentalService.returnVideo(10L, customer))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("No active rental found");
    }
}

