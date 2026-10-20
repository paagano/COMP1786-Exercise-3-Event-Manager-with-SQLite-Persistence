package com.example.eventmanagersqlite;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    // ---------------------------------------------------------------
    // DASHBOARD VIEWS
    // ---------------------------------------------------------------

    private TextView totalEventsTextView;
    private TextView eventSummaryTextView;
    private Button addEventButton;
    private View emptyStateLayout;
    private LinearLayout eventListLayout;

    // ---------------------------------------------------------------
    // SQLITE DATABASE AND EVENTS
    // ---------------------------------------------------------------

    private DatabaseHelper databaseHelper;
    private ArrayList<Event> events = new ArrayList<>();

    // ---------------------------------------------------------------
    // FORM RESULT HANDLER
    // ---------------------------------------------------------------

    private ActivityResultLauncher<Intent> eventFormLauncher;

    // ---------------------------------------------------------------
    // ACTIVITY INITIALISATION
    // ---------------------------------------------------------------

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        configureWindowInsets();
        initialiseViews();

        databaseHelper = new DatabaseHelper(this);

        registerEventFormResultHandler();
        configureAddEventButton();

        loadEventsFromDatabase();
    }

    // ---------------------------------------------------------------
    // WINDOW INSETS
    // ---------------------------------------------------------------

    private void configureWindowInsets() {

        View rootView = findViewById(R.id.main);

        ViewCompat.setOnApplyWindowInsetsListener(
                rootView,
                (view, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    view.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );
    }

    // ---------------------------------------------------------------
    // INITIALISE VIEWS
    // ---------------------------------------------------------------

    private void initialiseViews() {

        totalEventsTextView =
                findViewById(R.id.totalEventsTextView);

        eventSummaryTextView =
                findViewById(R.id.eventSummaryTextView);

        addEventButton =
                findViewById(R.id.addEventButton);

        emptyStateLayout =
                findViewById(R.id.emptyStateLayout);

        eventListLayout =
                findViewById(R.id.eventListLayout);
    }

    // ---------------------------------------------------------------
    // REGISTER ADD / EDIT FORM RESULT
    // ---------------------------------------------------------------

    private void registerEventFormResultHandler() {

        eventFormLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {

                    if (result.getResultCode() != RESULT_OK
                            || result.getData() == null) {
                        return;
                    }

                    Intent resultIntent = result.getData();

                    String name =
                            resultIntent.getStringExtra("event_name");

                    String date =
                            resultIntent.getStringExtra("event_date");

                    String location =
                            resultIntent.getStringExtra("event_location");

                    String organiser =
                            resultIntent.getStringExtra("event_organiser");

                    String type =
                            resultIntent.getStringExtra("event_type");

                    String status =
                            resultIntent.getStringExtra("event_status");

                    boolean isEditMode =
                            resultIntent.getBooleanExtra(
                                    "is_edit_mode", false
                            );

                    long eventId =
                            resultIntent.getLongExtra("event_id", 0);

                    // Confirm that every required value was returned.
                    if (name == null
                            || date == null
                            || location == null
                            || organiser == null
                            || type == null
                            || status == null) {

                        Toast.makeText(
                                MainActivity.this,
                                R.string.error_event_details_unavailable,
                                Toast.LENGTH_LONG
                        ).show();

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

                    // ------------------------------------------------
                    // UPDATE AN EXISTING EVENT
                    // ------------------------------------------------

                    if (isEditMode) {

                        if (eventId <= 0) {
                            Toast.makeText(
                                    MainActivity.this,
                                    R.string.event_not_found,
                                    Toast.LENGTH_LONG
                            ).show();

                            return;
                        }

                        boolean updated =
                                databaseHelper.updateEvent(event);

                        if (updated) {

                            loadEventsFromDatabase();

                            Toast.makeText(
                                    MainActivity.this,
                                    R.string.event_updated_successfully,
                                    Toast.LENGTH_SHORT
                            ).show();

                        } else {

                            Toast.makeText(
                                    MainActivity.this,
                                    R.string.database_update_error,
                                    Toast.LENGTH_LONG
                            ).show();
                        }

                    } else {

                        // --------------------------------------------
                        // INSERT A NEW EVENT
                        // --------------------------------------------

                        Event newEvent = new Event(
                                name,
                                date,
                                location,
                                organiser,
                                type,
                                status
                        );

                        long insertedId =
                                databaseHelper.insertEvent(newEvent);

                        if (insertedId != -1) {

                            loadEventsFromDatabase();

                            Toast.makeText(
                                    MainActivity.this,
                                    R.string.event_added_successfully,
                                    Toast.LENGTH_SHORT
                            ).show();

                        } else {

                            Toast.makeText(
                                    MainActivity.this,
                                    R.string.database_save_failed,
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
                }
        );
    }

    // ---------------------------------------------------------------
    // ADD EVENT BUTTON
    // ---------------------------------------------------------------

    private void configureAddEventButton() {

        addEventButton.setOnClickListener(view -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    AddEventActivity.class
            );

            eventFormLauncher.launch(intent);
        });
    }

    // ---------------------------------------------------------------
    // OPEN EVENT FOR EDITING
    // ---------------------------------------------------------------

    private void openEditEventForm(Event event) {

        Intent intent = new Intent(
                MainActivity.this,
                AddEventActivity.class
        );

        // Pass the database ID so the existing row can be updated.
        intent.putExtra("event_id", event.getId());

        intent.putExtra("event_name", event.getName());
        intent.putExtra("event_date", event.getDate());
        intent.putExtra("event_location", event.getLocation());
        intent.putExtra("event_organiser", event.getOrganiser());
        intent.putExtra("event_type", event.getType());
        intent.putExtra("event_status", event.getStatus());

        eventFormLauncher.launch(intent);
    }

    // ---------------------------------------------------------------
    // LOAD EVENTS FROM SQLITE
    // ---------------------------------------------------------------

    private void loadEventsFromDatabase() {

        events = databaseHelper.getAllEvents();

        refreshDashboard();
    }

    // ---------------------------------------------------------------
    // REFRESH DASHBOARD
    // ---------------------------------------------------------------

    private void refreshDashboard() {

        updateEventSummary(events.size());
        updateEventList();
    }

    // ---------------------------------------------------------------
    // UPDATE EVENT COUNT
    // ---------------------------------------------------------------

    private void updateEventSummary(int eventCount) {

        totalEventsTextView.setText(String.valueOf(eventCount));

        if (eventCount == 0) {

            eventSummaryTextView.setText(
                    R.string.event_count_zero
            );

        } else if (eventCount == 1) {

            eventSummaryTextView.setText(
                    R.string.event_count_one
            );

        } else {

            eventSummaryTextView.setText(
                    getString(
                            R.string.event_count_multiple,
                            eventCount
                    )
            );
        }
    }

    // ---------------------------------------------------------------
    // UPDATE EVENT LIST
    // ---------------------------------------------------------------

    private void updateEventList() {

        eventListLayout.removeAllViews();

        if (events.isEmpty()) {

            emptyStateLayout.setVisibility(View.VISIBLE);
            eventListLayout.setVisibility(View.GONE);

            return;
        }

        emptyStateLayout.setVisibility(View.GONE);
        eventListLayout.setVisibility(View.VISIBLE);

        for (Event event : events) {
            eventListLayout.addView(createEventCard(event));
        }
    }

    // ---------------------------------------------------------------
    // CREATE EVENT CARD
    // ---------------------------------------------------------------

    private View createEventCard(Event event) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);

        int padding = dpToPixels(16);
        card.setPadding(padding, padding, padding, padding);

        GradientDrawable cardBackground = new GradientDrawable();
        cardBackground.setColor(Color.WHITE);
        cardBackground.setCornerRadius(dpToPixels(14));

        cardBackground.setStroke(
                dpToPixels(1),
                Color.rgb(225, 232, 240)
        );

        card.setBackground(cardBackground);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.bottomMargin = dpToPixels(12);
        card.setLayoutParams(cardParams);

        // Event name
        TextView nameView = new TextView(this);
        nameView.setText(event.getName());
        nameView.setTextSize(18);
        nameView.setTextColor(Color.rgb(31, 41, 55));
        nameView.setTypeface(null, Typeface.BOLD);
        nameView.setMaxLines(3);

        card.addView(nameView);

        // Event type
        TextView typeView = new TextView(this);
        typeView.setText(
                getString(R.string.event_card_type, event.getType())
        );
        typeView.setTextSize(13);
        typeView.setTextColor(Color.rgb(37, 99, 235));

        addCardDetail(card, typeView, 5);

        // Event date
        TextView dateView = new TextView(this);
        dateView.setText(
                getString(R.string.event_card_date, event.getDate())
        );
        dateView.setTextSize(14);
        dateView.setTextColor(Color.rgb(75, 85, 99));

        addCardDetail(card, dateView, 8);

        // Event location
        TextView locationView = new TextView(this);
        locationView.setText(
                getString(
                        R.string.event_card_location,
                        event.getLocation()
                )
        );
        locationView.setTextSize(14);
        locationView.setTextColor(Color.rgb(75, 85, 99));

        addCardDetail(card, locationView, 8);

        // Event organiser
        TextView organiserView = new TextView(this);
        organiserView.setText(
                getString(
                        R.string.event_card_organiser,
                        event.getOrganiser()
                )
        );
        organiserView.setTextSize(14);
        organiserView.setTextColor(Color.rgb(75, 85, 99));

        addCardDetail(card, organiserView, 8);

        // Event status
        TextView statusView = new TextView(this);
        statusView.setText(
                getString(R.string.event_card_status, event.getStatus())
        );
        statusView.setTextSize(14);
        statusView.setTextColor(getStatusColor(event.getStatus()));
        statusView.setTypeface(null, Typeface.BOLD);

        addCardDetail(card, statusView, 8);

        // -----------------------------------------------------------
        // EDIT AND DELETE ACTIONS
        // -----------------------------------------------------------

        LinearLayout actionLayout = new LinearLayout(this);
        actionLayout.setOrientation(LinearLayout.HORIZONTAL);
        actionLayout.setGravity(
                Gravity.END | Gravity.CENTER_VERTICAL
        );

        LinearLayout.LayoutParams actionParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        actionParams.topMargin = dpToPixels(6);
        actionLayout.setLayoutParams(actionParams);

        // Edit action
        TextView editAction = new TextView(this);
        editAction.setText(R.string.edit_event_action);
        editAction.setTextSize(12);
        editAction.setTextColor(Color.rgb(37, 99, 235));
        editAction.setGravity(Gravity.CENTER);
        editAction.setClickable(true);
        editAction.setFocusable(true);

        editAction.setContentDescription(
                getString(
                        R.string.edit_event_content_description,
                        event.getName()
                )
        );

        editAction.setPadding(
                dpToPixels(12),
                dpToPixels(6),
                dpToPixels(12),
                dpToPixels(6)
        );

        applySelectableBackground(editAction);

        editAction.setOnClickListener(
                view -> openEditEventForm(event)
        );

        actionLayout.addView(editAction);

        // Delete action
        TextView deleteAction = new TextView(this);
        deleteAction.setText(R.string.delete_event_action);
        deleteAction.setTextSize(12);
        deleteAction.setTextColor(Color.rgb(185, 55, 55));
        deleteAction.setGravity(Gravity.CENTER);
        deleteAction.setClickable(true);
        deleteAction.setFocusable(true);

        deleteAction.setContentDescription(
                getString(
                        R.string.delete_event_content_description,
                        event.getName()
                )
        );

        deleteAction.setPadding(
                dpToPixels(12),
                dpToPixels(6),
                dpToPixels(4),
                dpToPixels(6)
        );

        applySelectableBackground(deleteAction);

        deleteAction.setOnClickListener(
                view -> showDeleteConfirmation(event)
        );

        actionLayout.addView(deleteAction);

        card.addView(actionLayout);

        return card;
    }

    // ---------------------------------------------------------------
    // SELECTABLE TOUCH BACKGROUND
    // ---------------------------------------------------------------

    private void applySelectableBackground(View view) {

        TypedValue selectableBackground = new TypedValue();

        if (getTheme().resolveAttribute(
                android.R.attr.selectableItemBackground,
                selectableBackground,
                true
        )) {
            view.setBackgroundResource(
                    selectableBackground.resourceId
            );
        }
    }

    // ---------------------------------------------------------------
    // STATUS COLOUR
    // ---------------------------------------------------------------

    private int getStatusColor(String status) {

        if (status == null) {
            return Color.rgb(75, 85, 99);
        }

        if (status.equalsIgnoreCase(
                getString(R.string.event_status_upcoming))) {
            return Color.rgb(37, 99, 235);
        }

        if (status.equalsIgnoreCase(
                getString(R.string.event_status_completed))) {
            return Color.rgb(22, 128, 70);
        }

        if (status.equalsIgnoreCase(
                getString(R.string.event_status_cancelled))) {
            return Color.rgb(185, 55, 55);
        }

        return Color.rgb(75, 85, 99);
    }

    // ---------------------------------------------------------------
    // CARD DETAIL HELPER
    // ---------------------------------------------------------------

    private void addCardDetail(
            LinearLayout card,
            TextView detailView,
            int topMarginDp
    ) {

        detailView.setMaxLines(4);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.topMargin = dpToPixels(topMarginDp);
        detailView.setLayoutParams(params);

        card.addView(detailView);
    }

    // ---------------------------------------------------------------
    // DELETE CONFIRMATION
    // ---------------------------------------------------------------

    private void showDeleteConfirmation(Event event) {

        new AlertDialog.Builder(this)

                .setTitle(R.string.delete_confirmation_title)

                .setMessage(
                        getString(
                                R.string.delete_confirmation_message,
                                event.getName()
                        )
                )

                .setPositiveButton(
                        R.string.delete_confirmation_action,
                        (dialog, which) -> {

                            boolean deleted =
                                    databaseHelper.deleteEvent(event.getId());

                            if (deleted) {

                                loadEventsFromDatabase();

                                Toast.makeText(
                                        MainActivity.this,
                                        R.string.event_deleted_successfully,
                                        Toast.LENGTH_SHORT
                                ).show();

                            } else {

                                Toast.makeText(
                                        MainActivity.this,
                                        R.string.database_delete_error,
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        }
                )

                .setNegativeButton(
                        R.string.cancel_button,
                        (dialog, which) -> dialog.dismiss()
                )

                .show();
    }

    // ---------------------------------------------------------------
    // DISPLAY DIMENSION HELPER
    // ---------------------------------------------------------------

    private int dpToPixels(int dp) {

        return Math.round(
                dp * getResources().getDisplayMetrics().density
        );
    }

    // ---------------------------------------------------------------
    // CLOSE DATABASE HELPER
    // ---------------------------------------------------------------

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
