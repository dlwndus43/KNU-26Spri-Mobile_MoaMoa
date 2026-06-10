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
    Button btnMyPageBack, btnMyPageCommunity;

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

        btnMyPageBack = findViewById(R.id.btnMyPageBack);
        btnMyPageCommunity = findViewById(R.id.btnMyPageCommunity);

        btnMyPageBack.setOnClickListener(v -> finish());

        btnMyPageCommunity.setOnClickListener(v -> {
            Intent intent = new Intent(MyPageActivity.this, CommunityActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAllData();
    }

    private void loadAllData() {
        myGroupBuyLayout.removeAllViews();
        myDeliveryLayout.removeAllViews();
        myReviewLayout.removeAllViews();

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
                        tvUserInfo.setText(
                                "이메일: " + safeText(email) + "\n" +
                                        "닉네임: 없음\n" +
                                        "지역: 없음"
                        );
                        return;
                    }

                    String nickname = safeText(document.getString("nickname"));
                    String region = safeText(document.getString("region"));

                    tvUserInfo.setText(
                            "이메일: " + safeText(email) + "\n" +
                                    "닉네임: " + nickname + "\n" +
                                    "지역: " + region
                    );
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "사용자 정보 조회 실패: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void loadMyGroupBuys() {
        db.collection("group_buys")
                .whereEqualTo("ownerUid", uid)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots.isEmpty()) {
                        myGroupBuyLayout.addView(makeEmptyText("등록한 공동구매가 없습니다."));
                        return;
                    }

                    queryDocumentSnapshots.forEach(document -> {
                        String id = document.getId();

                        String title = safeText(document.getString("title"));
                        String category = safeText(document.getString("category"));
                        String region = safeText(document.getString("region"));
                        String status = safeText(document.getString("status"));

                        Long priceLong = document.getLong("price");
                        Long currentPeopleLong = document.getLong("currentPeople");
                        Long maxPeopleLong = document.getLong("maxPeople");

                        int price = priceLong == null ? 0 : priceLong.intValue();
                        int currentPeople = currentPeopleLong == null ? 0 : currentPeopleLong.intValue();
                        int maxPeople = maxPeopleLong == null ? 0 : maxPeopleLong.intValue();

                        Button itemButton = makeItemButton(
                                "[" + category + "] " + title + "\n" +
                                        price + "원 / " + currentPeople + "명 참여 / 최대 " + maxPeople + "명\n" +
                                        "지역: " + region + " / 상태: " + statusText(status)
                        );

                        itemButton.setOnClickListener(v -> {
                            Intent intent = new Intent(MyPageActivity.this, GroupBuyDetailActivity.class);
                            intent.putExtra("partyId", id);
                            startActivity(intent);
                        });

                        myGroupBuyLayout.addView(itemButton);
                    });
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "공동구매 조회 실패: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void loadMyDeliveries() {
        db.collection("deliveries")
                .whereEqualTo("ownerUid", uid)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots.isEmpty()) {
                        myDeliveryLayout.addView(makeEmptyText("등록한 배달비 공유가 없습니다."));
                        return;
                    }

                    queryDocumentSnapshots.forEach(document -> {
                        String id = document.getId();

                        String category = safeText(document.getString("category"));
                        String restaurantName = safeText(document.getString("restaurantName"));
                        String foodName = safeText(document.getString("foodName"));
                        String region = safeText(document.getString("region"));
                        String status = safeText(document.getString("status"));

                        Long priceLong = document.getLong("price");
                        Long currentPeopleLong = document.getLong("currentPeople");
                        Long maxPeopleLong = document.getLong("maxPeople");

                        int price = priceLong == null ? 0 : priceLong.intValue();
                        int currentPeople = currentPeopleLong == null ? 0 : currentPeopleLong.intValue();
                        int maxPeople = maxPeopleLong == null ? 0 : maxPeopleLong.intValue();

                        Button itemButton = makeItemButton(
                                "[" + category + "] " + restaurantName + "\n" +
                                        foodName + " / " + price + "원\n" +
                                        currentPeople + "명 참여 / 최대 " + maxPeople + "명\n" +
                                        "지역: " + region + " / 상태: " + statusText(status)
                        );

                        itemButton.setOnClickListener(v -> {
                            Intent intent = new Intent(MyPageActivity.this, DeliveryDetailActivity.class);
                            intent.putExtra("deliveryId", id);
                            startActivity(intent);
                        });

                        myDeliveryLayout.addView(itemButton);
                    });
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "배달비 공유 조회 실패: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void loadMyReviews() {
        db.collection("reviews")
                .whereEqualTo("targetUid", uid)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots.isEmpty()) {
                        myReviewLayout.addView(makeEmptyText("받은 리뷰가 없습니다."));
                        return;
                    }

                    queryDocumentSnapshots.forEach(document -> {
                        String writerEmail = safeText(document.getString("writerEmail"));
                        String content = safeText(document.getString("content"));

                        Long scoreLong = document.getLong("score");
                        int score = scoreLong == null ? 0 : scoreLong.intValue();

                        TextView reviewView = new TextView(this);
                        reviewView.setText(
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

                        myReviewLayout.addView(reviewView);
                    });
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "리뷰 조회 실패: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private TextView makeEmptyText(String text) {
        TextView emptyText = new TextView(this);
        emptyText.setText(text);
        emptyText.setTextSize(15);
        emptyText.setTextColor(0xFF888888);
        emptyText.setGravity(Gravity.CENTER);
        emptyText.setPadding(0, 25, 0, 25);
        return emptyText;
    }

    private Button makeItemButton(String text) {
        Button itemButton = new Button(this);
        itemButton.setAllCaps(false);
        itemButton.setText(text);
        itemButton.setTextSize(15);
        itemButton.setTextColor(0xFF000000);
        itemButton.setGravity(Gravity.CENTER_VERTICAL);
        itemButton.setBackgroundColor(0xFFF5F5F5);
        itemButton.setPadding(25, 20, 25, 20);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, 18);
        itemButton.setLayoutParams(params);

        return itemButton;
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

    private String statusText(String value) {
        if ("open".equals(value)) {
            return "모집 중";
        }

        if ("full".equals(value)) {
            return "모집 완료";
        }

        if ("closed".equals(value)) {
            return "마감";
        }

        return safeText(value);
    }
}