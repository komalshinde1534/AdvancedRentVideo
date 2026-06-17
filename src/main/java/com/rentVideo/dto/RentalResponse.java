package com.rentVideo.dto;

import com.rentVideo.enums.RentalStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RentalResponse {
    private Long rentalId;
    private Long videoId;
    private String videoTitle;
    private String userEmail;
    private LocalDateTime rentalDate;
    private LocalDateTime returnDate;
    private RentalStatus status;
}

