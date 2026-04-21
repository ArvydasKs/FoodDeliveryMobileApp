package com.example.prifsandroid.activity;

import static com.example.prifsandroid.utils.Constants.SEND_REVIEW_URL;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.prifsandroid.R;
import com.example.prifsandroid.utils.RestOperations;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class ReviewSystem extends AppCompatActivity {

    private int ownerId;
    private int feedBackOwnerId;
    private String feedBackOwnerName;

    private EditText reviewBody;
    private SeekBar ratingSlider;
    private TextView ratingLabel;
    private TextView reviewLabel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_review_system);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent intent = getIntent();
        ownerId = intent.getIntExtra("ownerId", 0);
        feedBackOwnerId = intent.getIntExtra("feedBackOwnerId", 0);
        feedBackOwnerName = intent.getStringExtra("feedBackOwnerName");

        reviewLabel = findViewById(R.id.reviewLabel);
        reviewBody = findViewById(R.id.reviewBody);
        ratingSlider = findViewById(R.id.reviewRatingSlider);
        ratingLabel = findViewById(R.id.ratingLabel);

        reviewLabel.setText("Review for " + feedBackOwnerName);

        ratingLabel.setText("Rating: " + (ratingSlider.getProgress() + 1));
        ratingSlider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                ratingLabel.setText("Rating: " + (progress + 1));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    public void sendReview(View view) {
        String reviewText = reviewBody.getText().toString().trim();
        int rating = ratingSlider.getProgress() + 1;

        if (reviewText.isEmpty()) {
            reviewBody.setError("Review cannot be empty!");
            return;
        }

        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                JsonObject json = new JsonObject();
                json.addProperty("reviewText", reviewText);
                json.addProperty("rating", rating);

                String url = SEND_REVIEW_URL + ownerId + "/" + feedBackOwnerId;

               // System.out.println(json);
                String response = RestOperations.sendPost(url, json.toString());

                handler.post(() -> {
                    if (!response.equals("Error") && !response.isEmpty()) {
                        finish();
                    }
                });
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    public void backToChat(View view) {
        finish();
    }
}