package com.example.week10movieapp;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public final class JsonUtils {

    private JsonUtils() {
    }

    public static class LoadResult {
        private final List<Movie> movies;
        private final List<String> warnings;
        private final String fatalError;

        public LoadResult(List<Movie> movies, List<String> warnings, String fatalError) {
            this.movies = movies;
            this.warnings = warnings;
            this.fatalError = fatalError;
        }

        public List<Movie> getMovies() {
            return movies;
        }

        public List<String> getWarnings() {
            return warnings;
        }

        public String getFatalError() {
            return fatalError;
        }
    }

    public static LoadResult loadMoviesFromJson(Context context, String fileName) {
        List<Movie> movies = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        String fatalError = null;

        try {
            String jsonText = readAssetFile(context, fileName);
            JSONArray jsonArray = new JSONArray(jsonText);

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject object = jsonArray.optJSONObject(i);

                if (object == null) {
                    warnings.add("Movie item " + (i + 1) + " is empty or invalid.");
                    movies.add(new Movie(null, null, null, Movie.DEFAULT_POSTER_RES_ID));
                    continue;
                }

                String title = parseTitle(object, warnings, i);
                Integer year = parseYear(object, warnings, i);
                String genre = parseGenre(object, warnings, i);
                int posterResId = parsePoster(object, warnings, i);

                movies.add(new Movie(title, year, genre, posterResId));
            }

        } catch (FileNotFoundException e) {
            fatalError = "movies.json file not found.";
        } catch (JSONException e) {
            fatalError = "Invalid JSON format in movies.json.";
        } catch (IOException e) {
            fatalError = "Could not read movies.json.";
        } catch (Exception e) {
            fatalError = "Unexpected error while loading movie data.";
        }

        return new LoadResult(movies, warnings, fatalError);
    }

    private static String readAssetFile(Context context, String fileName) throws IOException {
        StringBuilder builder = new StringBuilder();

        try (InputStream inputStream = context.getAssets().open(fileName);
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {

            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }
        }

        return builder.toString();
    }

    private static String parseTitle(JSONObject object, List<String> warnings, int index) {
        if (!object.has("title") || object.isNull("title")) {
            warnings.add("Movie item " + (index + 1) + ": missing title.");
            return null;
        }

        String title = object.optString("title", "").trim();
        if (title.isEmpty()) {
            warnings.add("Movie item " + (index + 1) + ": invalid title.");
            return null;
        }

        return title;
    }

    private static Integer parseYear(JSONObject object, List<String> warnings, int index) {
        if (!object.has("year") || object.isNull("year")) {
            warnings.add("Movie item " + (index + 1) + ": missing year.");
            return null;
        }

        Object yearObject = object.opt("year");

        if (yearObject instanceof Integer) {
            int year = (Integer) yearObject;
            if (year > 0) {
                return year;
            } else {
                warnings.add("Movie item " + (index + 1) + ": invalid negative year.");
                return null;
            }
        }

        if (yearObject instanceof Long) {
            long year = (Long) yearObject;
            if (year > 0 && year <= Integer.MAX_VALUE) {
                return (int) year;
            } else {
                warnings.add("Movie item " + (index + 1) + ": invalid year.");
                return null;
            }
        }

        if (yearObject instanceof Double) {
            warnings.add("Movie item " + (index + 1) + ": decimal year is invalid.");
            return null;
        }

        if (yearObject instanceof String) {
            String yearString = ((String) yearObject).trim();
            try {
                int year = Integer.parseInt(yearString);
                if (year > 0) {
                    return year;
                } else {
                    warnings.add("Movie item " + (index + 1) + ": invalid negative year.");
                    return null;
                }
            } catch (NumberFormatException e) {
                warnings.add("Movie item " + (index + 1) + ": year format is invalid.");
                return null;
            }
        }

        warnings.add("Movie item " + (index + 1) + ": unsupported year format.");
        return null;
    }

    private static String parseGenre(JSONObject object, List<String> warnings, int index) {
        if (!object.has("genre") || object.isNull("genre")) {
            warnings.add("Movie item " + (index + 1) + ": missing genre.");
            return null;
        }

        String genre = object.optString("genre", "").trim();
        if (genre.isEmpty()) {
            warnings.add("Movie item " + (index + 1) + ": invalid genre.");
            return null;
        }

        return genre;
    }

    private static int parsePoster(JSONObject object, List<String> warnings, int index) {
        if (!object.has("poster") || object.isNull("poster")) {
            warnings.add("Movie item " + (index + 1) + ": missing poster.");
            return Movie.DEFAULT_POSTER_RES_ID;
        }

        String poster = object.optString("poster", "").trim();
        if (poster.isEmpty()) {
            warnings.add("Movie item " + (index + 1) + ": invalid poster.");
            return Movie.DEFAULT_POSTER_RES_ID;
        }

        return Movie.VALID_POSTER_RES_ID;
    }
}
