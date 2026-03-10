package com.suitexen.fluffly.utils.reminders;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.net.Uri;
import java.io.InputStream;

public class ImageHelper {

    // বিটম্যাপকে গোল করে কাটার মেথড
    public static Bitmap getCircularBitmap(Bitmap bitmap) {
        if (bitmap == null) return null;

        Bitmap output = Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(output);

        final int color = 0xff424242;
        final Paint paint = new Paint();
        final Rect rect = new Rect(0, 0, bitmap.getWidth(), bitmap.getHeight());

        paint.setAntiAlias(true);
        canvas.drawARGB(0, 0, 0, 0);
        paint.setColor(color);

        // বৃত্ত আঁকা
        canvas.drawCircle(bitmap.getWidth() / 2f, bitmap.getHeight() / 2f, bitmap.getWidth() / 2f, paint);

        // ছবির সাথে বৃত্তের ইন্টারসেকশন করা
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        canvas.drawBitmap(bitmap, rect, rect, paint);

        return output;
    }

    // পাথ থেকে বিটম্যাপ লোড করা
    public static Bitmap getBitmapFromPath(Context context, String path) {
        try {
            Uri uri = Uri.parse(path);
            InputStream inputStream = context.getContentResolver().openInputStream(uri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);

            // ছবি বেশি বড় হলে রিসাইজ করা ভালো (মেমোরি সেভের জন্য)
            return Bitmap.createScaledBitmap(bitmap, 200, 200, false);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}