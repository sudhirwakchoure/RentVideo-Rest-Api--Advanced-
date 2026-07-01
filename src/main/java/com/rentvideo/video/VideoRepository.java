package com.rentvideo.video;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VideoRepository extends JpaRepository<Video, Long> {

    List<Video> findAllByDeletedFalseOrderByTitleAsc();

    List<Video> findAllByAvailableTrueAndDeletedFalseOrderByTitleAsc();

    Optional<Video> findByIdAndDeletedFalse(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from Video v where v.id = :id and v.deleted = false")
    Optional<Video> findByIdForUpdate(@Param("id") Long id);
}
