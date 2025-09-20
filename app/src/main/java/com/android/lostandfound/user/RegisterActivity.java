package com.android.lostandfound.user;

import android.os.Bundle;
import android.util.Patterns;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AlertDialog;

import com.android.lostandfound.R;
import com.android.lostandfound.base.BaseActivity;
import com.android.lostandfound.pojo.User;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

public class RegisterActivity extends BaseActivity implements View.OnClickListener {

    EditText etName, etEmail, etPhone, etPassword, etConfirm;
    Button btRegister;
    String verificationId1;
    User user;

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        onBackPressed();
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_register);

        getSupportActionBar().setTitle("New User Register");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirmPassword);

        btRegister = findViewById(R.id.btRegister);

        btRegister.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        checkNetworkAndCall(this::register, false);
    }

    private void register() {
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

        drUsers.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                ArrayList<String> alUsersPhones = new ArrayList();
                for (DataSnapshot dataSnapshot1 : dataSnapshot.getChildren()) {
                    User user = dataSnapshot1.getValue(User.class);
                    alUsersPhones.add(user.getPhone());
                }
                if (alUsersPhones.contains(phone)) {
                    dismissProgressDialog();
                    etPhone.setError("Number Already Registered");
                    etPhone.requestFocus();
                    return;
                }

                user = new User(name, email, phone, password);

                PhoneAuthProvider.getInstance().verifyPhoneNumber("+91" + phone, 60, TimeUnit.SECONDS, RegisterActivity.this, new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                    @Override
                    public void onVerificationCompleted(PhoneAuthCredential phoneAuthCredential) {
                    }

                    @Override
                    public void onVerificationFailed(FirebaseException e) {
                        dismissProgressDialog();
                        showToast(e.getMessage());
                    }

                    @Override
                    public void onCodeSent(String verificationId, PhoneAuthProvider.ForceResendingToken forceResendingToken) {
                        super.onCodeSent(verificationId, forceResendingToken);
                        showToast("OTP sent on " + phone);
                        dismissProgressDialog();
                        verificationId1 = verificationId;
                        showOTPDialog();
                    }
                });
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                dismissProgressDialog();
                showToast(databaseError.getMessage());
            }
        });
    }

    private void insertUser() {
        showProgressDialog();
        drUsers.child(user.getPhone()).setValue(user).addOnCompleteListener(task -> {
            dismissProgressDialog();
            if (task.isSuccessful()) {
                showToast("Registration Successfull");
                finish();
                return;
            }
            showToast(task.getException().getMessage());
        });
    }

    private void showOTPDialog() {
        AlertDialog alertDialog = new AlertDialog.Builder(this)
                .setTitle("OTP Sent")
                .setView(R.layout.dialog_otp)
                .setCancelable(false)
                .setNegativeButton("Cancel", (dialogInterface, i) -> {
                })
                .setPositiveButton("Submit", null).create();
        alertDialog.show();
        EditText etOtp = alertDialog.findViewById(R.id.etOTP);
        alertDialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> signInWithPhoneAuthCredential(etOtp, alertDialog));
    }


    private void signInWithPhoneAuthCredential(EditText etOtp, AlertDialog alertDialog) {
        showProgressDialog();
        PhoneAuthCredential credential = PhoneAuthProvider.getCredential(verificationId1, etOtp.getText().toString());
        firebaseAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    dismissProgressDialog();
                    if (task.isSuccessful()) {
                        alertDialog.dismiss();
                        insertUser();
                    } else
                        showToast(task.getException().getLocalizedMessage());
                });
    }
}
