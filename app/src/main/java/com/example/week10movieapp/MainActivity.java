package com.example.week10movieapp;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView tvMessage;
    private MovieAdapter adapter;
    private final List<Movie> movieList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerViewMovies);
        tvMessage = findViewById(R.id.tvMessage);

        setupRecyclerView();
        loadMovieData();
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MovieAdapter(movieList);
        recyclerView.setAdapter(adapter);
    }

    private void loadMovieData() {
        JsonUtils.LoadResult result = JsonUtils.loadMoviesFromJson(this, "movies.json");

        movieList.clear();
        movieList.addAll(result.getMovies());
        adapter.updateMovies(movieList);

        if (result.getFatalError() != null) {
            showError(result.getFatalError());
            return;
        }

        if (!result.getWarnings().isEmpty()) {
            String info = "Loaded " + movieList.size() + " movies with "
                    + result.getWarnings().size() + " data issue(s).";
            showInfo(info);
        } else {
            tvMessage.setVisibility(View.GONE);
        }

        if (movieList.isEmpty()) {
            showError("No movies available.");
        }
    }

    private void showError(String message) {
        tvMessage.setText(message);
        tvMessage.setVisibility(View.VISIBLE);
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private void showInfo(String message) {
        tvMessage.setText(message);
        tvMessage.setVisibility(View.VISIBLE);
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
