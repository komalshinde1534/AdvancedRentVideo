package com.rentVideo.repository;

import com.rentVideo.entity.Rental;
import com.rentVideo.entity.User;
import com.rentVideo.entity.Video;
import com.rentVideo.enums.RentalStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RentalRepository extends JpaRepository<Rental, Long> {

    List<Rental> findByUser(User user);

    long countByUserAndStatus(User user, RentalStatus status);

    Optional<Rental> findByUserAndVideoAndStatus(User user, Video video, RentalStatus status);

    List<Rental> findByUserAndStatus(User user, RentalStatus status);
}

