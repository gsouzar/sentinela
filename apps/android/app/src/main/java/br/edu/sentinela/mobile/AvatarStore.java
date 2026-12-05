package br.edu.sentinela.mobile;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import java.io.InputStream;

/** Stores a small avatar inside app-private storage. */
final class AvatarStore {
  private static final String FILE = "profile-avatar.jpg";
  private final Context context;
  AvatarStore(Context context) { this.context = context.getApplicationContext(); }

  synchronized boolean save(Uri uri) {
    try (InputStream in = context.getContentResolver().openInputStream(uri)) {
      if (in == null) return false;
      Bitmap source = BitmapFactory.decodeStream(in);
      if (source == null) return false;
      int size = Math.min(source.getWidth(), source.getHeight());
      Bitmap square = Bitmap.createBitmap(source, (source.getWidth()-size)/2, (source.getHeight()-size)/2, size, size);
      Bitmap scaled = Bitmap.createScaledBitmap(square, 512, 512, true);
      try (java.io.FileOutputStream out = context.openFileOutput(FILE, Context.MODE_PRIVATE)) {
        boolean ok = scaled.compress(Bitmap.CompressFormat.JPEG, 86, out);
        out.flush();
        return ok;
      } finally {
        if (scaled != square) scaled.recycle();
        if (square != source) square.recycle();
        source.recycle();
      }
    } catch (Exception e) { return false; }
  }

  synchronized Bitmap load() { return BitmapFactory.decodeFile(new java.io.File(context.getFilesDir(), FILE).getAbsolutePath()); }
  synchronized void clear() { new java.io.File(context.getFilesDir(), FILE).delete(); }
}
