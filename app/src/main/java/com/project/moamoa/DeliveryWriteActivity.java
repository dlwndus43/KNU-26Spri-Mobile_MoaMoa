package com.project.moamoa;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class DeliveryWriteActivity extends AppCompatActivity {

    EditText edtRestaurantName, edtFoodName, edtDeliveryCategory, edtDeliveryPrice;
    EditText edtDeliveryMaxPeople, edtDeliveryRegion, edtBankName, edtAccountNumber, edtDeliveryDescription;

    Button btnDeliverySubmit, btnDeliveryWriteBack;

    FirebaseAuth auth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_delivery_write);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.deliveryWriteMain), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        edtRestaurantName = findViewById(R.id.edtRestaurantName);
        edtFoodName = findViewById(R.id.edtFoodName);
        edtDeliveryCategory = findViewById(R.id.edtDeliveryCategory);
        edtDeliveryPrice = findViewById(R.id.edtDeliveryPrice);
        edtDeliveryMaxPeople = findViewById(R.id.edtDeliveryMaxPeople);
        edtDeliveryRegion = findViewById(R.id.edtDeliveryRegion);
        edtBankName = findViewById(R.id.edtBankName);
        edtAccountNumber = findViewById(R.id.edtAccountNumber);
        edtDeliveryDescription = findViewById(R.id.edtDeliveryDescription);

        btnDeliverySubmit = findViewById(R.id.btnDeliverySubmit);
        btnDeliveryWriteBack = findViewById(R.id.btnDeliveryWriteBack);

        btnDeliverySubmit.setOnClickListener(v -> submitDelivery());
        btnDeliveryWriteBack.setOnClickListener(v -> finish());
    }

    private void submitDelivery() {
        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "로그인이 필요합니다.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String restaurantName = edtRestaurantName.getText().toString().trim();
        String foodName = edtFoodName.getText().toString().trim();
        String category = edtDeliveryCategory.getText().toString().trim();
        String priceText = edtDeliveryPrice.getText().toString().trim();
        String maxPeopleText = edtDeliveryMaxPeople.getText().toString().trim();
        String region = edtDeliveryRegion.getText().toString().trim();
        String bankName = edtBankName.getText().toString().trim();
        String accountNumber = edtAccountNumber.getText().toString().trim();
        String description = edtDeliveryDescription.getText().toString().trim();

        if (TextUtils.isEmpty(restaurantName)) {
            Toast.makeText(this, "음식점명을 입력하세요.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(foodName)) {
            Toast.makeText(this, "음식명을 입력하세요.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(category)) {
            Toast.makeText(this, "카테고리를 입력하세요.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(priceText)) {
            Toast.makeText(this, "총 금액을 입력하세요.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(maxPeopleText)) {
            Toast.makeText(this, "모집 인원을 입력하세요.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(region)) {
            Toast.makeText(this, "지역을 입력하세요.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(bankName)) {
            Toast.makeText(this, "은행명을 입력하세요.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(accountNumber)) {
            Toast.makeText(this, "계좌번호를 입력하세요.", Toast.LENGTH_SHORT).show();
            return;
        }

        int price;
        int maxPeople;

        try {
            price = Integer.parseInt(priceText);
            maxPeople = Integer.parseInt(maxPeopleText);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "총 금액과 모집 인원은 숫자로 입력하세요.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (price <= 0) {
            Toast.makeText(this, "총 금액은 1원 이상 입력하세요.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (maxPeople < 2) {
            Toast.makeText(this, "모집 인원은 최소 2명 이상이어야 합니다.", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = auth.getCurrentUser().getUid();
        String email = auth.getCurrentUser().getEmail();

        String account = bankName + " " + accountNumber;

        Map<String, Object> data = new HashMap<>();
        data.put("type", "delivery");
        data.put("category", category);
        data.put("restaurantName", restaurantName);
        data.put("foodName", foodName);
        data.put("price", price);
        data.put("maxPeople", maxPeople);
        data.put("currentPeople", 1);
        data.put("region", region);
        data.put("bankName", bankName);
        data.put("accountNumber", accountNumber);
        data.put("account", account);
        data.put("description", description);
        data.put("foodSize", "상세 설명 참고");
        data.put("taste", "상세 설명 참고");
        data.put("divideMethod", "배달 후 1/n 정산");
        data.put("ownerUid", uid);
        data.put("ownerEmail", email);
        data.put("status", "open");
        data.put("createdAt", FieldValue.serverTimestamp());

        db.collection("deliveries")
                .add(data)
                .addOnSuccessListener(documentReference -> {
                    Map<String, Object> participant = new HashMap<>();
                    participant.put("uid", uid);
                    participant.put("email", email);
                    participant.put("paid", false);
                    participant.put("joinedAt", FieldValue.serverTimestamp());

                    db.collection("deliveries")
                            .document(documentReference.getId())
                            .collection("participants")
                            .document(uid)
                            .set(participant)
                            .addOnSuccessListener(unused -> {
                                Toast.makeText(this, "배달비 공유가 등록되었습니다.", Toast.LENGTH_SHORT).show();
                                finish();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "참여자 정보 저장 실패: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "등록 실패: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}