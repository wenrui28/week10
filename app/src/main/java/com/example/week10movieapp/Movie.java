package com.example.week10movieapp;

public class Movie {

    public static final String DEFAULT_TITLE = "Unknown Title";
    public static final String DEFAULT_GENRE = "Unknown Genre";
    public static final int DEFAULT_POSTER_RES_ID = android.R.drawable.ic_menu_report_image;
    public static final int VALID_POSTER_RES_ID = android.R.drawable.ic_menu_gallery;

    private String title;
    private Integer year;
    private String genre;
    private int posterResId;

    public Movie(String title, Integer year, String genre, int posterResId) {
        setTitle(title);
        setYear(year);
        setGenre(genre);
        setPosterResId(posterResId);
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            this.title = DEFAULT_TITLE;
        } else {
            this.title = title.trim();
        }
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        if (year == null || year <= 0) {
            this.year = null;
        } else {
            this.year = year;
        }
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        if (genre == null || genre.trim().isEmpty()) {
            this.genre = DEFAULT_GENRE;
        } else {
            this.genre = genre.trim();
        }
    }

    public int getPosterResId() {
        return posterResId;
    }

    public void setPosterResId(int posterResId) {
        if (posterResId == 0) {
            this.posterResId = DEFAULT_POSTER_RES_ID;
        } else {
            this.posterResId = posterResId;
        }
    }
}
