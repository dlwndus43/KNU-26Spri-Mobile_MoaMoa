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

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

public class DeliveryListActivity extends AppCompatActivity {

    LinearLayout deliveryListLayout;
    Button btnDeliveryWrite, btnDeliveryBack;

    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_delivery_list);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.deliveryListMain), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();

        deliveryListLayout = findViewById(R.id.deliveryListLayout);
        btnDeliveryWrite = findViewById(R.id.btnDeliveryWrite);
        btnDeliveryBack = findViewById(R.id.btnDeliveryBack);

        btnDeliveryWrite.setOnClickListener(v -> {
            Intent intent = new Intent(DeliveryListActivity.this, DeliveryWriteActivity.class);
            startActivity(intent);
        });

        btnDeliveryBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDeliveries();
    }

    private void loadDeliveries() {
        deliveryListLayout.removeAllViews();

        db.collection("deliveries")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots.isEmpty()) {
                        TextView emptyText = new TextView(this);
                        emptyText.setText("등록된 배달비 공유가 없습니다.");
                        emptyText.setTextSize(16);
                        emptyText.setTextColor(0xFF888888);
                        emptyText.setGravity(Gravity.CENTER);
                        emptyText.setPadding(0, 50, 0, 50);
                        deliveryListLayout.addView(emptyText);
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

                        Button itemButton = new Button(this);
                        itemButton.setAllCaps(false);
                        itemButton.setTextColor(0xFF000000);
                        itemButton.setTextSize(15);
                        itemButton.setGravity(Gravity.CENTER_VERTICAL);
                        itemButton.setBackgroundColor(0xFFF5F5F5);
                        itemButton.setPadding(25, 20, 25, 20);

                        itemButton.setText(
                                "[" + category + "] " + restaurantName + "\n" +
                                        foodName + " / " + price + "원\n" +
                                        currentPeople + "명 참여 / 최대 " + maxPeople + "명\n" +
                                        "지역: " + region + " / 상태: " + status
                        );

                        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                        );
                        params.setMargins(0, 0, 0, 18);
                        itemButton.setLayoutParams(params);

                        itemButton.setOnClickListener(v -> {
                            Intent intent = new Intent(DeliveryListActivity.this, DeliveryDetailActivity.class);
                            intent.putExtra("deliveryId", id);
                            startActivity(intent);
                        });

                        deliveryListLayout.addView(itemButton);
                    });
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "목록 불러오기 실패: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private String safeText(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "없음";
        }

        return value;
    }
}