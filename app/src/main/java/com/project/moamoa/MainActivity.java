package com.project.moamoa;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {

    // Button 대신 A가 디자인한 LinearLayout과 TextView로 변수 타입 변경
    LinearLayout layoutGroupBuy, layoutDelivery, layoutCommunity;
    TextView menuMyPage;
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.drawer_layout), (v, insets) -> {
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

        layoutGroupBuy = findViewById(R.id.layout_group_buy);
        layoutDelivery = findViewById(R.id.layout_delivery);
        layoutCommunity = findViewById(R.id.layout_community);
        menuMyPage = findViewById(R.id.menu_mypage);
        // 로그아웃 버튼은 XML에 없으므로 일단 생략 (발표 시연용)

        layoutGroupBuy.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, GroupBuyListActivity.class)));

        layoutDelivery.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, DeliveryListActivity.class)));

        layoutCommunity.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, CommunityActivity.class)));

        menuMyPage.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, MyPageActivity.class)));

        // (참고) 서랍장 여는 버튼(btn_menu) 애니메이션 로직은 추후 추가 필요
    }
}