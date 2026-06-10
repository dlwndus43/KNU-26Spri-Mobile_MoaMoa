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
    Button btnReviewListBack;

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
        btnReviewListBack = findViewById(R.id.btnReviewListBack);

        btnReviewListBack.setOnClickListener(v -> finish());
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
                        emptyText.setTextColor(0xFF888888);
                        emptyText.setGravity(Gravity.CENTER);
                        emptyText.setPadding(0, 50, 0, 50);
                        reviewListLayout.addView(emptyText);
                        return;
                    }

                    queryDocumentSnapshots.forEach(document -> {
                        String targetEmail = safeText(document.getString("targetEmail"));
                        String writerEmail = safeText(document.getString("writerEmail"));
                        String content = safeText(document.getString("content"));

                        Long scoreLong = document.getLong("score");
                        int score = scoreLong == null ? 0 : scoreLong.intValue();

                        TextView reviewView = new TextView(this);
                        reviewView.setText(
                                "파티 개설자: " + targetEmail + "\n" +
                                        "작성자: " + writerEmail + "\n" +
                                        "별점: " + makeStar(score) + " (" + score + "점)\n" +
                                        "내용: " + content
                        );
                        reviewView.setTextSize(15);
                        reviewView.setTextColor(0xFF000000);
                        reviewView.setBackgroundColor(0xFFF5F5F5);
                        reviewView.setPadding(25, 25, 25, 25);
                        reviewView.setLineSpacing(4, 1);

                        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                        );
                        params.setMargins(0, 0, 0, 18);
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