package com.android.lostandfound.addItem;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TimePicker;

import com.android.lostandfound.R;
import com.android.lostandfound.base.BaseActivity;
import com.android.lostandfound.pojo.Item;
import com.google.firebase.database.DatabaseReference;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class AddItemActivity extends BaseActivity implements View.OnClickListener, DatePickerDialog.OnDateSetListener, TimePickerDialog.OnTimeSetListener {

    EditText etName, etDescription, etDate, etLocation, etTime;
    Button btAddLostItem;
    String itemType;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_item);

        itemType = getIntent().getStringExtra("addItemType");

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Add " + itemType + " Item");

        etName = findViewById(R.id.etName);
        etDescription = findViewById(R.id.etDescription);
        etDate = findViewById(R.id.etDate);
        etLocation = findViewById(R.id.etLocation);
        etTime = findViewById(R.id.etTime);
        btAddLostItem = findViewById(R.id.btAddLostItem);

        btAddLostItem.setOnClickListener(this);

        etDate.setOnClickListener(this);
        etTime.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        Calendar c = Calendar.getInstance();

        if (view == btAddLostItem) {
            checkNetworkAndCall(() -> {
                if (itemType.equalsIgnoreCase("Lost"))
                    addItem(drLostItems);
                else
                    addItem(drFoundItems);
            }, false);
        } else if (view == etDate) {
            DatePickerDialog datePickerDialog = new DatePickerDialog(this, this, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
            datePickerDialog.getDatePicker().setMaxDate(new Date().getTime());
            datePickerDialog.show();
        } else if (view == etTime) {
            TimePickerDialog timePickerDialog = new TimePickerDialog(this, this, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), false);
            timePickerDialog.show();
        }
    }

    private void addItem(DatabaseReference databaseReference) {

        etName.setError(null);
        etDescription.setError(null);
        etTime.setError(null);
        etDate.setError(null);
        etLocation.setError(null);

        final String name = etName.getText().toString().trim();
        final String description = etDescription.getText().toString().trim();
        final String location = etLocation.getText().toString().trim();
        final String date = etDate.getText().toString().trim();
        String time = etTime.getText().toString().trim();

        if (name.isEmpty()) {
            etName.setError("Item Name Required");
            etName.requestFocus();
            return;
        }

        if (description.isEmpty()) {
            etDescription.setError("Description Required");
            etDescription.requestFocus();
            return;
        }

        if (location.isEmpty()) {
            etLocation.setError("Location Required");
            etLocation.requestFocus();
            return;
        }

        if (date.isEmpty()) {
            etDate.setError("Date Required");
            etDate.requestFocus();
            return;
        }

        if (time.isEmpty()) {
            etTime.setError("Confirmation Required");
            etTime.requestFocus();
            return;
        }


        showProgressDialog();

        Item item = new Item(name, description, location, date, time, getData("name"), getData("phone"), getData("email"));
        databaseReference.child("" + System.currentTimeMillis()).setValue(item).addOnCompleteListener(task -> {
            dismissProgressDialog();
            if (task.isSuccessful()) {
                showToast("Item Added Successfully");
                finish();
                return;
            }
            showToast(task.getException().getMessage());
        });
    }

    @Override
    public void onDateSet(DatePicker datePicker, int i, int i1, int i2) {
        etDate.setText("" + i2 + "." + (i1 + 1) + "." + i);
    }

    @Override
    public void onTimeSet(TimePicker timePicker, int i, int i1) {
        try {
            etTime.setText(new SimpleDateFormat("hh:mm a").format(new SimpleDateFormat("H:m").parse("" + i + ":" + i1)));
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        onBackPressed();
        return super.onOptionsItemSelected(item);
    }
}
