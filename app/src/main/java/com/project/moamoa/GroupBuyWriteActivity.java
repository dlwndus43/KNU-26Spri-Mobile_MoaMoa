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

public class GroupBuyWriteActivity extends AppCompatActivity {

    EditText edtTitle, edtCategory, edtPrice, edtMaxPeople, edtRegion, edtDescription;
    Button btnSubmit, btnBack;

    FirebaseAuth auth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_group_buy_write);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.groupBuyWriteMain), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        edtTitle = findViewById(R.id.edtTitle);
        edtCategory = findViewById(R.id.edtCategory);
        edtPrice = findViewById(R.id.edtPrice);
        edtMaxPeople = findViewById(R.id.edtMaxPeople);
        edtRegion = findViewById(R.id.edtRegion);
        edtDescription = findViewById(R.id.edtDescription);

        btnSubmit = findViewById(R.id.btnSubmit);
        btnBack = findViewById(R.id.btnBack);

        btnSubmit.setOnClickListener(v -> submitGroupBuy());
        btnBack.setOnClickListener(v -> finish());
    }

    private void submitGroupBuy() {
        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "로그인이 필요합니다.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String title = edtTitle.getText().toString().trim();
        String category = edtCategory.getText().toString().trim();
        String priceText = edtPrice.getText().toString().trim();
        String maxPeopleText = edtMaxPeople.getText().toString().trim();
        String region = edtRegion.getText().toString().trim();
        String description = edtDescription.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            Toast.makeText(this, "제품명을 입력하세요.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(category)) {
            Toast.makeText(this, "카테고리를 입력하세요.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(priceText)) {
            Toast.makeText(this, "가격을 입력하세요.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(maxPeopleText)) {
            Toast.makeText(this, "모집 인원을 입력하세요.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(region)) {
            Toast.makeText(this, "분배 지역을 입력하세요.", Toast.LENGTH_SHORT).show();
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

        if (price <= 0) {
            Toast.makeText(this, "가격은 1원 이상 입력하세요.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (maxPeople < 2) {
            Toast.makeText(this, "모집 인원은 최소 2명 이상이어야 합니다.", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = auth.getCurrentUser().getUid();
        String email = auth.getCurrentUser().getEmail();

        Map<String, Object> data = new HashMap<>();
        data.put("type", "group_buy");
        data.put("category", category);
        data.put("title", title);
        data.put("price", price);
        data.put("maxPeople", maxPeople);
        data.put("currentPeople", 1);
        data.put("region", region);
        data.put("description", description);
        data.put("quantity", "상세 설명 참고");
        data.put("divideMethod", "직접 분배");
        data.put("account", TextUtils.isEmpty(description) ? "만나서 결제" : description);
        data.put("imageUrl", "");
        data.put("productLink", "");
        data.put("ownerUid", uid);
        data.put("ownerEmail", email);
        data.put("status", "open");
        data.put("createdAt", FieldValue.serverTimestamp());

        db.collection("group_buys")
                .add(data)
                .addOnSuccessListener(documentReference -> {
                    Map<String, Object> participant = new HashMap<>();
                    participant.put("uid", uid);
                    participant.put("email", email);
                    participant.put("paid", false);
                    participant.put("joinedAt", FieldValue.serverTimestamp());

                    db.collection("group_buys")
                            .document(documentReference.getId())
                            .collection("participants")
                            .document(uid)
                            .set(participant)
                            .addOnSuccessListener(unused -> {
                                Toast.makeText(this, "공동구매가 등록되었습니다.", Toast.LENGTH_SHORT).show();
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