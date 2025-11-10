package com.example.mhike;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mhike.db.DBHelper;
import com.example.mhike.models.Hike;

import java.util.Calendar;
import java.util.Locale;

public class AddEditHikeActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "id";

    private EditText etName, etLocation, etDate, etParking, etLength, etDifficulty,
            etDescription, etGroupSize;
    private Spinner spnWeather;
    private DBHelper db;
    private long editingId = -1;
    private ArrayAdapter<CharSequence> weatherAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_hike);

        db = new DBHelper(this);

        etName = findViewById(R.id.etName);
        etLocation = findViewById(R.id.etLocation);
        etDate = findViewById(R.id.etDate);
        etParking = findViewById(R.id.etParking);
        etLength = findViewById(R.id.etLength);
        etDifficulty = findViewById(R.id.etDifficulty);
        etDescription = findViewById(R.id.etDescription);
        spnWeather = findViewById(R.id.spnWeather);
        etGroupSize = findViewById(R.id.etGroupSize);
        Button btnSave = findViewById(R.id.btnSave);

        // Chọn ngày thay vì nhập tay
        etDate.setFocusable(false);
        etDate.setClickable(true);
        etDate.setOnClickListener(v -> showDatePicker());

        // spinner cho weather
        weatherAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.weather_options,
                android.R.layout.simple_spinner_item
        );
        weatherAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnWeather.setAdapter(weatherAdapter);

        // check edit hay add
        editingId = getIntent().getLongExtra(EXTRA_ID, -1);
        if (editingId != -1) {
            Hike h = db.getHike(editingId);
            if (h != null) {
                etName.setText(h.name);
                etLocation.setText(h.location);
                etDate.setText(h.date);
                etParking.setText(h.parking);
                etLength.setText(String.valueOf(h.lengthKm));
                etDifficulty.setText(String.valueOf(h.difficulty));
                etDescription.setText(h.description);

                if (h.weather != null) {
                    int pos = weatherAdapter.getPosition(h.weather);
                    if (pos >= 0) spnWeather.setSelection(pos);
                }

                if (h.groupSize > 0) {
                    etGroupSize.setText(String.valueOf(h.groupSize));
                }
            }
        }

        btnSave.setOnClickListener(v -> saveHike());
    }

    private void showDatePicker() {
        final Calendar c = Calendar.getInstance();
        int y = c.get(Calendar.YEAR);
        int m = c.get(Calendar.MONTH);
        int d = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dp = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String dateStr = String.format(Locale.getDefault(),
                            "%02d/%02d/%04d", dayOfMonth, month + 1, year);
                    etDate.setText(dateStr);
                },
                y, m, d
        );
        dp.show();
    }

    private void saveHike() {
        String name = etName.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String parking = etParking.getText().toString().trim();
        String lengthStr = etLength.getText().toString().trim();
        String diffStr = etDifficulty.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String weather = spnWeather.getSelectedItem() != null
                ? spnWeather.getSelectedItem().toString()
                : "";

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(location) ||
                TextUtils.isEmpty(date) || TextUtils.isEmpty(parking) ||
                TextUtils.isEmpty(lengthStr) || TextUtils.isEmpty(diffStr)) {
            Toast.makeText(this, "Please fill in all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double lengthKm = Double.parseDouble(lengthStr);
        int difficulty = Integer.parseInt(diffStr);

        int groupSize = 0;
        String groupSizeStr = etGroupSize.getText().toString().trim();
        if (!groupSizeStr.isEmpty()) {
            groupSize = Integer.parseInt(groupSizeStr);
        }

        Hike h = new Hike();
        h.name = name;
        h.location = location;
        h.date = date;
        h.parking = parking;
        h.lengthKm = lengthKm;
        h.difficulty = difficulty;
        h.description = description;
        h.weather = weather;
        h.groupSize = groupSize;

        if (editingId == -1) {
            db.insertHike(h);
            Toast.makeText(this, "Trip added", Toast.LENGTH_SHORT).show();
        } else {
            h.id = editingId;
            db.updateHike(h);
            Toast.makeText(this, "Trip updated", Toast.LENGTH_SHORT).show();
        }

        finish();
    }
}
