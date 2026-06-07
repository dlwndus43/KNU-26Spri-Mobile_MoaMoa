package com.project.moamoa;

import android.content.Intent;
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

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class MyPageActivity extends AppCompatActivity {

    TextView tvUserInfo;
    LinearLayout myGroupBuyLayout, myDeliveryLayout, myReviewLayout;
    Button btnCommunity, btnBack;

    FirebaseAuth auth;
    FirebaseFirestore db;

    String uid;
    String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_my_page);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.myPageMain), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "로그인이 필요합니다.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        uid = auth.getCurrentUser().getUid();
        email = auth.getCurrentUser().getEmail();

        tvUserInfo = findViewById(R.id.tvUserInfo);
        myGroupBuyLayout = findViewById(R.id.myGroupBuyLayout);
        myDeliveryLayout = findViewById(R.id.myDeliveryLayout);
        myReviewLayout = findViewById(R.id.myReviewLayout);

        btnCommunity = findViewById(R.id.btnMyPageCommunity);
        btnBack = findViewById(R.id.btnMyPageBack);

        btnCommunity.setOnClickListener(v ->
                startActivity(new Intent(MyPageActivity.this, CommunityActivity.class)));

        btnBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (auth != null && auth.getCurrentUser() != null) {
            loadAllData();
        }
    }

    private void loadAllData() {
        loadUserInfo();
        loadMyGroupBuys();
        loadMyDeliveries();
        loadMyReviews();
    }

    private void loadUserInfo() {
        db.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(document -> {
                    if (!document.exists()) {
                        tvUserInfo.setText("이메일: " + email + "\n회원 정보 없음");
                        return;
                    }

                    String nickname = document.getString("nickname");
                    String region = document.getString("region");

                    Double reviewScoreDouble = document.getDouble("reviewScore");
                    Long partyCountLong = document.getLong("partyCount");

                    double reviewScore = reviewScoreDouble == null ? 0.0 : reviewScoreDouble;
                    int partyCount = partyCountLong == null ? 0 : partyCountLong.intValue();

                    tvUserInfo.setText(
                            "내 정보\n\n" +
                                    "이메일: " + email + "\n" +
                                    "닉네임: " + safeText(nickname) + "\n" +
                                    "지역: " + safeText(region) + "\n" +
                                    "누적 파티 횟수: " + partyCount + "회\n" +
                                    "평균 리뷰 점수: " + reviewScore
                    );
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "회원 정보 조회 실패: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void loadMyGroupBuys() {
        myGroupBuyLayout.removeAllViews();

        db.collection("group_buys")
                .whereEqualTo("ownerUid", uid)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots.isEmpty()) {
                        addEmptyText(myGroupBuyLayout, "내가 등록한 공동구매가 없습니다.");
                        return;
                    }

                    queryDocumentSnapshots.forEach(document -> {
                        String partyId = document.getId();
                        String category = document.getString("category");
                        String title = document.getString("title");
                        String status = document.getString("status");
                        String region = document.getString("region");

                        Long currentPeopleLong = document.getLong("currentPeople");
                        Long maxPeopleLong = document.getLong("maxPeople");

                        int currentPeople = currentPeopleLong == null ? 0 : currentPeopleLong.intValue();
                        int maxPeople = maxPeopleLong == null ? 0 : maxPeopleLong.intValue();

                        Button itemButton = new Button(this);
                        itemButton.setAllCaps(false);
                        itemButton.setText(
                                "[" + safeText(category) + "] " + safeText(title) + "\n" +
                                        currentPeople + " / " + maxPeople + "명\n" +
                                        "지역: " + safeText(region) + " / 상태: " + safeText(status)
                        );

                        itemButton.setOnClickListener(v -> {
                            Intent intent = new Intent(MyPageActivity.this, GroupBuyDetailActivity.class);
                            intent.putExtra("partyId", partyId);
                            startActivity(intent);
                        });

                        myGroupBuyLayout.addView(itemButton, makeButtonParams());
                    });
                })
                .addOnFailureListener(e ->
                        addEmptyText(myGroupBuyLayout, "공동구매 조회 실패: " + e.getMessage()));
    }

    private void loadMyDeliveries() {
        myDeliveryLayout.removeAllViews();

        db.collection("deliveries")
                .whereEqualTo("ownerUid", uid)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots.isEmpty()) {
                        addEmptyText(myDeliveryLayout, "내가 등록한 배달비 공유가 없습니다.");
                        return;
                    }

                    queryDocumentSnapshots.forEach(document -> {
                        String deliveryId = document.getId();
                        String category = document.getString("category");
                        String restaurantName = document.getString("restaurantName");
                        String foodName = document.getString("foodName");
                        String status = document.getString("status");
                        String region = document.getString("region");

                        Long currentPeopleLong = document.getLong("currentPeople");
                        Long maxPeopleLong = document.getLong("maxPeople");

                        int currentPeople = currentPeopleLong == null ? 0 : currentPeopleLong.intValue();
                        int maxPeople = maxPeopleLong == null ? 0 : maxPeopleLong.intValue();

                        Button itemButton = new Button(this);
                        itemButton.setAllCaps(false);
                        itemButton.setText(
                                "[" + safeText(category) + "] " + safeText(restaurantName) + "\n" +
                                        safeText(foodName) + "\n" +
                                        currentPeople + " / " + maxPeople + "명\n" +
                                        "지역: " + safeText(region) + " / 상태: " + safeText(status)
                        );

                        itemButton.setOnClickListener(v -> {
                            Intent intent = new Intent(MyPageActivity.this, DeliveryDetailActivity.class);
                            intent.putExtra("deliveryId", deliveryId);
                            startActivity(intent);
                        });

                        myDeliveryLayout.addView(itemButton, makeButtonParams());
                    });
                })
                .addOnFailureListener(e ->
                        addEmptyText(myDeliveryLayout, "배달비 공유 조회 실패: " + e.getMessage()));
    }

    private void loadMyReviews() {
        myReviewLayout.removeAllViews();

        db.collection("reviews")
                .whereEqualTo("targetUid", uid)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots.isEmpty()) {
                        addEmptyText(myReviewLayout, "내가 받은 리뷰가 없습니다.");
                        return;
                    }

                    queryDocumentSnapshots.forEach(document -> {
                        String writerEmail = document.getString("writerEmail");
                        String content = document.getString("content");

                        Long scoreLong = document.getLong("score");
                        int score = scoreLong == null ? 0 : scoreLong.intValue();

                        TextView reviewView = new TextView(this);
                        reviewView.setText(
                                "작성자: " + safeText(writerEmail) + "\n" +
                                        "별점: " + makeStar(score) + " (" + score + "점)\n" +
                                        "내용: " + safeText(content)
                        );
                        reviewView.setTextSize(15);
                        reviewView.setPadding(20, 20, 20, 20);

                        myReviewLayout.addView(reviewView, makeButtonParams());
                    });
                })
                .addOnFailureListener(e ->
                        addEmptyText(myReviewLayout, "리뷰 조회 실패: " + e.getMessage()));
    }

    private void addEmptyText(LinearLayout layout, String text) {
        TextView emptyText = new TextView(this);
        emptyText.setText(text);
        emptyText.setTextSize(15);
        emptyText.setGravity(Gravity.CENTER);
        emptyText.setPadding(0, 20, 0, 20);
        layout.addView(emptyText);
    }

    private LinearLayout.LayoutParams makeButtonParams() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, 12);
        return params;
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