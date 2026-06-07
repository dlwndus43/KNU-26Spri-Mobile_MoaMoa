package com.project.moamoa;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

public class ReviewListActivity extends AppCompatActivity {

    LinearLayout reviewListLayout;
    Button btnBack;

    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_review_list);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.reviewListMain), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();

        reviewListLayout = findViewById(R.id.reviewListLayout);
        btnBack = findViewById(R.id.btnReviewListBack);

        btnBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadReviews();
    }

    private void loadReviews() {
        reviewListLayout.removeAllViews();

        db.collection("reviews")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots.isEmpty()) {
                        TextView emptyText = new TextView(this);
                        emptyText.setText("등록된 리뷰가 없습니다.");
                        emptyText.setTextSize(16);
                        emptyText.setGravity(Gravity.CENTER);
                        emptyText.setPadding(0, 40, 0, 40);
                        reviewListLayout.addView(emptyText);
                        return;
                    }

                    queryDocumentSnapshots.forEach(document -> {
                        String targetEmail = document.getString("targetEmail");
                        String writerEmail = document.getString("writerEmail");
                        String content = document.getString("content");

                        Long scoreLong = document.getLong("score");
                        int score = scoreLong == null ? 0 : scoreLong.intValue();

                        TextView reviewView = new TextView(this);
                        reviewView.setText(
                                "파티 개설자: " + safeText(targetEmail) + "\n" +
                                        "작성자: " + safeText(writerEmail) + "\n" +
                                        "별점: " + makeStar(score) + " (" + score + "점)\n" +
                                        "내용: " + safeText(content)
                        );
                        reviewView.setTextSize(16);
                        reviewView.setPadding(20, 20, 20, 20);

                        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                        );
                        params.setMargins(0, 0, 0, 16);
                        reviewView.setLayoutParams(params);

                        reviewListLayout.addView(reviewView);
                    });
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "리뷰 조회 실패: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private String makeStar(int score) {
        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < score; i++) {
            builder.append("★");
        }

        for (int i = score; i < 5; i++) {
            builder.append("☆");
        }

        return builder.toString();
    }

    private String safeText(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "없음";
        }

        return value;
    }
}