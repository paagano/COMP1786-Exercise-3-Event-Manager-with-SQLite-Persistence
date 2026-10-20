package com.example.eventmanagersqlite;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.Locale;

public class AddEventActivity extends AppCompatActivity {

    // Form controls
    private EditText eventNameEditText;
    private EditText eventDateEditText;
    private EditText eventLocationEditText;
    private EditText eventOrganiserEditText;

    private Spinner eventTypeSpinner;

    private RadioGroup eventStatusRadioGroup;
    private RadioButton statusUpcomingRadioButton;
    private RadioButton statusCompletedRadioButton;
    private RadioButton statusCancelledRadioButton;

    private TextView formErrorTextView;
    private TextView titleView;
    private TextView descriptionView;

    private Button saveEventButton;
    private Button cancelEventButton;

    // Activity state
    private String selectedDate;
    private long eventId = 0;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_event);

        initialiseViews();

        Intent intent = getIntent();
        isEditMode = intent.hasExtra("event_id");

        if (isEditMode) {
            eventId = intent.getLongExtra("event_id", 0);

            // Restore the existing event's details, including its status.
            populateFormForEditing(intent);

            titleView.setText(R.string.edit_event_title);
            descriptionView.setText(R.string.edit_event_description);
            saveEventButton.setText(R.string.update_event_button);

        } else {
            titleView.setText(R.string.add_event_title);
            descriptionView.setText(R.string.add_event_description);
            saveEventButton.setText(R.string.save_event_button);

            // Require the user to explicitly choose an event status.
            eventStatusRadioGroup.clearCheck();
        }

        eventDateEditText.setOnClickListener(
                view -> showDatePicker()
        );

        eventStatusRadioGroup.setOnCheckedChangeListener(
                (group, checkedId) -> hideValidationError()
        );

        saveEventButton.setOnClickListener(
                view -> validateAndReturnEvent()
        );

        cancelEventButton.setOnClickListener(view -> {
            setResult(RESULT_CANCELED);
            finish();
        });
    }

    // ---------------------------------------------------------------
    // INITIALISE VIEWS
    // ---------------------------------------------------------------

    private void initialiseViews() {

        titleView = findViewById(R.id.addEventTitleTextView);
        descriptionView =
                findViewById(R.id.addEventDescriptionTextView);

        eventNameEditText =
                findViewById(R.id.eventNameEditText);

        eventDateEditText =
                findViewById(R.id.eventDateEditText);

        eventLocationEditText =
                findViewById(R.id.eventLocationEditText);

        eventOrganiserEditText =
                findViewById(R.id.eventOrganiserEditText);

        eventTypeSpinner =
                findViewById(R.id.eventTypeSpinner);

        eventStatusRadioGroup =
                findViewById(R.id.eventStatusRadioGroup);

        statusUpcomingRadioButton =
                findViewById(R.id.statusUpcomingRadioButton);

        statusCompletedRadioButton =
                findViewById(R.id.statusCompletedRadioButton);

        statusCancelledRadioButton =
                findViewById(R.id.statusCancelledRadioButton);

        formErrorTextView =
                findViewById(R.id.formErrorTextView);

        saveEventButton =
                findViewById(R.id.saveEventButton);

        cancelEventButton =
                findViewById(R.id.cancelEventButton);
    }

    // ---------------------------------------------------------------
    // POPULATE EXISTING EVENT
    // ---------------------------------------------------------------

    private void populateFormForEditing(Intent intent) {

        eventNameEditText.setText(
                intent.getStringExtra("event_name")
        );

        selectedDate = intent.getStringExtra("event_date");
        eventDateEditText.setText(selectedDate);

        eventLocationEditText.setText(
                intent.getStringExtra("event_location")
        );

        eventOrganiserEditText.setText(
                intent.getStringExtra("event_organiser")
        );

        String type = intent.getStringExtra("event_type");
        if (type != null) {
            selectEventType(type);
        }

        String status = intent.getStringExtra("event_status");
        if (status != null) {
            selectEventStatus(status);
        }
    }

    private void selectEventType(String eventType) {

        if (eventTypeSpinner.getAdapter() == null) {
            return;
        }

        for (int i = 0;
             i < eventTypeSpinner.getAdapter().getCount();
             i++) {

            Object item = eventTypeSpinner.getAdapter().getItem(i);

            if (item != null && item.toString().equals(eventType)) {
                eventTypeSpinner.setSelection(i);
                return;
            }
        }
    }

    private void selectEventStatus(String status) {

        if (status.equalsIgnoreCase(
                getString(R.string.event_status_upcoming))) {

            statusUpcomingRadioButton.setChecked(true);

        } else if (status.equalsIgnoreCase(
                getString(R.string.event_status_completed))) {

            statusCompletedRadioButton.setChecked(true);

        } else if (status.equalsIgnoreCase(
                getString(R.string.event_status_cancelled))) {

            statusCancelledRadioButton.setChecked(true);
        }
    }

    // ---------------------------------------------------------------
    // DATE PICKER
    // ---------------------------------------------------------------

    private void showDatePicker() {

        Calendar calendar = Calendar.getInstance();

        if (selectedDate != null && !selectedDate.isEmpty()) {
            try {
                String[] parts = selectedDate.split("/");

                if (parts.length == 3) {
                    calendar.set(
                            Integer.parseInt(parts[2]),
                            Integer.parseInt(parts[1]) - 1,
                            Integer.parseInt(parts[0])
                    );
                }
            } catch (NumberFormatException ignored) {
                calendar = Calendar.getInstance();
            }
        }

        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (datePicker, selectedYear, selectedMonth, selectedDay) -> {

                    selectedDate = String.format(
                            Locale.UK,
                            getString(R.string.date_format),
                            selectedDay,
                            selectedMonth + 1,
                            selectedYear
                    );

                    eventDateEditText.setText(selectedDate);
                    hideValidationError();
                },
                year,
                month,
                day
        );

        dialog.show();
    }

    // ---------------------------------------------------------------
    // VALIDATION AND RESULT
    // ---------------------------------------------------------------

    private void validateAndReturnEvent() {

        String name = eventNameEditText.getText()
                .toString().trim();

        String location = eventLocationEditText.getText()
                .toString().trim();

        String organiser = eventOrganiserEditText.getText()
                .toString().trim();

        // Event name
        if (name.isEmpty()) {
            showValidationError(R.string.error_event_name_required);
            eventNameEditText.requestFocus();
            return;
        }

        if (name.length() > 100) {
            showValidationError(R.string.error_event_name_too_long);
            eventNameEditText.requestFocus();
            return;
        }

        // Event date
        if (selectedDate == null || selectedDate.isEmpty()) {
            showValidationError(R.string.error_event_date_required);
            eventDateEditText.requestFocus();
            return;
        }

        // Event location
        if (location.isEmpty()) {
            showValidationError(R.string.error_event_location_required);
            eventLocationEditText.requestFocus();
            return;
        }

        if (location.length() > 150) {
            showValidationError(R.string.error_event_location_too_long);
            eventLocationEditText.requestFocus();
            return;
        }

        // Event organiser
        if (organiser.isEmpty()) {
            showValidationError(R.string.error_event_organiser_required);
            eventOrganiserEditText.requestFocus();
            return;
        }

        if (organiser.length() > 100) {
            showValidationError(R.string.error_event_organiser_too_long);
            eventOrganiserEditText.requestFocus();
            return;
        }

        // Event type
        if (eventTypeSpinner.getSelectedItemPosition() <= 0) {
            showValidationError(R.string.error_event_type_required);
            eventTypeSpinner.requestFocus();
            return;
        }

        Object selectedItem = eventTypeSpinner.getSelectedItem();

        if (selectedItem == null) {
            showValidationError(R.string.error_event_type_required);
            return;
        }

        String type = selectedItem.toString();

        if (!isValidEventType(type)) {
            showValidationError(R.string.error_event_type_invalid);
            eventTypeSpinner.requestFocus();
            return;
        }

        // Event status: the user must select one explicitly.
        int checkedId =
                eventStatusRadioGroup.getCheckedRadioButtonId();

        if (checkedId == -1) {
            showValidationError(R.string.error_event_status_required);
            eventStatusRadioGroup.requestFocus();
            return;
        }

        RadioButton selectedRadioButton = findViewById(checkedId);

        if (selectedRadioButton == null) {
            showValidationError(R.string.error_event_status_required);
            return;
        }

        String status =
                selectedRadioButton.getText().toString().trim();

        if (!isValidEventStatus(status)) {
            showValidationError(R.string.error_event_status_invalid);
            eventStatusRadioGroup.requestFocus();
            return;
        }

        // Return all event details to MainActivity.
        Intent resultIntent = new Intent();

        resultIntent.putExtra("event_id", eventId);
        resultIntent.putExtra("is_edit_mode", isEditMode);
        resultIntent.putExtra("event_name", name);
        resultIntent.putExtra("event_date", selectedDate);
        resultIntent.putExtra("event_location", location);
        resultIntent.putExtra("event_organiser", organiser);
        resultIntent.putExtra("event_type", type);
        resultIntent.putExtra("event_status", status);

        setResult(RESULT_OK, resultIntent);
        finish();
    }

    // ---------------------------------------------------------------
    // VALIDATION HELPERS
    // ---------------------------------------------------------------

    private boolean isValidEventType(String type) {

        return type.equals(getString(R.string.event_type_conference))
                || type.equals(getString(R.string.event_type_workshop))
                || type.equals(getString(R.string.event_type_seminar))
                || type.equals(getString(R.string.event_type_social))
                || type.equals(getString(R.string.event_type_other));
    }

    private boolean isValidEventStatus(String status) {

        return status.equals(
                getString(R.string.event_status_upcoming))
                || status.equals(
                getString(R.string.event_status_completed))
                || status.equals(
                getString(R.string.event_status_cancelled));
    }

    private void showValidationError(int messageResourceId) {
        formErrorTextView.setText(messageResourceId);
        formErrorTextView.setVisibility(View.VISIBLE);
    }

    private void hideValidationError() {
        formErrorTextView.setText("");
        formErrorTextView.setVisibility(View.GONE);
    }
}
