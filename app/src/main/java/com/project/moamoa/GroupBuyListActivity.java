package com.project.moamoa;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class GroupBuyListActivity extends AppCompatActivity {

    TextView tvBack, tvTitle, tvEmptyState;
    RecyclerView rvPosts;
    Button btnWrite;

    FirebaseFirestore db;
    GroupBuyAdapter adapter;
    List<DocumentSnapshot> groupBuyList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_post_list);

        db = FirebaseFirestore.getInstance();

        tvBack = findViewById(R.id.tv_back);
        tvTitle = findViewById(R.id.tv_title);
        tvEmptyState = findViewById(R.id.tv_empty_state);
        rvPosts = findViewById(R.id.rv_posts);

        tvTitle.setText("공동구매 게시판");

        rvPosts.setLayoutManager(new LinearLayoutManager(this));
        adapter = new GroupBuyAdapter();
        rvPosts.setAdapter(adapter);

        ViewGroup frameLayout = (ViewGroup) rvPosts.getParent();
        btnWrite = new Button(this);
        btnWrite.setText("글쓰기");
        btnWrite.setBackgroundColor(Color.parseColor("#000000"));
        btnWrite.setTextColor(Color.parseColor("#FFFFFF"));
        btnWrite.setTextSize(18);

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                150
        );
        params.gravity = android.view.Gravity.BOTTOM;
        params.setMargins(40, 40, 40, 40);
        btnWrite.setLayoutParams(params);
        frameLayout.addView(btnWrite);

        btnWrite.setOnClickListener(v ->
                startActivity(new Intent(GroupBuyListActivity.this, GroupBuyWriteActivity.class)));

        tvBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadGroupBuys();
    }

    private void loadGroupBuys() {
        db.collection("group_buys")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    groupBuyList.clear();

                    if (queryDocumentSnapshots.isEmpty()) {
                        tvEmptyState.setVisibility(View.VISIBLE);
                        rvPosts.setVisibility(View.GONE);
                    } else {
                        tvEmptyState.setVisibility(View.GONE);
                        rvPosts.setVisibility(View.VISIBLE);
                        groupBuyList.addAll(queryDocumentSnapshots.getDocuments());
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "목록 불러오기 실패: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
    class GroupBuyAdapter extends RecyclerView.Adapter<GroupBuyAdapter.ViewHolder> {

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_list, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            DocumentSnapshot document = groupBuyList.get(position);

            String id = document.getId();
            String category = safeText(document.getString("category"));
            String title = safeText(document.getString("title"));

            Long priceLong = document.getLong("price");
            Long currentLong = document.getLong("currentPeople");
            Long maxLong = document.getLong("maxPeople");

            int price = priceLong == null ? 0 : priceLong.intValue();
            int currentPeople = currentLong == null ? 0 : currentLong.intValue();
            int maxPeople = maxLong == null ? 0 : maxLong.intValue();

            holder.tvTitle.setText("[" + (category.equals("없음") ? "공동구매" : category) + "] " + title);
            holder.tvPrice.setText("예상 금액: " + price + "원");
            holder.tvParticipants.setText("참여 인원: " + currentPeople + "/" + maxPeople);

            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(GroupBuyListActivity.this, GroupBuyDetailActivity.class);
                intent.putExtra("partyId", id);
                startActivity(intent);
            });
        }

        @Override
        public int getItemCount() {
            return groupBuyList.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvTitle, tvPrice, tvParticipants;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvTitle = itemView.findViewById(R.id.tv_item_title);
                tvPrice = itemView.findViewById(R.id.tv_item_price);
                tvParticipants = itemView.findViewById(R.id.tv_item_participants);
            }
        }
    }

    private String safeText(String value) {
        return (value == null || value.trim().isEmpty()) ? "없음" : value;
    }
}