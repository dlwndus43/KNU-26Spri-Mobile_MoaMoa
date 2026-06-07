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

    LinearLayout listLayout;
    Button btnWrite, btnBack;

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

        listLayout = findViewById(R.id.deliveryListLayout);
        btnWrite = findViewById(R.id.btnDeliveryWrite);
        btnBack = findViewById(R.id.btnDeliveryBack);

        btnWrite.setOnClickListener(v ->
                startActivity(new Intent(DeliveryListActivity.this, DeliveryWriteActivity.class)));

        btnBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDeliveries();
    }

    private void loadDeliveries() {
        listLayout.removeAllViews();

        db.collection("deliveries")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots.isEmpty()) {
                        TextView emptyText = new TextView(this);
                        emptyText.setText("등록된 배달비 공유가 없습니다.");
                        emptyText.setTextSize(16);
                        emptyText.setGravity(Gravity.CENTER);
                        emptyText.setPadding(0, 40, 0, 40);
                        listLayout.addView(emptyText);
                        return;
                    }

                    queryDocumentSnapshots.forEach(document -> {
                        String id = document.getId();
                        String category = document.getString("category");
                        String restaurantName = document.getString("restaurantName");
                        String foodName = document.getString("foodName");
                        String region = document.getString("region");
                        String status = document.getString("status");

                        Long priceLong = document.getLong("price");
                        Long currentPeopleLong = document.getLong("currentPeople");
                        Long maxPeopleLong = document.getLong("maxPeople");

                        int price = priceLong == null ? 0 : priceLong.intValue();
                        int currentPeople = currentPeopleLong == null ? 0 : currentPeopleLong.intValue();
                        int maxPeople = maxPeopleLong == null ? 0 : maxPeopleLong.intValue();

                        Button itemButton = new Button(this);
                        itemButton.setAllCaps(false);
                        itemButton.setText(
                                "[" + safeText(category) + "] " + safeText(restaurantName) + "\n" +
                                        safeText(foodName) + " / " + price + "원\n" +
                                        currentPeople + "명 참여 / 최대 " + maxPeople + "명\n" +
                                        "지역: " + safeText(region) + " / 상태: " + safeText(status)
                        );

                        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                        );
                        params.setMargins(0, 0, 0, 16);
                        itemButton.setLayoutParams(params);

                        itemButton.setOnClickListener(v -> {
                            Intent intent = new Intent(DeliveryListActivity.this, DeliveryDetailActivity.class);
                            intent.putExtra("deliveryId", id);
                            startActivity(intent);
                        });

                        listLayout.addView(itemButton);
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