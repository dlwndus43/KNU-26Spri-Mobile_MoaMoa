package com.project.moamoa;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

public class DeliveryDetailActivity extends AppCompatActivity {

    TextView tvRestaurantName, tvDeliveryWriter, tvFoodName, tvDeliveryCategory;
    TextView tvDeliveryPrice, tvDeliveryPeople, tvDeliveryRegion;
    TextView tvDeliveryAccount, tvDeliveryStatus, tvDeliveryDescription;

    Button btnDeliveryDetailBack, btnDeliveryJoin, btnDeliveryDelete;

    FirebaseAuth auth;
    FirebaseFirestore db;

    String deliveryId;
    String ownerUid;
    String ownerEmail;
    String status;

    int currentPeople;
    int maxPeople;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_delivery_detail);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.deliveryDetailMain), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        tvRestaurantName = findViewById(R.id.tvRestaurantName);
        tvDeliveryWriter = findViewById(R.id.tvDeliveryWriter);
        tvFoodName = findViewById(R.id.tvFoodName);
        tvDeliveryCategory = findViewById(R.id.tvDeliveryCategory);
        tvDeliveryPrice = findViewById(R.id.tvDeliveryPrice);
        tvDeliveryPeople = findViewById(R.id.tvDeliveryPeople);
        tvDeliveryRegion = findViewById(R.id.tvDeliveryRegion);
        tvDeliveryAccount = findViewById(R.id.tvDeliveryAccount);
        tvDeliveryStatus = findViewById(R.id.tvDeliveryStatus);
        tvDeliveryDescription = findViewById(R.id.tvDeliveryDescription);

        btnDeliveryDetailBack = findViewById(R.id.btnDeliveryDetailBack);
        btnDeliveryJoin = findViewById(R.id.btnDeliveryJoin);
        btnDeliveryDelete = findViewById(R.id.btnDeliveryDelete);

        deliveryId = getIntent().getStringExtra("deliveryId");

        if (deliveryId == null) {
            Toast.makeText(this, "잘못된 접근입니다.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        btnDeliveryDetailBack.setOnClickListener(v -> finish());
        btnDeliveryJoin.setOnClickListener(v -> joinDelivery());
        btnDeliveryDelete.setOnClickListener(v -> deleteDelivery());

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

                    String restaurantName = safeText(document.getString("restaurantName"));
                    String foodName = safeText(document.getString("foodName"));
                    String category = safeText(document.getString("category"));
                    String region = safeText(document.getString("region"));
                    String account = safeText(document.getString("account"));
                    String description = safeText(document.getString("description"));
                    String divideMethod = safeText(document.getString("divideMethod"));

                    ownerUid = document.getString("ownerUid");
                    ownerEmail = safeText(document.getString("ownerEmail"));
                    status = safeText(document.getString("status"));

                    Long priceLong = document.getLong("price");
                    Long currentLong = document.getLong("currentPeople");
                    Long maxLong = document.getLong("maxPeople");

                    int price = priceLong == null ? 0 : priceLong.intValue();
                    currentPeople = currentLong == null ? 0 : currentLong.intValue();
                    maxPeople = maxLong == null ? 0 : maxLong.intValue();

                    tvRestaurantName.setText(restaurantName);
                    tvDeliveryWriter.setText("작성자: " + ownerEmail);
                    tvFoodName.setText("음식명: " + foodName);
                    tvDeliveryCategory.setText("카테고리: " + category);
                    tvDeliveryPrice.setText("총 금액: " + price + "원");
                    tvDeliveryPeople.setText("참여 인원: " + currentPeople + " / " + maxPeople + "명");
                    tvDeliveryRegion.setText("지역: " + region);
                    tvDeliveryAccount.setText("계좌 정보: " + account);
                    tvDeliveryStatus.setText("상태: " + statusText(status));

                    tvDeliveryDescription.setText(
                            "상세 설명\n\n" +
                                    description + "\n\n" +
                                    "분배 방식: " + divideMethod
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

    private void deleteDelivery() {
        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "로그인이 필요합니다.", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = auth.getCurrentUser().getUid();

        if (ownerUid == null || !uid.equals(ownerUid)) {
            Toast.makeText(this, "작성자만 삭제할 수 있습니다.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentPeople > 1) {
            Toast.makeText(this, "참여자가 있어 삭제할 수 없습니다.", Toast.LENGTH_SHORT).show();
            return;
        }

        DocumentReference deliveryRef = db.collection("deliveries").document(deliveryId);
        DocumentReference participantRef = deliveryRef.collection("participants").document(uid);

        WriteBatch batch = db.batch();
        batch.delete(participantRef);
        batch.delete(deliveryRef);

        batch.commit()
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "삭제되었습니다.", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "삭제 실패: " + e.getMessage(), Toast.LENGTH_SHORT).show());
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