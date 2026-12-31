package com.universe.app;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Base64;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
public final class ImageUtils 
{
    private ImageUtils() 
    {
    }
    public static Bitmap decode(String base64) 
    {
        if (base64 == null || base64.isEmpty()) 
        {
            return null;
        }
        try 
        {
            byte[] bytes = Base64.decode(base64, Base64.DEFAULT);
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);
            int sample = 1;
            while (bounds.outWidth / sample > 2048 || bounds.outHeight / sample > 2048) 
            {
                sample *= 2;
            }
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sample;
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
        }
        catch (Exception e) 
        {
            return null;
        }
    }
    public static String encode(Bitmap bitmap) 
    {
        return encode(bitmap, 70);
    }
    public static String encode(Bitmap bitmap, int quality) 
    {
        if (bitmap == null) 
        {
            return "";
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out);
        return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP);
    }
    public static Bitmap loadScaledBitmap(Context context, Uri uri, int maxSize) 
    {
        try 
        {
            InputStream input = context.getContentResolver().openInputStream(uri);
            if (input == null) 
            {
                return null;
            }
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] chunk = new byte[8192];
            int read;
            while ((read = input.read(chunk)) != -1) 
            {
                buffer.write(chunk, 0, read);
                if (buffer.size() > 5 * 1024 * 1024) 
                {
                    input.close();
                    return null;
                }
            }
            input.close();
            byte[] bytes = buffer.toByteArray();
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);
            int sample = 1;
            while (bounds.outWidth / sample > maxSize * 2 || bounds.outHeight / sample > maxSize * 2) 
            {
                sample *= 2;
            }
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sample;
            Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
            if (bitmap == null) 
            {
                return null;
            }
            int width = bitmap.getWidth();
            int height = bitmap.getHeight();
            float scale = Math.min(1f, (float) maxSize / Math.max(width, height));
            if (scale < 1f) 
            {
                bitmap = Bitmap.createScaledBitmap(bitmap, Math.round(width * scale), Math.round(height * scale), true);
            }
            return bitmap;
        }
        catch (Exception e) 
        {
            return null;
        }
    }
}
