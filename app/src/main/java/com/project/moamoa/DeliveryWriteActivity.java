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

    EditText edtCategory, edtRestaurantName, edtFoodName, edtPrice, edtFoodSize;
    EditText edtTaste, edtMaxPeople, edtRegion, edtDivideMethod, edtAccount;
    Button btnSubmit, btnCancel;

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

        edtCategory = findViewById(R.id.edtDeliveryCategory);
        edtRestaurantName = findViewById(R.id.edtRestaurantName);
        edtFoodName = findViewById(R.id.edtFoodName);
        edtPrice = findViewById(R.id.edtDeliveryPrice);
        edtFoodSize = findViewById(R.id.edtFoodSize);
        edtTaste = findViewById(R.id.edtTaste);
        edtMaxPeople = findViewById(R.id.edtDeliveryMaxPeople);
        edtRegion = findViewById(R.id.edtDeliveryRegion);
        edtDivideMethod = findViewById(R.id.edtDeliveryDivideMethod);
        edtAccount = findViewById(R.id.edtDeliveryAccount);

        btnSubmit = findViewById(R.id.btnDeliverySubmit);
        btnCancel = findViewById(R.id.btnDeliveryCancel);

        btnSubmit.setOnClickListener(v -> submitDelivery());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void submitDelivery() {
        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "로그인이 필요합니다.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String category = edtCategory.getText().toString().trim();
        String restaurantName = edtRestaurantName.getText().toString().trim();
        String foodName = edtFoodName.getText().toString().trim();
        String priceText = edtPrice.getText().toString().trim();
        String foodSize = edtFoodSize.getText().toString().trim();
        String taste = edtTaste.getText().toString().trim();
        String maxPeopleText = edtMaxPeople.getText().toString().trim();
        String region = edtRegion.getText().toString().trim();
        String divideMethod = edtDivideMethod.getText().toString().trim();
        String account = edtAccount.getText().toString().trim();

        if (TextUtils.isEmpty(category) || TextUtils.isEmpty(restaurantName)
                || TextUtils.isEmpty(foodName) || TextUtils.isEmpty(priceText)
                || TextUtils.isEmpty(foodSize) || TextUtils.isEmpty(taste)
                || TextUtils.isEmpty(maxPeopleText) || TextUtils.isEmpty(region)
                || TextUtils.isEmpty(divideMethod) || TextUtils.isEmpty(account)) {
            Toast.makeText(this, "필수 정보를 모두 입력하세요.", Toast.LENGTH_SHORT).show();
            return;
        }

        int price;
        int maxPeople;

        try {
            price = Integer.parseInt(priceText);
            maxPeople = Integer.parseInt(maxPeopleText);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "가격과 모집 인원은 숫자로 입력하세요.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (maxPeople < 2) {
            Toast.makeText(this, "모집 인원은 최소 2명 이상이어야 합니다.", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = auth.getCurrentUser().getUid();
        String email = auth.getCurrentUser().getEmail();

        Map<String, Object> data = new HashMap<>();
        data.put("type", "delivery");
        data.put("category", category);
        data.put("restaurantName", restaurantName);
        data.put("foodName", foodName);
        data.put("price", price);
        data.put("foodSize", foodSize);
        data.put("taste", taste);
        data.put("maxPeople", maxPeople);
        data.put("currentPeople", 1);
        data.put("region", region);
        data.put("divideMethod", divideMethod);
        data.put("account", account);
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
                            .set(participant);

                    Toast.makeText(this, "배달비 공유가 등록되었습니다.", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "등록 실패: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}