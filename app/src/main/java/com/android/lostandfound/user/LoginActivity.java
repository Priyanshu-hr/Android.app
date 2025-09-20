package com.android.lostandfound.user;

import android.os.Bundle;
import android.util.Patterns;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.android.lostandfound.R;
import com.android.lostandfound.base.BaseActivity;
import com.android.lostandfound.home.HomeActivity;
import com.android.lostandfound.info.InfoActivity;
import com.android.lostandfound.pojo.User;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

public class LoginActivity extends BaseActivity implements View.OnClickListener {

    EditText etPhone, etPassword;
    TextView tvForget, btRegister;
    Button btLogin;
    private String verificationId1;
    private String password;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_login);

        getSupportActionBar().setTitle("User Login");
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        btLogin = findViewById(R.id.btLogin);
        btRegister = findViewById(R.id.btRegister);
        tvForget = findViewById(R.id.tvForget);

        btLogin.setOnClickListener(this);
        btRegister.setOnClickListener(this);
        tvForget.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (view == btLogin)
            checkNetworkAndCall(this::login, false);
        else if (view == btRegister)
            moveIntent(RegisterActivity.class, false);
        else if (view == tvForget)
            checkNetworkAndCall(this::forgetPassword, false);
    }

    private void forgetPassword() {
        etPhone.setError(null);

        final String phone = etPhone.getText().toString().trim();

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

        showProgressDialog();
        drUsers.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                ArrayList<String> alUsersPhones = new ArrayList();
                ArrayList<String> alUsersPasswords = new ArrayList();
                for (DataSnapshot dataSnapshot1 : dataSnapshot.getChildren()) {
                    User user = dataSnapshot1.getValue(User.class);
                    alUsersPhones.add(user.getPhone());
                    alUsersPasswords.add(user.getPassword());
                }
                if (!alUsersPhones.contains(phone)) {
                    dismissProgressDialog();
                    etPhone.setError("Number Not Registered");
                    etPhone.requestFocus();
                    return;
                }

                password = alUsersPasswords.get(alUsersPhones.indexOf(phone));

                PhoneAuthProvider.getInstance().verifyPhoneNumber("+91" + phone, 60, TimeUnit.SECONDS, LoginActivity.this, new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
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
        dismissProgressDialog();
    }

    private void signInWithPhoneAuthCredential(EditText etOtp, AlertDialog alertDialog) {
        showProgressDialog();
        PhoneAuthCredential credential = PhoneAuthProvider.getCredential(verificationId1, etOtp.getText().toString());
        firebaseAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    dismissProgressDialog();
                    if (task.isSuccessful()) {
                        alertDialog.dismiss();
                        etPassword.setText(password);
                        showSnackBar("Password is auto-filled");
                    } else
                        showToast(task.getException().getLocalizedMessage());
                });
    }

    private void login() {
        etPhone.setError(null);
        etPassword.setError(null);

        final String phone = etPhone.getText().toString().trim();
        final String password = etPassword.getText().toString().trim();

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

        showProgressDialog();

        drUsers.child(phone).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                dismissProgressDialog();

                if (!dataSnapshot.exists()) {
                    etPhone.setError("Number Not Registered");
                    etPhone.requestFocus();
                    return;
                }

                User user = dataSnapshot.getValue(User.class);

                if (password.isEmpty()) {
                    etPassword.setError("Password Required");
                    etPassword.requestFocus();
                    return;
                }

                if (!password.equalsIgnoreCase(user.getPassword())) {
                    etPassword.setError("Incorrect Password");
                    etPassword.requestFocus();
                    return;
                }

                setLoggedIn(true);
                putData("name", user.getName());
                putData("email", user.getEmail());
                putData("password", user.getPassword());
                putData("phone", user.getPhone());
                moveIntent(HomeActivity.class, true);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                dismissProgressDialog();
                showToast(databaseError.getMessage());
            }
        });

    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        moveIntent(InfoActivity.class, false);
        return super.onOptionsItemSelected(item);
    }
}
