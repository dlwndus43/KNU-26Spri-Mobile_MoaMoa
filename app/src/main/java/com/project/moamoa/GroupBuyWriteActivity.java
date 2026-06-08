package com.project.moamoa;

import android.os.Bundle;
import android.text.TextUtils;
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

public class GroupBuyWriteActivity extends AppCompatActivity {

    EditText etProductName, etQuantity, etPrice, etMaxPeople, etMethod, etLocation, etContent;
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

        etProductName = findViewById(R.id.et_product_name);
        etQuantity = findViewById(R.id.et_quantity);
        etPrice = findViewById(R.id.et_estimated_price);
        etMaxPeople = findViewById(R.id.et_max_people);
        etMethod = findViewById(R.id.et_distribution_method);
        etLocation = findViewById(R.id.et_location);
        etContent = findViewById(R.id.et_post_content);

        btnSubmit = findViewById(R.id.btn_upload);
        btnCancel = findViewById(R.id.tv_back);

        btnSubmit.setOnClickListener(v -> submitGroupBuy());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void submitGroupBuy() {
        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "로그인이 필요합니다.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String title = etProductName.getText().toString().trim();
        String quantity = etQuantity.getText().toString().trim();
        String priceText = etPrice.getText().toString().trim();
        String maxPeopleText = etMaxPeople.getText().toString().trim();
        String divideMethod = etMethod.getText().toString().trim();
        String region = etLocation.getText().toString().trim();
        String content = etContent.getText().toString().trim();

        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(quantity) || TextUtils.isEmpty(priceText)
                || TextUtils.isEmpty(maxPeopleText) || TextUtils.isEmpty(region)
                || TextUtils.isEmpty(divideMethod)) {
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
        data.put("category", "공동 구매");
        data.put("title", title);
        data.put("imageUrl", "상세 내용 참조");
        data.put("productLink", "상세 내용 참조");
        data.put("price", price);
        data.put("quantity", quantity);
        data.put("maxPeople", maxPeople);
        data.put("currentPeople", 1);
        data.put("region", region);
        data.put("divideMethod", divideMethod);
        data.put("account", content.isEmpty() ? "만나서 결제" : content);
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