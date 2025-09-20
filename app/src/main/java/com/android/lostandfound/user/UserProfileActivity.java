package com.android.lostandfound.user;

import android.os.Bundle;
import android.util.Patterns;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import com.android.lostandfound.R;
import com.android.lostandfound.base.BaseActivity;
import com.android.lostandfound.pojo.User;

public class UserProfileActivity extends BaseActivity implements View.OnClickListener {
    EditText etName, etEmail, etPhone, etPassword, etConfirm;
    Button btUpdate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_profile);

        getSupportActionBar().setTitle("User Profile");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirmPassword);

        btUpdate = findViewById(R.id.btUpdate);

        etPassword.setText(getData("password"));
        etConfirm.setText(getData("password"));
        etPhone.setText(getData("phone"));
        etEmail.setText(getData("email"));
        etName.setText(getData("name"));

        btUpdate.setOnClickListener(this);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        onBackPressed();
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onClick(View view) {
        checkNetworkAndCall(this::update, false);
    }

    private void update() {
        etName.setError(null);
        etEmail.setError(null);
        etPhone.setError(null);
        etPassword.setError(null);
        etConfirm.setError(null);

        final String name = etName.getText().toString().trim();
        final String email = etEmail.getText().toString().trim();
        final String phone = etPhone.getText().toString().trim();
        final String password = etPassword.getText().toString().trim();
        String confirm = etConfirm.getText().toString().trim();

        if (name.isEmpty()) {
            etName.setError("Name Required");
            etName.requestFocus();
            return;
        }

        if (!name.matches("^[a-zA-Z ]+$")) {
            etName.setError("Invalid Name");
            etName.requestFocus();
            return;
        }

        if (email.isEmpty()) {
            etEmail.setError("Email Required");
            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Invalid Email");
            etEmail.requestFocus();
            return;
        }

        if (phone.isEmpty()) {
            etPhone.setError("Number Required");
            etPhone.requestFocus();
            return;
        }

        if (!Patterns.PHONE.matcher(phone).matches()) {
            etPhone.setError("Invalid Number");
            etPhone.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Password Required");
            etPassword.requestFocus();
            return;
        }

        if (confirm.isEmpty()) {
            etConfirm.setError("Confirmation Required");
            etConfirm.requestFocus();
            return;
        }

        if (!password.equals(confirm)) {
            etConfirm.setError("Password Mismatch");
            etConfirm.requestFocus();
            return;
        }


        showProgressDialog();

        User user = new User(name, email, phone, password);
        drUsers.child(phone).setValue(user).addOnCompleteListener(task -> {
            dismissProgressDialog();
            if (task.isSuccessful()) {
                showToast("Updation Successfull");
                putData("name", user.getName());
                putData("email", user.getEmail());
                putData("password", user.getPassword());
                putData("phone", user.getPhone());
                finish();
                return;
            }
            showToast(task.getException().getMessage());
        });
    }
}
