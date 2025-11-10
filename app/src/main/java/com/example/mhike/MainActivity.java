package com.example.mhike;

import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mhike.adapters.HikeAdapter;
import com.example.mhike.db.DBHelper;
import com.example.mhike.models.Hike;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private DBHelper db;
    private HikeAdapter adapter;
    private RecyclerView rvHike;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DBHelper(this);

        TextView tvWelcome = findViewById(R.id.tvWelcome);
        TextView tvSubtitle = findViewById(R.id.tvSubtitle);

        int hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
        if (hour < 12) {
            tvWelcome.setText("Good morning!");
        } else if (hour < 18) {
            tvWelcome.setText("Good afternoon!");
        } else {
            tvWelcome.setText("Good evening!");
        }

        // toolbar
        MaterialToolbar toolbar = findViewById(R.id.topAppBar);
        toolbar.setOnMenuItemClickListener(this::onMenuItemClick);

        // recycler
        rvHike = findViewById(R.id.recyclerHikes);
        rvHike.setLayoutManager(new LinearLayoutManager(this));

        adapter = new HikeAdapter(new HikeAdapter.OnItemClick() {
            @Override
            public void onClick(Hike item) {
                Intent i = new Intent(MainActivity.this, HikeDetailActivity.class);
                i.putExtra("id", item.id);
                startActivity(i);
            }

            @Override
            public void onLongClick(Hike item) {
                // nếu muốn giữ để xoá/sửa thì xử lý ở đây
            }
        });
        rvHike.setAdapter(adapter);

        // 👇 ID thật trong XML là fabAdd nha
        FloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setOnClickListener(v -> {
            Intent i = new Intent(this, AddEditHikeActivity.class);
            startActivity(i);
        });

        // swipe để xoá
        attachSwipeToDelete();

        refresh();
    }

    private void attachSwipeToDelete() {
        ItemTouchHelper.SimpleCallback callback =
                new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
                    @Override
                    public boolean onMove(@NonNull RecyclerView recyclerView,
                                          @NonNull RecyclerView.ViewHolder viewHolder,
                                          @NonNull RecyclerView.ViewHolder target) {
                        return false;
                    }

                    @Override
                    public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                        int pos = viewHolder.getBindingAdapterPosition();
                        Hike h = adapter.getItem(pos);
                        db.deleteHike(h.id);
                        adapter.removeAt(pos);
                        Snackbar.make(rvHike, "Trip deleted", Snackbar.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onChildDraw(@NonNull Canvas c,
                                            @NonNull RecyclerView recyclerView,
                                            @NonNull RecyclerView.ViewHolder viewHolder,
                                            float dX, float dY,
                                            int actionState, boolean isCurrentlyActive) {
                        super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);

                        if (actionState == ItemTouchHelper.ACTION_STATE_SWIPE && dX < 0) {
                            // nền đỏ
                            Paint paint = new Paint();
                            paint.setColor(Color.parseColor("#F44336"));
                            float left = viewHolder.itemView.getRight() + dX;
                            float top = viewHolder.itemView.getTop();
                            float right = viewHolder.itemView.getRight();
                            float bottom = viewHolder.itemView.getBottom();
                            c.drawRect(left, top, right, bottom, paint);

                            // icon thùng rác
                            Drawable icon = ContextCompat.getDrawable(MainActivity.this,
                                    android.R.drawable.ic_menu_delete);
                            if (icon != null) {
                                int iconMargin = (viewHolder.itemView.getHeight() - icon.getIntrinsicHeight()) / 2;
                                int iconLeft = viewHolder.itemView.getRight() - iconMargin - icon.getIntrinsicWidth();
                                int iconRight = viewHolder.itemView.getRight() - iconMargin;
                                int iconTop = viewHolder.itemView.getTop() + iconMargin;
                                int iconBottom = iconTop + icon.getIntrinsicHeight();
                                icon.setBounds(iconLeft, iconTop, iconRight, iconBottom);
                                icon.draw(c);
                            }
                        }
                    }
                };

        new ItemTouchHelper(callback).attachToRecyclerView(rvHike);
    }

    private boolean onMenuItemClick(MenuItem item) {
        // trong res/menu/menu_main.xml id là action_search
        if (item.getItemId() == R.id.action_search) {
            Intent i = new Intent(this, SearchActivity.class);
            startActivity(i);
            return true;
        }
        return false;
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        List<Hike> list = db.getAllHikes();
        adapter.submit(list);
    }
}
