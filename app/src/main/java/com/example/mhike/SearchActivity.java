package com.example.mhike;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mhike.adapters.HikeAdapter;
import com.example.mhike.db.DBHelper;
import com.example.mhike.models.Hike;

import java.util.List;

public class SearchActivity extends AppCompatActivity {

    private DBHelper db;
    private HikeAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);
        db = new DBHelper(this);

        EditText etQuery = findViewById(R.id.etQuery);
        Button btnSearch = findViewById(R.id.btnSearch);
        RecyclerView rv = findViewById(R.id.recyclerResults);
        rv.setLayoutManager(new LinearLayoutManager(this));

        adapter = new HikeAdapter(new HikeAdapter.OnItemClick() {
            @Override public void onClick(Hike hike) {
                Intent i = new Intent(SearchActivity.this, HikeDetailActivity.class);
                i.putExtra("id", hike.id);
                startActivity(i);
            }
            @Override public void onLongClick(Hike hike) { /* no-op */ }
        });
        rv.setAdapter(adapter);

        btnSearch.setOnClickListener(v -> {
            String q = etQuery.getText().toString().trim();
            List<Hike> list = db.searchHikesByName(q);
            adapter.submit(list);
        });
    }
}
