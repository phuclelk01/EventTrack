package com.example.eventtrack;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

public class MainActivity extends Activity {

    private DatabaseHelper databaseHelper;

    private ListView listEvents;

    private TextView txtTotalEvents;

    private ArrayList<Event> events;

    private EventAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        databaseHelper = new DatabaseHelper(this);

        listEvents = findViewById(R.id.listEvents);

        txtTotalEvents = findViewById(
                R.id.txtTotalEvents
        );

        TextView txtEmpty = findViewById(
                R.id.txtEmpty
        );

        Button btnAddEvent = findViewById(
                R.id.btnAddEvent
        );

        events = new ArrayList<>();

        adapter = new EventAdapter(
                this,
                events,
                new EventAdapter.EventActionListener() {

                    @Override
                    public void onEdit(Event event) {

                        editEvent(event);
                    }

                    @Override
                    public void onDelete(Event event) {

                        confirmDelete(event);
                    }
                }
        );

        listEvents.setAdapter(adapter);

        listEvents.setEmptyView(txtEmpty);

        btnAddEvent.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    AddEventActivity.class
            );

            startActivity(intent);
        });
    }

    // LOAD SAVED EVENTS
    @Override
    protected void onResume() {

        super.onResume();

        loadEvents();
    }

    private void loadEvents() {

        events.clear();

        events.addAll(
                databaseHelper.getAllEvents()
        );

        adapter.notifyDataSetChanged();

        txtTotalEvents.setText(
                "Total Events: " + events.size()
        );
    }

    // EDIT EVENT
    private void editEvent(Event event) {

        Intent intent = new Intent(
                MainActivity.this,
                AddEventActivity.class
        );

        intent.putExtra(
                "event_id",
                event.getId()
        );

        startActivity(intent);
    }

    // DELETE CONFIRMATION
    private void confirmDelete(Event event) {

        new AlertDialog.Builder(this)

                .setTitle("Delete Event")

                .setMessage(
                        "Are you sure you want to delete "
                                + event.getName() + "?"
                )

                .setPositiveButton(
                        "Delete",
                        (dialog, which) -> {

                            boolean success =
                                    databaseHelper.deleteEvent(
                                            event.getId()
                                    );

                            if (success) {

                                loadEvents();

                                Toast.makeText(
                                        this,
                                        "Event deleted successfully",
                                        Toast.LENGTH_SHORT
                                ).show();

                            } else {

                                Toast.makeText(
                                        this,
                                        "Unable to delete event",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                        }
                )

                .setNegativeButton(
                        "Cancel",
                        (dialog, which) -> dialog.dismiss()
                )

                .show();
    }

    @Override
    protected void onDestroy() {

        super.onDestroy();

        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}