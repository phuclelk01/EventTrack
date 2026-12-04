package com.example.eventtrack;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;

import java.util.ArrayList;

public class EventAdapter extends ArrayAdapter<Event> {

    public interface EventActionListener {

        void onEdit(Event event);

        void onDelete(Event event);
    }

    private final EventActionListener listener;

    public EventAdapter(
            Context context,
            ArrayList<Event> events,
            EventActionListener listener
    ) {

        super(context, 0, events);

        this.listener = listener;
    }

    @Override
    public View getView(
            int position,
            View convertView,
            ViewGroup parent
    ) {

        if (convertView == null) {

            convertView = LayoutInflater
                    .from(getContext())
                    .inflate(
                            R.layout.item_event,
                            parent,
                            false
                    );
        }

        Event event = getItem(position);

        TextView txtName = convertView.findViewById(
                R.id.txtEventName
        );

        TextView txtDate = convertView.findViewById(
                R.id.txtEventDate
        );

        TextView txtLocation = convertView.findViewById(
                R.id.txtEventLocation
        );

        TextView txtOrganiser = convertView.findViewById(
                R.id.txtEventOrganiser
        );

        TextView txtType = convertView.findViewById(
                R.id.txtEventType
        );

        TextView txtStatus = convertView.findViewById(
                R.id.txtEventStatus
        );

        Button btnEdit = convertView.findViewById(
                R.id.btnEdit
        );

        Button btnDelete = convertView.findViewById(
                R.id.btnDelete
        );

        if (event != null) {

            txtName.setText(event.getName());

            txtDate.setText(
                    "Date: " + event.getDate()
            );

            txtLocation.setText(
                    "Location: " + event.getLocation()
            );

            txtOrganiser.setText(
                    "Organiser: " + event.getOrganiser()
            );

            txtType.setText(
                    "Type: " + event.getType()
            );

            txtStatus.setText(
                    "Status: " + event.getStatus()
            );

            switch (event.getStatus()) {

                case "Completed":

                    txtStatus.setTextColor(
                            Color.parseColor("#16A34A")
                    );
                    break;

                case "Cancelled":

                    txtStatus.setTextColor(
                            Color.parseColor("#DC2626")
                    );
                    break;

                default:

                    txtStatus.setTextColor(
                            Color.parseColor("#2563EB")
                    );
                    break;
            }

            btnEdit.setOnClickListener(v ->
                    listener.onEdit(event)
            );

            btnDelete.setOnClickListener(v ->
                    listener.onDelete(event)
            );
        }

        return convertView;
    }
}