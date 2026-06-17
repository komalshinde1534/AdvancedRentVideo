package com.rentVideo.controller;

import com.rentVideo.dto.RentalResponse;
import com.rentVideo.entity.User;
import com.rentVideo.service.RentalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class RentalController {

    private final RentalService rentalService;

    /**
     * PRIVATE (authenticated users) - Rent a video.
     * POST /videos/{videoId}/rent
     */
    @PostMapping("/videos/{videoId}/rent")
    public ResponseEntity<RentalResponse> rentVideo(
            @PathVariable Long videoId,
            @AuthenticationPrincipal User user) {
        RentalResponse response = rentalService.rentVideo(videoId, user);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * PRIVATE (authenticated users) - Return a rented video.
     * POST /books/{videoId}/return   (as specified in the requirements)
     * Also available at POST /videos/{videoId}/return for convenience.
     */
    @PostMapping("/books/{videoId}/return")
    public ResponseEntity<RentalResponse> returnVideoBooks(
            @PathVariable Long videoId,
            @AuthenticationPrincipal User user) {
        RentalResponse response = rentalService.returnVideo(videoId, user);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/videos/{videoId}/return")
    public ResponseEntity<RentalResponse> returnVideo(
            @PathVariable Long videoId,
            @AuthenticationPrincipal User user) {
        RentalResponse response = rentalService.returnVideo(videoId, user);
        return ResponseEntity.ok(response);
    }

    /**
     * PRIVATE (authenticated users) - Get current user's rentals.
     * GET /rentals/my
     */
    @GetMapping("/rentals/my")
    public ResponseEntity<List<RentalResponse>> getMyRentals(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(rentalService.getMyRentals(user));
    }

    /**
     * PRIVATE (ADMIN only) - Get all rentals in the system.
     * GET /rentals
     */
    @GetMapping("/rentals")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<RentalResponse>> getAllRentals() {
        return ResponseEntity.ok(rentalService.getAllRentals());
    }
}

