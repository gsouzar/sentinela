package br.edu.sentinela.mobile;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import org.json.JSONArray;
import org.json.JSONObject;

/** Cópia local limitada do histórico de análises recebido da API. */
final class LocalHistory extends SQLiteOpenHelper {
  LocalHistory(Context context) { super(context, "sentinela_local.db", null, 1); }

  @Override public void onCreate(SQLiteDatabase db) {
    db.execSQL("CREATE TABLE analyses (id TEXT PRIMARY KEY, domain TEXT NOT NULL, risk TEXT NOT NULL, score INTEGER NOT NULL, payload TEXT NOT NULL, saved_at INTEGER NOT NULL)");
  }

  @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) { }

  synchronized void save(JSONArray rows) {
    SQLiteDatabase db = getWritableDatabase();
    db.beginTransaction();
    try {
      for (int i = 0; i < rows.length(); i++) {
        JSONObject item = rows.optJSONObject(i);
        if (item == null || item.optString("id").isBlank()) continue;
        ContentValues values = new ContentValues();
        values.put("id", item.optString("id"));
        values.put("domain", item.optString("domain", "(domínio não informado)"));
        values.put("risk", item.optString("risk", "UNKNOWN"));
        values.put("score", item.optInt("score"));
        values.put("payload", item.toString());
        values.put("saved_at", System.currentTimeMillis());
        db.insertWithOnConflict("analyses", null, values, SQLiteDatabase.CONFLICT_REPLACE);
      }
      db.execSQL("DELETE FROM analyses WHERE id NOT IN (SELECT id FROM analyses ORDER BY saved_at DESC LIMIT 100)");
      db.setTransactionSuccessful();
    } finally { db.endTransaction(); }
  }

  synchronized JSONArray list() {
    JSONArray rows = new JSONArray();
    try (Cursor c = getReadableDatabase().rawQuery("SELECT payload FROM analyses ORDER BY saved_at DESC LIMIT 100", null)) {
      while (c.moveToNext()) try { rows.put(new JSONObject(c.getString(0))); } catch (Exception ignored) { }
    }
    return rows;
  }

  synchronized void clear() { getWritableDatabase().delete("analyses", null, null); }
  synchronized void remove(String id) { getWritableDatabase().delete("analyses", "id=?", new String[]{id}); }
}
