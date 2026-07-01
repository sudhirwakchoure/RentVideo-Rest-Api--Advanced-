package com.rentvideo.video;

import com.rentvideo.common.ConflictException;
import com.rentvideo.common.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VideoService {

    private final VideoRepository videoRepository;

    public VideoService(VideoRepository videoRepository) {
        this.videoRepository = videoRepository;
    }

    @Transactional(readOnly = true)
    public List<VideoResponse> list(boolean availableOnly) {
        List<Video> videos = availableOnly
                ? videoRepository.findAllByAvailableTrueAndDeletedFalseOrderByTitleAsc()
                : videoRepository.findAllByDeletedFalseOrderByTitleAsc();
        return videos.stream().map(VideoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public VideoResponse get(Long id) {
        return VideoResponse.from(find(id));
    }

    @Transactional
    public VideoResponse create(VideoRequest request) {
        Video video = videoRepository.save(new Video(
                request.title().trim(), request.director().trim(), request.genre().trim()));
        return VideoResponse.from(video);
    }

    @Transactional
    public VideoResponse update(Long id, VideoRequest request) {
        Video video = find(id);
        video.update(request.title().trim(), request.director().trim(), request.genre().trim());
        return VideoResponse.from(video);
    }

    @Transactional
    public void delete(Long id) {
        Video video = videoRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video " + id + " was not found"));
        if (!video.isAvailable()) {
            throw new ConflictException("An actively rented video cannot be deleted");
        }
        video.delete();
    }

    private Video find(Long id) {
        return videoRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video " + id + " was not found"));
    }
}
