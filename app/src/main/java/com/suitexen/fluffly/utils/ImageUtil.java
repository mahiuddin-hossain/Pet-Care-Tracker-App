package com.suitexen.fluffly.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Log;
import android.widget.ImageView;

import java.io.InputStream;

public class ImageUtil {

    private static final String TAG = "ImageUtil";
    private static final int MAX_IMAGE_SIZE = 1024; // Max width/height

    /**
     * Load image from URI and set to ImageView
     * Handles URI permission and memory issues
     */
    public static void loadImageFromUri(Context context, Uri imageUri, ImageView imageView, int placeholderResId) {
        if (imageUri == null || context == null || imageView == null) {
            if (imageView != null && placeholderResId != 0) {
                imageView.setImageResource(placeholderResId);
            }
            return;
        }

        try {
            // First try direct URI loading
            imageView.setImageURI(null); // Clear cache
            imageView.setImageURI(imageUri);

            // Check if image loaded successfully
            if (imageView.getDrawable() == null) {
                // If failed, try loading with BitmapFactory
                loadBitmapFromUri(context, imageUri, imageView, placeholderResId);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading image from URI: " + e.getMessage());
            if (placeholderResId != 0) {
                imageView.setImageResource(placeholderResId);
            }
        }
    }

    /**
     * Load bitmap from URI with memory optimization
     */
    private static void loadBitmapFromUri(Context context, Uri imageUri, ImageView imageView, int placeholderResId) {
        try {
            InputStream inputStream = context.getContentResolver().openInputStream(imageUri);
            if (inputStream != null) {
                // Decode with inSampleSize to avoid memory issues
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inJustDecodeBounds = true;
                BitmapFactory.decodeStream(inputStream, null, options);
                inputStream.close();

                // Calculate inSampleSize
                options.inSampleSize = calculateInSampleSize(options, MAX_IMAGE_SIZE, MAX_IMAGE_SIZE);
                options.inJustDecodeBounds = false;

                // Decode actual bitmap
                inputStream = context.getContentResolver().openInputStream(imageUri);
                if (inputStream != null) {
                    Bitmap bitmap = BitmapFactory.decodeStream(inputStream, null, options);
                    inputStream.close();

                    if (bitmap != null) {
                        imageView.setImageBitmap(bitmap);
                    } else if (placeholderResId != 0) {
                        imageView.setImageResource(placeholderResId);
                    }
                }
            } else if (placeholderResId != 0) {
                imageView.setImageResource(placeholderResId);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading bitmap from URI: " + e.getMessage());
            if (placeholderResId != 0) {
                imageView.setImageResource(placeholderResId);
            }
        }
    }

    /**
     * Calculate sample size for bitmap decoding
     */
    private static int calculateInSampleSize(BitmapFactory.Options options, int reqWidth, int reqHeight) {
        final int height = options.outHeight;
        final int width = options.outWidth;
        int inSampleSize = 1;

        if (height > reqHeight || width > reqWidth) {
            final int halfHeight = height / 2;
            final int halfWidth = width / 2;

            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2;
            }
        }

        return inSampleSize;
    }

    /**
     * Load image with default placeholder
     */
    public static void loadImageFromUri(Context context, Uri imageUri, ImageView imageView) {
        loadImageFromUri(context, imageUri, imageView, 0);
    }

    /**
     * Load image from URI string
     */
    public static void loadImageFromUriString(Context context, String uriString, ImageView imageView, int placeholderResId) {
        if (uriString == null || uriString.isEmpty()) {
            if (placeholderResId != 0) {
                imageView.setImageResource(placeholderResId);
            }
            return;
        }

        try {
            Uri imageUri = Uri.parse(uriString);
            loadImageFromUri(context, imageUri, imageView, placeholderResId);
        } catch (Exception e) {
            Log.e(TAG, "Error parsing URI string: " + e.getMessage());
            if (placeholderResId != 0) {
                imageView.setImageResource(placeholderResId);
            }
        }
    }
}