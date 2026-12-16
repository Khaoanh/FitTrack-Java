package com.fittrack.app.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.fittrack.app.MainActivity;
import com.fittrack.app.R;
import com.fittrack.app.data.local.AppDatabase;
import com.fittrack.app.databinding.ActivityAuthBinding;
import com.fittrack.app.onboarding.OnboardingActivity;

/**
 * Activity gốc (launcher). Chứa 2 Fragment: Login / Register.
 * Sau khi đăng nhập/đăng ký thành công -> kiểm tra Room đã có hồ sơ
 * (UserProfile) chưa để quyết định vào Onboarding hay thẳng vào MainActivity.
 */
public class AuthActivity extends AppCompatActivity {

    private ActivityAuthBinding binding;
    private AuthViewModel authViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAuthBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        // Nếu Firebase đã có session đăng nhập từ trước -> route thẳng, khỏi bắt login lại
        if (authViewModel.currentUser() != null) {
            routeAfterAuth();
            return;
        }

        showLoginFragment();

        authViewModel.getAuthResult().observe(this, outcome -> {
            if (outcome.success) {
                routeAfterAuth();
            } else {
                Toast.makeText(this, "Lỗi: " + outcome.errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void showLoginFragment() {
        getSupportFragmentManager().beginTransaction()
                .setCustomAnimations(R.anim.fade_in, R.anim.fade_out)
                .replace(binding.authContainer.getId(), new LoginFragment())
                .commit();
    }

    public void showRegisterFragment() {
        getSupportFragmentManager().beginTransaction()
                .setCustomAnimations(R.anim.fade_in, R.anim.fade_out)
                .replace(binding.authContainer.getId(), new RegisterFragment())
                .commit();
    }

    private void routeAfterAuth() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            boolean hasProfile = AppDatabase.getInstance(getApplicationContext())
                    .userProfileDao().getUserProfileOnce() != null;

            runOnUiThread(() -> {
                Intent intent = hasProfile
                        ? new Intent(AuthActivity.this, MainActivity.class)
                        : new Intent(AuthActivity.this, OnboardingActivity.class);
                startActivity(intent);
                finish();
            });
        });
    }
}
