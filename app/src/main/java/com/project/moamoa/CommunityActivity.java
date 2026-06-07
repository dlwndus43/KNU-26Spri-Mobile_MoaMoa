package com.project.moamoa;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class CommunityActivity extends AppCompatActivity {

    Button btnReviewList, btnReviewWrite, btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_community);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.communityMain), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btnReviewList = findViewById(R.id.btnReviewList);
        btnReviewWrite = findViewById(R.id.btnReviewWrite);
        btnBack = findViewById(R.id.btnCommunityBack);

        btnReviewList.setOnClickListener(v ->
                startActivity(new Intent(CommunityActivity.this, ReviewListActivity.class)));

        btnReviewWrite.setOnClickListener(v ->
                startActivity(new Intent(CommunityActivity.this, ReviewWriteActivity.class)));

        btnBack.setOnClickListener(v -> finish());
    }
}