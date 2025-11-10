package com.example.mhike;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mhike.adapters.ObservationAdapter;
import com.example.mhike.db.DBHelper;
import com.example.mhike.models.Hike;
import com.example.mhike.models.Observation;
import com.google.android.material.snackbar.Snackbar;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HikeDetailActivity extends AppCompatActivity {

    private long id;
    private DBHelper db;
    private ObservationAdapter adapter;
    private RecyclerView rvObs;

    private TextView tvTitle, tvLocation, tvDate, tvLength, tvDifficulty,
            tvParking, tvWeather, tvGroupSize, tvDescription;

    private Hike currentHike;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hike_detail);

        db = new DBHelper(this);
        id = getIntent().getLongExtra("id", -1);

        if (id <= 0) {
            Snackbar.make(findViewById(android.R.id.content),
                    "Invalid trip id", Snackbar.LENGTH_LONG).show();
            finish();
            return;
        }

        // detail views
        tvTitle = findViewById(R.id.tvTitle);
        tvLocation = findViewById(R.id.tvLocation);
        tvDate = findViewById(R.id.tvDate);
        tvLength = findViewById(R.id.tvLength);
        tvDifficulty = findViewById(R.id.tvDifficulty);
        tvParking = findViewById(R.id.tvParking);
        tvWeather = findViewById(R.id.tvWeather);
        tvGroupSize = findViewById(R.id.tvGroupSize);
        tvDescription = findViewById(R.id.tvDescription);

        Button btnEdit = findViewById(R.id.btnEdit);
        Button btnDelete = findViewById(R.id.btnDelete);
        Button btnViewMap = findViewById(R.id.btnViewMap);

        loadHikeAndDisplay();

        // map
        btnViewMap.setOnClickListener(v -> {
            if (currentHike != null && currentHike.location != null && !currentHike.location.trim().isEmpty()) {
                Uri gmmIntentUri = Uri.parse("geo:0,0?q=" + Uri.encode(currentHike.location));
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                mapIntent.setPackage("com.google.android.apps.maps");
                try {
                    startActivity(mapIntent);
                } catch (Exception ex) {
                    startActivity(new Intent(Intent.ACTION_VIEW, gmmIntentUri));
                }
            } else {
                Snackbar.make(v, "The trip has no location to open the map", Snackbar.LENGTH_SHORT).show();
            }
        });

        // edit
        btnEdit.setOnClickListener(v -> {
            Intent i = new Intent(this, AddEditHikeActivity.class);
            i.putExtra("id", id);
            startActivity(i);
        });

        // delete trip
        btnDelete.setOnClickListener(v -> {
            db.deleteHike(id);
            Snackbar.make(v, "Trip deleted", Snackbar.LENGTH_SHORT).show();
            finish();
        });

        // recycler
        rvObs = findViewById(R.id.recyclerObservations);
        rvObs.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ObservationAdapter(
                this::showEditObservationDialog,
                o -> {
                    db.deleteObservation(o.id);
                    Snackbar.make(rvObs, "Deleted observation", Snackbar.LENGTH_SHORT).show();
                    refreshObs();
                }
        );
        rvObs.setAdapter(adapter);

        // add form
        EditText etText = findViewById(R.id.etObsText);
        EditText etTime = findViewById(R.id.etObsTime);
        EditText etNote = findViewById(R.id.etObsNote);
        Button btnAdd = findViewById(R.id.btnAddObs);

        etTime.setText(new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date()));

        btnAdd.setOnClickListener(v -> {
            String text = etText.getText().toString().trim();
            String time = etTime.getText().toString().trim();
            if (text.isEmpty() || time.isEmpty()) {
                Snackbar.make(v, "Missing required field", Snackbar.LENGTH_SHORT).show();
                return;
            }

            Observation o = new Observation();
            o.hikeId = id;
            o.text = text;
            o.time = time;
            o.note = etNote.getText().toString().trim();

            // CHECK kết quả insert
            long newId = db.insertObservation(o);
            if (newId == -1) {
                // thường là do foreign key: hike này không tồn tại trong bảng hikes
                Snackbar.make(v, "Cannot add observation for this trip", Snackbar.LENGTH_LONG).show();
                return;
            }

            etText.setText("");
            etNote.setText("");
            Snackbar.make(v, "Added observation", Snackbar.LENGTH_SHORT).show();

            refreshObs();               // load lại list
            rvObs.scrollToPosition(0);  // nhảy lên đầu cho thấy item mới
        });
    }

    private void loadHikeAndDisplay() {
        currentHike = db.getHike(id);
        if (currentHike == null) {
            Snackbar.make(findViewById(android.R.id.content),
                    "Trip not found", Snackbar.LENGTH_LONG).show();
            finish();
            return;
        }

        tvTitle.setText(currentHike.name != null ? currentHike.name : "-");
        tvLocation.setText(currentHike.location != null ? currentHike.location : "-");
        tvDate.setText(currentHike.date != null ? currentHike.date : "-");
        tvLength.setText(currentHike.lengthKm + " km");
        tvDifficulty.setText(String.valueOf(currentHike.difficulty));

        String parkingVal = String.valueOf(currentHike.parking);
        if (parkingVal.equalsIgnoreCase("yes")
                || parkingVal.equalsIgnoreCase("true")
                || parkingVal.equalsIgnoreCase("1")) {
            tvParking.setText("Yes");
        } else if (parkingVal.equalsIgnoreCase("no")
                || parkingVal.equalsIgnoreCase("false")
                || parkingVal.equalsIgnoreCase("0")) {
            tvParking.setText("No");
        } else {
            tvParking.setText(parkingVal);
        }

        tvWeather.setText(
                currentHike.weather != null && !currentHike.weather.isEmpty()
                        ? currentHike.weather : "-"
        );

        tvGroupSize.setText(
                currentHike.groupSize > 0
                        ? String.valueOf(currentHike.groupSize)
                        : "-"
        );

        tvDescription.setText(
                currentHike.description != null && !currentHike.description.isEmpty()
                        ? currentHike.description : "-"
        );
    }

    private void showEditObservationDialog(Observation o) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit observation");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        final EditText etText = new EditText(this);
        etText.setHint("Content");
        etText.setText(o.text);
        layout.addView(etText);

        final EditText etTime = new EditText(this);
        etTime.setHint("Time (yyyy-MM-dd HH:mm)");
        etTime.setText(o.time);
        layout.addView(etTime);

        final EditText etNote = new EditText(this);
        etNote.setHint("Note");
        etNote.setText(o.note);
        layout.addView(etNote);

        builder.setView(layout);

        builder.setPositiveButton("Save", (dialog, which) -> {
            o.text = etText.getText().toString().trim();
            o.time = etTime.getText().toString().trim();
            o.note = etNote.getText().toString().trim();

            db.updateObservation(o);
            Snackbar.make(findViewById(android.R.id.content),
                    "Updated observations", Snackbar.LENGTH_SHORT).show();
            refreshObs();
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        builder.show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHikeAndDisplay();
        refreshObs();
    }

    private void refreshObs() {
        List<Observation> list = db.getObservationsForHike(id);
        if (list == null) list = new ArrayList<>();
        adapter.submit(list);
    }
}
