package com.example.hall_management_app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class MainActivity extends AppCompatActivity {

    private boolean isRegistering = false;
    private String currentRole = "student";

    private TextView loginTitle, loginLede, tvSwitchAuth;
    private TextInputLayout idInputLayout, nameInputLayout;
    private LinearLayout extraFieldsLayout;
    private Button btnLogin;
    private MaterialButtonToggleGroup roleToggle;
    private TextInputEditText etId, etPassword, etName, etDept, etSession, etPhone, etYear, etCgpa, etNid, etDistrict;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        View mainView = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();

        roleToggle.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                currentRole = (checkedId == R.id.btnStudent) ? "student" : "admin";
                updateRoleUI();
            }
        });

        tvSwitchAuth.setOnClickListener(v -> {
            isRegistering = !isRegistering;
            updateAuthModeUI();
        });

        btnLogin.setOnClickListener(v -> {
            if (isRegistering) performRegistration();
            else performLogin();
        });
    }

    private void initViews() {
        loginTitle = findViewById(R.id.loginTitle);
        loginLede = findViewById(R.id.loginLede);
        tvSwitchAuth = findViewById(R.id.tvSwitchAuth);
        idInputLayout = findViewById(R.id.idInputLayout);
        nameInputLayout = findViewById(R.id.nameInputLayout);
        extraFieldsLayout = findViewById(R.id.extraFieldsLayout);
        btnLogin = findViewById(R.id.btnLogin);
        roleToggle = findViewById(R.id.roleToggle);
        
        etId = findViewById(R.id.etId);
        etPassword = findViewById(R.id.etPassword);
        etName = findViewById(R.id.etName);
        etDept = findViewById(R.id.etDept);
        etSession = findViewById(R.id.etSession);
        etPhone = findViewById(R.id.etPhone);
        etYear = findViewById(R.id.etYear);
        etCgpa = findViewById(R.id.etCgpaMain);
        etNid = findViewById(R.id.etNidMain);
        etDistrict = findViewById(R.id.etDistrictMain);
    }

    private void updateRoleUI() {
        if (currentRole.equals("admin")) {
            loginTitle.setText("Admin sign in");
            loginLede.setText("Manage your hall administration.");
            idInputLayout.setHint("Admin ID");
            tvSwitchAuth.setVisibility(View.GONE);
            isRegistering = false;
            updateAuthModeUI();
        } else {
            loginTitle.setText(isRegistering ? "Register" : "Welcome back");
            idInputLayout.setHint("Student ID");
            tvSwitchAuth.setVisibility(View.VISIBLE);
        }
    }

    private void updateAuthModeUI() {
        if (isRegistering) {
            loginTitle.setText("Hall Admission");
            loginLede.setText("Fill in all details to apply.");
            nameInputLayout.setVisibility(View.VISIBLE);
            extraFieldsLayout.setVisibility(View.VISIBLE);
            btnLogin.setText("Submit Registration");
            tvSwitchAuth.setText("Already have an account? Sign in");
        } else {
            loginTitle.setText("Welcome back");
            loginLede.setText("Sign in with your Student ID.");
            nameInputLayout.setVisibility(View.GONE);
            extraFieldsLayout.setVisibility(View.GONE);
            btnLogin.setText("Sign in to my account");
            tvSwitchAuth.setText("New student? Register & apply for residency");
        }
    }

    private void performRegistration() {
        Map<String, Object> data = new HashMap<>();
        data.put("full_name", etName.getText().toString());
        data.put("student_id", etId.getText().toString());
        data.put("department", etDept.getText().toString());
        data.put("session", etSession.getText().toString());
        data.put("study_year", etYear.getText().toString());
        data.put("cgpa", etCgpa.getText().toString().isEmpty() ? 0 : Double.parseDouble(etCgpa.getText().toString()));
        data.put("home_district", etDistrict.getText().toString());
        data.put("nid_number", etNid.getText().toString());
        data.put("phone_number", etPhone.getText().toString());
        data.put("password", etPassword.getText().toString());
        data.put("status", "pending");

        String json = new Gson().toJson(data);
        SupabaseManager.getInstance().insertData("students", json, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {}
            @Override
            public void onResponse(Call call, Response response) throws IOException {
                runOnUiThread(() -> {
                    if (response.isSuccessful()) {
                        Toast.makeText(MainActivity.this, "Registration Submitted! Please wait for Admin Approval.", Toast.LENGTH_LONG).show();
                        isRegistering = false;
                        updateAuthModeUI();
                    } else {
                        Toast.makeText(MainActivity.this, "Error in registration", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    private void performLogin() {
        String id = etId.getText().toString();
        String pass = etPassword.getText().toString();

        if (currentRole.equals("admin")) {
            if (id.equals("admin") && pass.equals("1234")) {
                getSharedPreferences("UserSession", MODE_PRIVATE).edit().putBoolean("is_admin", true).apply();
                navigateToDashboard();
            } else Toast.makeText(this, "Invalid Admin", Toast.LENGTH_SHORT).show();
            return;
        }

        String query = "student_id=eq." + id + "&select=*";
        SupabaseManager.getInstance().queryData("students", query, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {}
            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful() && response.body() != null) {
                    List<Map<String, Object>> list = new Gson().fromJson(response.body().string(), new TypeToken<List<Map<String, Object>>>(){}.getType());
                    runOnUiThread(() -> {
                        if (!list.isEmpty()) {
                            Map<String, Object> student = list.get(0);
                            if (student.get("password").equals(pass)) {
                                if (student.get("status").equals("approved")) {
                                    saveSession(student);
                                    navigateToDashboard();
                                } else {
                                    Toast.makeText(MainActivity.this, "Account Pending Admin Approval", Toast.LENGTH_LONG).show();
                                }
                            } else Toast.makeText(MainActivity.this, "Wrong Password", Toast.LENGTH_SHORT).show();
                        } else Toast.makeText(MainActivity.this, "User not found", Toast.LENGTH_SHORT).show();
                    });
                }
            }
        });
    }

    private void saveSession(Map<String, Object> s) {
        getSharedPreferences("UserSession", MODE_PRIVATE).edit()
                .putString("student_id", formatVal(s.get("student_id")))
                .putString("full_name", formatVal(s.get("full_name")))
                .putString("room_no", s.get("room_no") != null ? formatVal(s.get("room_no")) : "N/A")
                .putString("hall_name", s.get("hall_name") != null ? formatVal(s.get("hall_name")) : "Pending")
                .putString("dept", formatVal(s.get("department")))
                .putString("session", formatVal(s.get("session")))
                .putString("phone", formatVal(s.get("phone_number")))
                .putBoolean("is_admin", false)
                .apply();
    }

    private String formatVal(Object obj) {
        if (obj == null) return "";
        if (obj instanceof Double) return String.valueOf(((Double) obj).longValue());
        return String.valueOf(obj);
    }

    private void navigateToDashboard() {
        startActivity(new Intent(this, DashboardActivity.class));
        finish();
    }
}
