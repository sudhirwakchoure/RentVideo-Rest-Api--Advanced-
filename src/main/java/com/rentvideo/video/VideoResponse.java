package com.rentvideo.video;

public record VideoResponse(Long id, String title, String director, String genre, boolean available) {
    static VideoResponse from(Video video) {
        return new VideoResponse(video.getId(), video.getTitle(), video.getDirector(),
                video.getGenre(), video.isAvailable());
    }
}
