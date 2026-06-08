package com.project.moamoa;

import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class CommunityActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        // 발표 시연 시 이 버튼을 누르면 '하얀 빈 화면'이 뜨도록 유도합니다.

        /* setContentView(R.layout.activity_main); // 에러의 주범!

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.communityMain), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button btnReviewList = findViewById(R.id.btnReviewList);
        Button btnReviewWrite = findViewById(R.id.btnReviewWrite);
        Button btnBack = findViewById(R.id.btnCommunityBack);

        btnReviewList.setOnClickListener(v ->
                startActivity(new Intent(CommunityActivity.this, ReviewListActivity.class)));

        btnReviewWrite.setOnClickListener(v ->
                startActivity(new Intent(CommunityActivity.this, ReviewWriteActivity.class)));

        btnBack.setOnClickListener(v -> finish());
        */
    }
}