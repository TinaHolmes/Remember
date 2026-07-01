package com.example.remember;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.remember.models.User;
import com.example.remember.utils.SessionManager;
import com.example.remember.utils.SPUtil;
import com.google.android.material.textfield.TextInputEditText;

import cn.bmob.v3.exception.BmobException;
import cn.bmob.v3.listener.SaveListener;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etUsername, etPassword;
    private Button btnLogin;
    private TextView tvGoRegister;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        sessionManager = SessionManager.getInstance(this);
        if (sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        etUsername   = findViewById(R.id.et_username);
        etPassword   = findViewById(R.id.et_password);
        btnLogin     = findViewById(R.id.btn_login);
        tvGoRegister = findViewById(R.id.tv_go_register);

        playEnterAnimation();

        btnLogin.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "请输入用户名和密码", Toast.LENGTH_SHORT).show();
                return;
            }

            // 使用 Bmob 登录
            User user = new User();
            user.setUsername(username);
            user.setPassword(password);
            user.login(new SaveListener<User>() {
                @Override
                public void done(User bmobUser, BmobException e) {
                    if (e == null) {
                        sessionManager.createLoginSession(bmobUser.getObjectId(), bmobUser.getUsername());
                        SPUtil.putString("username", username);
                        SPUtil.putString("password", password);
                        Toast.makeText(LoginActivity.this, "登录成功", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                        finish();
                    } else {
                        Toast.makeText(LoginActivity.this, "登录失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
                        shakeView(btnLogin);
                    }
                }
            });
        });

        tvGoRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void playEnterAnimation() {
        View logo = findViewById(R.id.layout_logo);
        View card = findViewById(R.id.layout_card);

        logo.setAlpha(0f);
        logo.setTranslationY(-60f);
        logo.animate().alpha(1f).translationY(0f).setDuration(600).setStartDelay(100).start();

        card.setAlpha(0f);
        card.setTranslationY(120f);
        card.animate().alpha(1f).translationY(0f).setDuration(600).setStartDelay(250).start();
    }

    private void shakeView(View view) {
        ObjectAnimator shaker = ObjectAnimator.ofFloat(
                view, "translationX",
                0f, 18f, -18f, 14f, -14f, 8f, -8f, 0f
        );
        shaker.setDuration(400);
        shaker.start();
    }
}