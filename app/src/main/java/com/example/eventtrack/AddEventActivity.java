package com.example.eventtrack;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddEventActivity extends Activity {

    private EditText edtName;
    private EditText edtDate;
    private EditText edtLocation;
    private EditText edtOrganiser;

    private Spinner spinnerType;
    private Spinner spinnerStatus;

    private Button btnSave;

    private DatabaseHelper databaseHelper;

    private int eventId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_add_event);

        databaseHelper = new DatabaseHelper(this);

        TextView txtFormTitle = findViewById(
                R.id.txtFormTitle
        );

        edtName = findViewById(R.id.edtName);
        edtDate = findViewById(R.id.edtDate);
        edtLocation = findViewById(R.id.edtLocation);
        edtOrganiser = findViewById(R.id.edtOrganiser);

        spinnerType = findViewById(R.id.spinnerType);
        spinnerStatus = findViewById(R.id.spinnerStatus);

        btnSave = findViewById(R.id.btnSave);

        Button btnCancel = findViewById(
                R.id.btnCancel
        );

        Button btnPickDate = findViewById(
                R.id.btnPickDate
        );

        eventId = getIntent().getIntExtra(
                "event_id", -1
        );

        // EDIT MODE
        if (eventId != -1) {

            txtFormTitle.setText("Edit Event");

            btnSave.setText("Update Event");

            loadEvent();
        }

        btnPickDate.setOnClickListener(v ->
                showDatePicker()
        );

        btnSave.setOnClickListener(v ->
                saveEvent()
        );

        btnCancel.setOnClickListener(v ->
                finish()
        );
    }

    // LOAD EXISTING EVENT
    private void loadEvent() {

        Event event = databaseHelper.getEventById(
                eventId
        );

        if (event == null) {

            Toast.makeText(
                    this,
                    "Event not found",
                    Toast.LENGTH_SHORT
            ).show();

            finish();

            return;
        }

        edtName.setText(event.getName());
        edtDate.setText(event.getDate());
        edtLocation.setText(event.getLocation());
        edtOrganiser.setText(event.getOrganiser());

        selectSpinnerValue(
                spinnerType,
                event.getType()
        );

        selectSpinnerValue(
                spinnerStatus,
                event.getStatus()
        );
    }

    private void selectSpinnerValue(
            Spinner spinner,
            String value
    ) {

        for (int i = 0; i < spinner.getCount(); i++) {

            if (spinner.getItemAtPosition(i)
                    .toString().equals(value)) {

                spinner.setSelection(i);

                break;
            }
        }
    }

    // DATE PICKER
    private void showDatePicker() {

        Calendar calendar = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, day) -> {

                    String date = String.format(
                            Locale.US,
                            "%02d/%02d/%04d",
                            day,
                            month + 1,
                            year
                    );

                    edtDate.setText(date);
                    edtDate.setError(null);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        dialog.show();
    }

    // ADD OR UPDATE EVENT
    private void saveEvent() {

        String name = edtName.getText()
                .toString().trim();

        String date = edtDate.getText()
                .toString().trim();

        String location = edtLocation.getText()
                .toString().trim();

        String organiser = edtOrganiser.getText()
                .toString().trim();

        String type = spinnerType
                .getSelectedItem().toString();

        String status = spinnerStatus
                .getSelectedItem().toString();

        // VALIDATION
        if (name.isEmpty()) {

            edtName.setError(
                    "Please enter the event name"
            );

            edtName.requestFocus();

            return;
        }

        if (date.isEmpty()) {

            edtDate.setError(
                    "Please enter the event date"
            );

            edtDate.requestFocus();

            return;
        }

        if (!isValidDate(date)) {

            edtDate.setError(
                    "Enter a valid date (DD/MM/YYYY)"
            );

            edtDate.requestFocus();

            return;
        }

        if (location.isEmpty()) {

            edtLocation.setError(
                    "Please enter the event location"
            );

            edtLocation.requestFocus();

            return;
        }

        if (organiser.isEmpty()) {

            edtOrganiser.setError(
                    "Please enter the event organiser"
            );

            edtOrganiser.requestFocus();

            return;
        }

        Event event = new Event(
                eventId,
                name,
                date,
                location,
                organiser,
                type,
                status
        );

        boolean success;

        String message;

        if (eventId == -1) {

            // ADD MODE
            success = databaseHelper.addEvent(event);

            message = "Event added successfully";

        } else {

            // EDIT MODE
            success = databaseHelper.updateEvent(event);

            message = "Event updated successfully";
        }

        if (success) {

            Toast.makeText(
                    this,
                    message,
                    Toast.LENGTH_SHORT
            ).show();

            finish();

        } else {

            Toast.makeText(
                    this,
                    "Unable to save event",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // VALIDATE DATE
    private boolean isValidDate(String date) {

        if (!date.matches("\\d{2}/\\d{2}/\\d{4}")) {

            return false;
        }

        SimpleDateFormat format =
                new SimpleDateFormat(
                        "dd/MM/yyyy",
                        Locale.US
                );

        format.setLenient(false);

        try {

            format.parse(date);

            return true;

        } catch (ParseException e) {

            return false;
        }
    }

    @Override
    protected void onDestroy() {

        super.onDestroy();

        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}