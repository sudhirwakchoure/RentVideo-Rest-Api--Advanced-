package com.rentvideo.rental;

import com.rentvideo.video.Video;

import java.time.Instant;

public record RentalResponse(
        Long id,
        Long videoId,
        String videoTitle,
        Instant rentedAt,
        Instant returnedAt,
        boolean active
) {
    static RentalResponse from(Rental rental) {
        Video video = rental.getVideo();
        return new RentalResponse(rental.getId(), video.getId(), video.getTitle(), rental.getRentedAt(),
                rental.getReturnedAt(), rental.getReturnedAt() == null);
    }
}
