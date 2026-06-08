package com.project.moamoa;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class ReviewWriteActivity extends AppCompatActivity {

    EditText etTargetEmail, etScore, etContent;
    Button btnSubmit;
    TextView btnCancel;

    FirebaseAuth auth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_post);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etTargetEmail = findViewById(R.id.et_product_name);
        etScore = findViewById(R.id.et_estimated_price);
        etContent = findViewById(R.id.et_post_content);

        findViewById(R.id.rg_category_main).setVisibility(View.GONE);
        findViewById(R.id.et_quantity).setVisibility(View.GONE);
        findViewById(R.id.et_max_people).setVisibility(View.GONE);
        findViewById(R.id.et_distribution_method).setVisibility(View.GONE);
        findViewById(R.id.et_location).setVisibility(View.GONE);
        findViewById(R.id.iv_upload_image).setVisibility(View.GONE);

        etTargetEmail.setHint("대상 이메일 입력");
        etScore.setHint("별점 (1~5점)");

        btnSubmit = findViewById(R.id.btn_upload);
        btnSubmit.setText("리뷰 등록하기");
        btnCancel = findViewById(R.id.tv_back);

        btnSubmit.setOnClickListener(v -> submitReview());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void submitReview() {
        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "로그인이 필요합니다.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String targetEmail = etTargetEmail.getText().toString().trim();
        String scoreText = etScore.getText().toString().trim();
        String content = etContent.getText().toString().trim();

        if (TextUtils.isEmpty(targetEmail) || TextUtils.isEmpty(scoreText) || TextUtils.isEmpty(content)) {
            Toast.makeText(this, "필수 정보를 모두 입력하세요.", Toast.LENGTH_SHORT).show();
            return;
        }

        int score;
        try {
            score = Integer.parseInt(scoreText);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "별점은 숫자로 입력하세요.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (score < 1 || score > 5) {
            Toast.makeText(this, "별점은 1점부터 5점까지 입력하세요.", Toast.LENGTH_SHORT).show();
            return;
        }

        String writerUid = auth.getCurrentUser().getUid();
        String writerEmail = auth.getCurrentUser().getEmail();

        if (targetEmail.equals(writerEmail)) {
            Toast.makeText(this, "자기 자신에게 리뷰를 작성할 수 없습니다.", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("users")
                .whereEqualTo("email", targetEmail)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots.isEmpty()) {
                        Toast.makeText(this, "해당 이메일의 사용자를 찾을 수 없습니다.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String targetUid = queryDocumentSnapshots.getDocuments().get(0).getId();

                    Map<String, Object> review = new HashMap<>();
                    review.put("targetUid", targetUid);
                    review.put("targetEmail", targetEmail);
                    review.put("writerUid", writerUid);
                    review.put("writerEmail", writerEmail);
                    review.put("score", score);
                    review.put("content", content);
                    review.put("createdAt", FieldValue.serverTimestamp());

                    db.collection("reviews")
                            .add(review)
                            .addOnSuccessListener(documentReference -> {
                                Toast.makeText(this, "리뷰가 등록되었습니다.", Toast.LENGTH_SHORT).show();
                                finish();
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, "리뷰 등록 실패: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "사용자 조회 실패: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}