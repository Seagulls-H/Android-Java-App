package com.example.mhike.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.mhike.models.Hike;
import com.example.mhike.models.Observation;

import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "mhike.db";
    // tăng version để tạo lại bảng có weather + group_size
    private static final int DB_VERSION = 2;

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    // bật foreign key để ON DELETE CASCADE hoạt động
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // bảng hikes
        db.execSQL("CREATE TABLE hikes (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +
                "location TEXT NOT NULL," +
                "date TEXT NOT NULL," +
                "parking TEXT NOT NULL," +
                "length_km REAL NOT NULL," +
                "difficulty INTEGER NOT NULL," +
                "description TEXT," +
                "weather TEXT," +          // 👈 thêm
                "group_size INTEGER" +     // 👈 thêm
                ")"
        );

        // bảng observations (m lấy đúng kiểu m đang dùng)
        db.execSQL("CREATE TABLE observations (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "hike_id INTEGER NOT NULL," +
                "text TEXT NOT NULL," +
                "time TEXT NOT NULL," +
                "note TEXT," +
                "FOREIGN KEY(hike_id) REFERENCES hikes(id) ON DELETE CASCADE" +
                ")"
        );
    }

    // cho bài tập thì drop và tạo lại là đủ
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS observations");
        db.execSQL("DROP TABLE IF EXISTS hikes");
        onCreate(db);
    }

    // ========== HIKES ==========

    public long insertHike(Hike h) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", h.name);
        cv.put("location", h.location);
        cv.put("date", h.date);
        cv.put("parking", h.parking);
        cv.put("length_km", h.lengthKm);
        cv.put("difficulty", h.difficulty);
        cv.put("description", h.description);
        cv.put("weather", h.weather);
        cv.put("group_size", h.groupSize);
        return db.insert("hikes", null, cv);
    }

    public int updateHike(Hike h) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", h.name);
        cv.put("location", h.location);
        cv.put("date", h.date);
        cv.put("parking", h.parking);
        cv.put("length_km", h.lengthKm);
        cv.put("difficulty", h.difficulty);
        cv.put("description", h.description);
        cv.put("weather", h.weather);
        cv.put("group_size", h.groupSize);
        return db.update("hikes", cv, "id=?", new String[]{String.valueOf(h.id)});
    }

    public Hike getHike(long id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query("hikes",
                null,
                "id=?",
                new String[]{String.valueOf(id)},
                null, null, null);
        if (c != null && c.moveToFirst()) {
            Hike h = cursorToHike(c);
            c.close();
            return h;
        }
        return null;
    }

    public List<Hike> getAllHikes() {
        List<Hike> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query("hikes", null, null, null, null, null, "date DESC");
        if (c != null) {
            while (c.moveToNext()) {
                list.add(cursorToHike(c));
            }
            c.close();
        }
        return list;
    }

    public List<Hike> searchHikesByName(String keyword) {
        List<Hike> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        // nếu user bấm search mà để trống thì trả về hết
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllHikes();
        }

        String like = "%" + keyword.trim() + "%";

        // tìm theo name hoặc location cho tiện
        Cursor c = db.query(
                "hikes",
                null,
                "name LIKE ? OR location LIKE ?",
                new String[]{ like, like },
                null,
                null,
                "date DESC"
        );

        if (c != null) {
            while (c.moveToNext()) {
                Hike h = cursorToHike(c);
                list.add(h);
            }
            c.close();
        }

        return list;
    }

    public void deleteHike(long id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("hikes", "id=?", new String[]{String.valueOf(id)});
    }

    private Hike cursorToHike(Cursor c) {
        Hike h = new Hike();
        h.id = c.getLong(c.getColumnIndexOrThrow("id"));
        h.name = c.getString(c.getColumnIndexOrThrow("name"));
        h.location = c.getString(c.getColumnIndexOrThrow("location"));
        h.date = c.getString(c.getColumnIndexOrThrow("date"));
        h.parking = c.getString(c.getColumnIndexOrThrow("parking"));
        h.lengthKm = c.getDouble(c.getColumnIndexOrThrow("length_km"));
        h.difficulty = c.getInt(c.getColumnIndexOrThrow("difficulty"));
        h.description = c.getString(c.getColumnIndexOrThrow("description"));
        h.weather = c.getString(c.getColumnIndexOrThrow("weather"));
        h.groupSize = c.getInt(c.getColumnIndexOrThrow("group_size"));
        return h;
    }

    // ========== OBSERVATIONS ==========

    public long insertObservation(Observation o) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("hike_id", o.hikeId);
        cv.put("text", o.text);
        cv.put("time", o.time);
        cv.put("note", o.note);
        return db.insert("observations", null, cv);
    }

    public List<Observation> getObservationsForHike(long hikeId) {
        List<Observation> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query("observations",
                null,
                "hike_id=?",
                new String[]{String.valueOf(hikeId)},
                null, null,
                "time DESC");
        if (c != null) {
            while (c.moveToNext()) {
                Observation o = new Observation();
                o.id = c.getLong(c.getColumnIndexOrThrow("id"));
                o.hikeId = c.getLong(c.getColumnIndexOrThrow("hike_id"));
                o.text = c.getString(c.getColumnIndexOrThrow("text"));
                o.time = c.getString(c.getColumnIndexOrThrow("time"));
                o.note = c.getString(c.getColumnIndexOrThrow("note"));
                list.add(o);
            }
            c.close();
        }
        return list;
    }

    public void deleteObservation(long id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("observations", "id=?", new String[]{String.valueOf(id)});
    }

    public int updateObservation(Observation o) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("text", o.text);
        cv.put("time", o.time);
        cv.put("note", o.note);
        return db.update("observations", cv, "id=?", new String[]{String.valueOf(o.id)});
    }
}
