/*
 * Projet : AgriTech Maroc
 * Fichier : ImageUtils.java
 * Description : Utilitaire de décodage et rotation EXIF pour l'affichage des photos capturées
 * Responsable(s) :
 * - Azalmi Aboubaker
 * - Jakani Mohamed
 */
package com.emsi.agritechmaroc;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;

import java.io.IOException;

public final class ImageUtils {

    private ImageUtils() {
    }

    public static Bitmap decodeScaledBitmap(String path, int maxDimension) {
        if (path == null) {
            return null;
        }
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, bounds);

        int inSampleSize = 1;
        while ((bounds.outWidth / inSampleSize) > maxDimension
                || (bounds.outHeight / inSampleSize) > maxDimension) {
            inSampleSize *= 2;
        }

        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = inSampleSize;
        Bitmap bitmap = BitmapFactory.decodeFile(path, opts);
        if (bitmap == null) {
            return null;
        }
        return applyExifRotation(bitmap, path);
    }

    private static Bitmap applyExifRotation(Bitmap bitmap, String path) {
        try {
            ExifInterface exif = new ExifInterface(path);
            int orientation = exif.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
            );
            int degrees = 0;
            if (orientation == ExifInterface.ORIENTATION_ROTATE_90) {
                degrees = 90;
            } else if (orientation == ExifInterface.ORIENTATION_ROTATE_180) {
                degrees = 180;
            } else if (orientation == ExifInterface.ORIENTATION_ROTATE_270) {
                degrees = 270;
            }
            if (degrees == 0) {
                return bitmap;
            }
            Matrix matrix = new Matrix();
            matrix.postRotate(degrees);
            return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
        } catch (IOException e) {
            return bitmap;
        }
    }
}
