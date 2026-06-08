package com.project.moamoa;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class ReviewListActivity extends AppCompatActivity {

    TextView tvBack, tvTitle;
    ListView listView;

    FirebaseFirestore db;
    List<String> reviewDataList = new ArrayList<>();
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_post_list);

        db = FirebaseFirestore.getInstance();

        tvBack = findViewById(R.id.tv_back);
        tvTitle = findViewById(R.id.tv_title);
        tvTitle.setText("리뷰 목록");

        tvBack.setOnClickListener(v -> finish());

        loadReviews();
    }

    private void loadReviews() {
        db.collection("reviews")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    reviewDataList.clear();
                    if (queryDocumentSnapshots.isEmpty()) {
                        reviewDataList.add("등록된 리뷰가 없습니다.");
                    } else {
                        queryDocumentSnapshots.forEach(document -> {
                            String targetEmail = document.getString("targetEmail");
                            String writerEmail = document.getString("writerEmail");
                            String content = document.getString("content");
                            Long scoreLong = document.getLong("score");
                            int score = scoreLong == null ? 0 : scoreLong.intValue();

                            reviewDataList.add("개설자: " + safeText(targetEmail) +
                                    "\n작성자: " + safeText(writerEmail) +
                                    "\n별점: " + makeStar(score) + " (" + score + "점)" +
                                    "\n내용: " + safeText(content));
                        });
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "리뷰 조회 실패: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private String makeStar(int score) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < score; i++) builder.append("★");
        for (int i = score; i < 5; i++) builder.append("☆");
        return builder.toString();
    }

    private String safeText(String value) {
        return (value == null || value.trim().isEmpty()) ? "없음" : value;
    }
}