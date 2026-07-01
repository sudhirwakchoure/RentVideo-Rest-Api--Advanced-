package com.rentvideo.rental;

import com.rentvideo.common.ConflictException;
import com.rentvideo.user.Role;
import com.rentvideo.user.User;
import com.rentvideo.user.UserRepository;
import com.rentvideo.video.Video;
import com.rentvideo.video.VideoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RentalServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-10T12:00:00Z");

    @Mock RentalRepository rentalRepository;
    @Mock UserRepository userRepository;
    @Mock VideoRepository videoRepository;

    private RentalService rentalService;
    private User user;
    private Video video;

    @BeforeEach
    void setUp() {
        rentalService = new RentalService(rentalRepository, userRepository, videoRepository,
                Clock.fixed(NOW, ZoneOffset.UTC));
        user = new User("customer@example.com", "hash", "Ada", "Lovelace", Role.CUSTOMER);
        video = new Video("Arrival", "Denis Villeneuve", "Science Fiction");
        ReflectionTestUtils.setField(user, "id", 1L);
        ReflectionTestUtils.setField(video, "id", 10L);
        when(userRepository.findByEmailForUpdate("customer@example.com")).thenReturn(Optional.of(user));
    }

    @Test
    void rentsAnAvailableVideo() {
        when(rentalRepository.countByUserIdAndReturnedAtIsNull(1L)).thenReturn(1L);
        when(videoRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(video));
        when(rentalRepository.save(any(Rental.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RentalResponse response = rentalService.rent("customer@example.com", 10L);

        assertThat(response.videoId()).isEqualTo(10L);
        assertThat(response.rentedAt()).isEqualTo(NOW);
        assertThat(response.active()).isTrue();
        assertThat(video.isAvailable()).isFalse();
    }

    @Test
    void rejectsAThirdActiveRentalBeforeLockingTheVideo() {
        when(rentalRepository.countByUserIdAndReturnedAtIsNull(1L)).thenReturn(2L);

        assertThatThrownBy(() -> rentalService.rent("customer@example.com", 10L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("at most two");

        verify(videoRepository, never()).findByIdForUpdate(any());
    }

    @Test
    void rejectsAnUnavailableVideo() {
        video.markRented();
        when(rentalRepository.countByUserIdAndReturnedAtIsNull(1L)).thenReturn(0L);
        when(videoRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(video));

        assertThatThrownBy(() -> rentalService.rent("customer@example.com", 10L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already rented");
    }

    @Test
    void returnsTheUsersActiveRental() {
        video.markRented();
        Rental rental = new Rental(user, video, NOW.minusSeconds(3600));
        when(videoRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(video));
        when(rentalRepository.findByUserIdAndVideoIdAndReturnedAtIsNull(1L, 10L))
                .thenReturn(Optional.of(rental));

        RentalResponse response = rentalService.returnVideo("customer@example.com", 10L);

        assertThat(response.returnedAt()).isEqualTo(NOW);
        assertThat(response.active()).isFalse();
        assertThat(video.isAvailable()).isTrue();
        verify(rentalRepository).findByUserIdAndVideoIdAndReturnedAtIsNull(1L, 10L);
    }
}
