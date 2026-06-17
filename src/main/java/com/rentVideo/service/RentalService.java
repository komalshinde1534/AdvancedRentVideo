package com.rentVideo.service;

import com.rentVideo.dto.RentalResponse;
import com.rentVideo.entity.Rental;
import com.rentVideo.entity.User;
import com.rentVideo.entity.Video;
import com.rentVideo.enums.RentalStatus;
import com.rentVideo.exception.RentalLimitExceededException;
import com.rentVideo.exception.ResourceNotFoundException;
import com.rentVideo.exception.VideoNotAvailableException;
import com.rentVideo.repository.RentalRepository;
import com.rentVideo.repository.VideoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RentalService {

    private static final int MAX_ACTIVE_RENTALS = 2;

    private final RentalRepository rentalRepository;
    private final VideoRepository videoRepository;

    @Transactional
    public RentalResponse rentVideo(Long videoId, User user) {
        // Check active rentals limit
        long activeRentals = rentalRepository.countByUserAndStatus(user, RentalStatus.ACTIVE);
        if (activeRentals >= MAX_ACTIVE_RENTALS) {
            throw new RentalLimitExceededException(
                    "You already have " + MAX_ACTIVE_RENTALS + " active rentals. Please return a video before renting a new one.");
        }

        // Fetch and check video availability
        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + videoId));

        if (!video.isAvailabilityStatus()) {
            throw new VideoNotAvailableException("Video '" + video.getTitle() + "' is currently not available for rent.");
        }

        // Check if the user already has this video rented (active)
        rentalRepository.findByUserAndVideoAndStatus(user, video, RentalStatus.ACTIVE)
                .ifPresent(r -> {
                    throw new VideoNotAvailableException("You have already rented the video: " + video.getTitle());
                });

        Rental rental = Rental.builder()
                .user(user)
                .video(video)
                .rentalDate(LocalDateTime.now())
                .status(RentalStatus.ACTIVE)
                .build();

        return toResponse(rentalRepository.save(rental));
    }

    @Transactional
    public RentalResponse returnVideo(Long videoId, User user) {
        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + videoId));

        Rental rental = rentalRepository.findByUserAndVideoAndStatus(user, video, RentalStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No active rental found for video '" + video.getTitle() + "' for user: " + user.getEmail()));

        rental.setStatus(RentalStatus.RETURNED);
        rental.setReturnDate(LocalDateTime.now());

        return toResponse(rentalRepository.save(rental));
    }

    public List<RentalResponse> getMyRentals(User user) {
        return rentalRepository.findByUser(user).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<RentalResponse> getAllRentals() {
        return rentalRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    private RentalResponse toResponse(Rental rental) {
        return RentalResponse.builder()
                .rentalId(rental.getId())
                .videoId(rental.getVideo().getId())
                .videoTitle(rental.getVideo().getTitle())
                .userEmail(rental.getUser().getEmail())
                .rentalDate(rental.getRentalDate())
                .returnDate(rental.getReturnDate())
                .status(rental.getStatus())
                .build();
    }
}

