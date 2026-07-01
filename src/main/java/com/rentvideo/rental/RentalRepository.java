package com.rentvideo.rental;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RentalRepository extends JpaRepository<Rental, Long> {

    long countByUserIdAndReturnedAtIsNull(Long userId);

    Optional<Rental> findByUserIdAndVideoIdAndReturnedAtIsNull(Long userId, Long videoId);

    List<Rental> findAllByUserIdOrderByRentedAtDesc(Long userId);
}
