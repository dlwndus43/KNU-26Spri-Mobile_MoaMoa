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

    EditText edtCategory, edtTitle, edtImageUrl, edtProductLink, edtPrice, edtQuantity;
    EditText edtMaxPeople, edtRegion, edtDivideMethod, edtAccount;
    Button btnSubmit, btnCancel;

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

        edtCategory = findViewById(R.id.edtCategory);
        edtTitle = findViewById(R.id.edtTitle);
        edtImageUrl = findViewById(R.id.edtImageUrl);
        edtProductLink = findViewById(R.id.edtProductLink);
        edtPrice = findViewById(R.id.edtPrice);
        edtQuantity = findViewById(R.id.edtQuantity);
        edtMaxPeople = findViewById(R.id.edtMaxPeople);
        edtRegion = findViewById(R.id.edtRegion);
        edtDivideMethod = findViewById(R.id.edtDivideMethod);
        edtAccount = findViewById(R.id.edtAccount);

        btnSubmit = findViewById(R.id.btnSubmit);
        btnCancel = findViewById(R.id.btnCancel);

        btnSubmit.setOnClickListener(v -> submitGroupBuy());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void submitGroupBuy() {
        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "로그인이 필요합니다.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String category = edtCategory.getText().toString().trim();
        String title = edtTitle.getText().toString().trim();
        String imageUrl = edtImageUrl.getText().toString().trim();
        String productLink = edtProductLink.getText().toString().trim();
        String priceText = edtPrice.getText().toString().trim();
        String quantity = edtQuantity.getText().toString().trim();
        String maxPeopleText = edtMaxPeople.getText().toString().trim();
        String region = edtRegion.getText().toString().trim();
        String divideMethod = edtDivideMethod.getText().toString().trim();
        String account = edtAccount.getText().toString().trim();

        if (TextUtils.isEmpty(category) || TextUtils.isEmpty(title) || TextUtils.isEmpty(priceText)
                || TextUtils.isEmpty(quantity) || TextUtils.isEmpty(maxPeopleText)
                || TextUtils.isEmpty(region) || TextUtils.isEmpty(divideMethod)
                || TextUtils.isEmpty(account)) {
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
        data.put("type", "group_buy");
        data.put("category", category);
        data.put("title", title);
        data.put("imageUrl", imageUrl);
        data.put("productLink", productLink);
        data.put("price", price);
        data.put("quantity", quantity);
        data.put("maxPeople", maxPeople);
        data.put("currentPeople", 1);
        data.put("region", region);
        data.put("divideMethod", divideMethod);
        data.put("account", account);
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
                            .set(participant);

                    Toast.makeText(this, "공동구매가 등록되었습니다.", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "등록 실패: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}