package com.rentvideo.video;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "videos")
public class Video {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String director;

    @Column(nullable = false, length = 100)
    private String genre;

    @Column(nullable = false)
    private boolean available = true;

    @Column(nullable = false)
    private boolean deleted = false;

    protected Video() {
    }

    public Video(String title, String director, String genre) {
        this.title = title;
        this.director = director;
        this.genre = genre;
    }

    public void update(String title, String director, String genre) {
        this.title = title;
        this.director = director;
        this.genre = genre;
    }

    public void markRented() { this.available = false; }
    public void markReturned() { this.available = true; }
    public void delete() { this.deleted = true; }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDirector() { return director; }
    public String getGenre() { return genre; }
    public boolean isAvailable() { return available; }
    public boolean isDeleted() { return deleted; }
}
