package com.example.prifsandroid.activity;

import static com.example.prifsandroid.utils.Constants.GET_REVIEWS_BY_USER;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.prifsandroid.R;
import com.example.prifsandroid.model.Review;
import com.example.prifsandroid.utils.LocalDateAdapter;
import com.example.prifsandroid.utils.RestOperations;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class MyReviews extends AppCompatActivity {

    private int userId;
    private ListView myReviewsList;
    private TextView myReviewText, myReviewOwner, myReviewRating;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_my_reviews);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent intent = getIntent();
        userId = intent.getIntExtra("id", 0);

        myReviewsList = findViewById(R.id.myReviewsList);
        myReviewText = findViewById(R.id.myReviewText);
        myReviewOwner = findViewById(R.id.myReviewOwner);
        myReviewRating = findViewById(R.id.myReviewRating);

        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                String response = RestOperations.sendGet(GET_REVIEWS_BY_USER + userId);

                handler.post(() -> {
                    if (!response.equals("Error") && !response.isEmpty()) {
                        GsonBuilder builder = new GsonBuilder();
                        builder.registerTypeAdapter(LocalDate.class, new LocalDateAdapter());
                        Gson gson = builder.setPrettyPrinting().create();

                        Type listType = new TypeToken<List<Review>>(){}.getType();
                        List<Review> reviewData = gson.fromJson(response, listType);

                        ArrayAdapter<Review> adapter = new ArrayAdapter<>(MyReviews.this, android.R.layout.simple_list_item_1, reviewData);
                        myReviewsList.setAdapter(adapter);

                        myReviewsList.setOnItemClickListener((parent, view, position, id) -> {
                            Review r = reviewData.get(position);

                            myReviewText.setText("Review: " + r.getReviewText());
                            myReviewOwner.setText("Review by: " + r.getOwner().getLogin());
                            myReviewRating.setText("Rating: " + r.getRating());
                        });
                    }
                });

            } catch (IOException e) {
                e.printStackTrace();
            }
        });

    }

    public void backToWoltMain(View view) {
        finish();
    }
}