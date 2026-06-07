package com.project.moamoa;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {

    Button btnGroupBuy, btnDelivery, btnCommunity, btnMyPage, btnLogout;
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        auth = FirebaseAuth.getInstance();

        if (auth.getCurrentUser() == null) {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
            return;
        }

        btnGroupBuy = findViewById(R.id.btnGroupBuy);
        btnDelivery = findViewById(R.id.btnDelivery);
        btnCommunity = findViewById(R.id.btnCommunity);
        btnMyPage = findViewById(R.id.btnMyPage);
        btnLogout = findViewById(R.id.btnLogout);

        btnGroupBuy.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, GroupBuyListActivity.class)));

        btnDelivery.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, DeliveryListActivity.class)));

        btnCommunity.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, CommunityActivity.class)));

        btnMyPage.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, MyPageActivity.class)));

        btnLogout.setOnClickListener(v -> {
            auth.signOut();
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        });
    }
}