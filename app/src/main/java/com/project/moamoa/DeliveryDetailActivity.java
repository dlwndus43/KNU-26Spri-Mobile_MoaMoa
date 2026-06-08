package com.project.moamoa;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class DeliveryDetailActivity extends AppCompatActivity {

    TextView tvDetail;
    TextView tvTitle;
    TextView tvInfo;
    TextView btnBack;
    Button btnJoin;

    FirebaseAuth auth;
    FirebaseFirestore db;

    String deliveryId;
    String ownerUid;
    String status;
    int currentPeople;
    int maxPeople;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_post_detail);

        // 루트 뷰 ID가 없어서 에러를 내던 Insets 코드는 주석 처리 (앱 실행에 지장 없음)
        /*
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.deliveryDetailMain), ...);
        */

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        tvDetail = findViewById(R.id.tv_detail_content);
        tvTitle = findViewById(R.id.tv_detail_title);
        tvInfo = findViewById(R.id.tv_detail_info);
        btnBack = findViewById(R.id.tv_back);

        btnJoin = findViewById(R.id.btn_open_chat);
        btnJoin.setText("배달비 1/n 참여하기");

        deliveryId = getIntent().getStringExtra("deliveryId");

        if (deliveryId == null) {
            Toast.makeText(this, "잘못된 접근입니다.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        btnJoin.setOnClickListener(v -> joinDelivery());
        btnBack.setOnClickListener(v -> finish());

        loadDetail();
    }

    private void loadDetail() {
        db.collection("deliveries")
                .document(deliveryId)
                .get()
                .addOnSuccessListener(document -> {
                    if (!document.exists()) {
                        Toast.makeText(this, "삭제된 배달비 공유입니다.", Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }

                    String category = document.getString("category");
                    String restaurantName = document.getString("restaurantName");
                    String foodName = document.getString("foodName");
                    String foodSize = document.getString("foodSize");
                    String taste = document.getString("taste");
                    String region = document.getString("region");
                    String divideMethod = document.getString("divideMethod");
                    String account = document.getString("account");

                    ownerUid = document.getString("ownerUid");
                    status = document.getString("status");

                    Long priceLong = document.getLong("price");
                    Long currentLong = document.getLong("currentPeople");
                    Long maxLong = document.getLong("maxPeople");

                    int price = priceLong == null ? 0 : priceLong.intValue();
                    currentPeople = currentLong == null ? 0 : currentLong.intValue();
                    maxPeople = maxLong == null ? 0 : maxLong.intValue();

                    // 화면 상단 제목과 정보 영역도 예쁘게 채워주기
                    tvTitle.setText(foodName + " 같이 드실 분!");
                    tvInfo.setText(category + " | " + region);

                    tvDetail.setText(
                            "배달비 공유 상세\n\n" +
                                    "음식점: " + restaurantName + "\n" +
                                    "가격: " + price + "원\n" +
                                    "음식량/크기: " + foodSize + "\n" +
                                    "맛 정보: " + taste + "\n" +
                                    "모집 인원: " + currentPeople + " / " + maxPeople + "명\n" +
                                    "분배 방식: " + divideMethod + "\n" +
                                    "계좌: " + account + "\n" +
                                    "상태: " + status
                    );
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "상세 조회 실패: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void joinDelivery() {
        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "로그인이 필요합니다.", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = auth.getCurrentUser().getUid();
        String email = auth.getCurrentUser().getEmail();

        if (uid.equals(ownerUid)) {
            Toast.makeText(this, "본인이 만든 배달비 공유입니다.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!"open".equals(status)) {
            Toast.makeText(this, "참여할 수 없는 배달비 공유입니다.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentPeople >= maxPeople) {
            Toast.makeText(this, "모집 인원이 가득 찼습니다.", Toast.LENGTH_SHORT).show();
            return;
        }

        DocumentReference deliveryRef = db.collection("deliveries").document(deliveryId);
        DocumentReference participantRef = deliveryRef.collection("participants").document(uid);

        db.runTransaction(transaction -> {
            com.google.firebase.firestore.DocumentSnapshot deliverySnapshot = transaction.get(deliveryRef);

            if (!deliverySnapshot.exists()) {
                throw new RuntimeException("삭제된 배달비 공유입니다.");
            }

            String nowStatus = deliverySnapshot.getString("status");
            Long nowCurrentLong = deliverySnapshot.getLong("currentPeople");
            Long nowMaxLong = deliverySnapshot.getLong("maxPeople");

            int nowCurrent = nowCurrentLong == null ? 0 : nowCurrentLong.intValue();
            int nowMax = nowMaxLong == null ? 0 : nowMaxLong.intValue();

            if (!"open".equals(nowStatus)) {
                throw new RuntimeException("참여할 수 없는 배달비 공유입니다.");
            }

            if (nowCurrent >= nowMax) {
                throw new RuntimeException("모집 인원이 가득 찼습니다.");
            }

            com.google.firebase.firestore.DocumentSnapshot participantSnapshot = transaction.get(participantRef);

            if (participantSnapshot.exists()) {
                throw new RuntimeException("이미 참여한 배달비 공유입니다.");
            }

            java.util.Map<String, Object> participant = new java.util.HashMap<>();
            participant.put("uid", uid);
            participant.put("email", email);
            participant.put("paid", false);
            participant.put("joinedAt", com.google.firebase.firestore.FieldValue.serverTimestamp());

            transaction.set(participantRef, participant);
            transaction.update(deliveryRef, "currentPeople", nowCurrent + 1);

            if (nowCurrent + 1 >= nowMax) {
                transaction.update(deliveryRef, "status", "full");
            }

            return null;
        }).addOnSuccessListener(unused -> {
            Toast.makeText(this, "참여 완료", Toast.LENGTH_SHORT).show();
            loadDetail();
        }).addOnFailureListener(e ->
                Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}