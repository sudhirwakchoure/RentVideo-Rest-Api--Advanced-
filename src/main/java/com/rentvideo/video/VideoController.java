package com.rentvideo.video;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/videos")
public class VideoController {

    private final VideoService videoService;

    public VideoController(VideoService videoService) {
        this.videoService = videoService;
    }

    @GetMapping
    List<VideoResponse> list(@RequestParam(defaultValue = "true") boolean availableOnly) {
        return videoService.list(availableOnly);
    }

    @GetMapping("/{id}")
    VideoResponse get(@PathVariable Long id) {
        return videoService.get(id);
    }

    @PostMapping
    ResponseEntity<VideoResponse> create(@Valid @RequestBody VideoRequest request) {
        VideoResponse created = videoService.create(request);
        return ResponseEntity.created(URI.create("/videos/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    VideoResponse update(@PathVariable Long id, @Valid @RequestBody VideoRequest request) {
        return videoService.update(id, request);
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(@PathVariable Long id) {
        videoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
