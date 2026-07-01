package com.rentvideo.rental;

import com.rentvideo.common.ConflictException;
import com.rentvideo.common.ResourceNotFoundException;
import com.rentvideo.user.User;
import com.rentvideo.user.UserRepository;
import com.rentvideo.video.Video;
import com.rentvideo.video.VideoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
public class RentalService {

    static final int MAX_ACTIVE_RENTALS = 2;

    private final RentalRepository rentalRepository;
    private final UserRepository userRepository;
    private final VideoRepository videoRepository;
    private final Clock clock;

    public RentalService(RentalRepository rentalRepository, UserRepository userRepository,
                         VideoRepository videoRepository, Clock clock) {
        this.rentalRepository = rentalRepository;
        this.userRepository = userRepository;
        this.videoRepository = videoRepository;
        this.clock = clock;
    }

    @Transactional
    public RentalResponse rent(String email, Long videoId) {
        User user = lockedUser(email);
        if (rentalRepository.countByUserIdAndReturnedAtIsNull(user.getId()) >= MAX_ACTIVE_RENTALS) {
            throw new ConflictException("A user may have at most two active rentals");
        }

        Video video = videoRepository.findByIdForUpdate(videoId)
                .orElseThrow(() -> new ResourceNotFoundException("Video " + videoId + " was not found"));
        if (!video.isAvailable()) {
            throw new ConflictException("Video " + videoId + " is already rented");
        }

        video.markRented();
        return RentalResponse.from(rentalRepository.save(new Rental(user, video, Instant.now(clock))));
    }

    @Transactional
    public RentalResponse returnVideo(String email, Long videoId) {
        User user = lockedUser(email);
        Video video = videoRepository.findByIdForUpdate(videoId)
                .orElseThrow(() -> new ResourceNotFoundException("Video " + videoId + " was not found"));
        Rental rental = rentalRepository.findByUserIdAndVideoIdAndReturnedAtIsNull(user.getId(), videoId)
                .orElseThrow(() -> new ConflictException("This user does not have an active rental for video " + videoId));

        rental.returnAt(Instant.now(clock));
        video.markReturned();
        return RentalResponse.from(rental);
    }

    @Transactional(readOnly = true)
    public List<RentalResponse> listForUser(String email, boolean activeOnly) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user was not found"));
        return rentalRepository.findAllByUserIdOrderByRentedAtDesc(user.getId()).stream()
                .filter(rental -> !activeOnly || rental.getReturnedAt() == null)
                .map(RentalResponse::from)
                .toList();
    }

    private User lockedUser(String email) {
        return userRepository.findByEmailForUpdate(email)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user was not found"));
    }
}
