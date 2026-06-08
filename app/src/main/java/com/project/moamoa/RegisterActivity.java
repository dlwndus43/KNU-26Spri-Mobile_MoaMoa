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

public class RegisterActivity extends AppCompatActivity {

    // XML에 있는 실제 이름표들에 맞춰 변수 선언
    EditText etEmail, etPassword;
    Button btnRegister;
    TextView tvBack;

    FirebaseAuth auth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_signup);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // XML의 정확한 ID들과 1:1 완벽 매핑! (빨간 줄 안녕!)
        etEmail = findViewById(R.id.et_signup_id);
        etPassword = findViewById(R.id.et_signup_pw);
        btnRegister = findViewById(R.id.btn_signup_submit);
        tvBack = findViewById(R.id.tv_back); // 상단 뒤로가기(←) 버튼을 취소 버튼으로 활용

        // 버튼 클릭 이벤트 연결
        btnRegister.setOnClickListener(v -> register());
        tvBack.setOnClickListener(v -> finish());
    }

    private void register() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "이메일과 비밀번호를 모두 입력하세요.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(this, "비밀번호는 6자리 이상이어야 합니다.", Toast.LENGTH_SHORT).show();
            return;
        }

        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    String uid = authResult.getUser().getUid();

                    // 화면에 없는 닉네임과 지역은 임시 데이터로 안전하게 채워넣기 (에러 방지)
                    Map<String, Object> user = new HashMap<>();
                    user.put("uid", uid);
                    user.put("email", email);
                    user.put("nickname", "모아모아유저"); // 임시 닉네임 자동 입력
                    user.put("region", "지역 미설정");   // 임시 지역 자동 입력
                    user.put("reviewScore", 0.0);
                    user.put("partyCount", 0);
                    user.put("createdAt", FieldValue.serverTimestamp());

                    db.collection("users").document(uid).set(user)
                            .addOnSuccessListener(unused -> {
                                Toast.makeText(this, "회원가입 성공!", Toast.LENGTH_SHORT).show();
                                finish();
                            })
                            .addOnFailureListener(e -> Toast.makeText(this, "정보 저장 실패: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                })
                .addOnFailureListener(e -> Toast.makeText(this, "회원가입 실패: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}