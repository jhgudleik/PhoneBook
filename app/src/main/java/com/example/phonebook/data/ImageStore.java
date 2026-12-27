package com.example.phonebook.data;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.UUID;

/**
 * Работа с файлами аватаров во внутренней памяти приложения.
 *
 * <p>Выбранное фото копируется в {@code filesDir/avatars} с уменьшением до
 * {@link #SAVE_MAX} px — так не нужно хранить разрешения на доступ к галерее,
 * а загрузка картинок в списке остаётся быстрой.</p>
 */
public final class ImageStore {

    private static final String DIR_NAME = "avatars";
    /** Максимальная сторона аватара при сохранении. */
    private static final int SAVE_MAX = 512;

    private ImageStore() {
    }

    /** Копирует картинку по {@code uri} в память приложения, возвращает путь к файлу или null. */
    @Nullable
    public static String save(@Nullable Context context, @Nullable Uri source) {
        if (context == null || source == null) {
            return null;
        }
        try {
            // 1. Определяем размер исходного изображения.
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream in = context.getContentResolver().openInputStream(source)) {
                if (in == null) {
                    return null;
                }
                BitmapFactory.decodeStream(in, null, bounds);
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                return null;
            }

            // 2. Декодируем с пропуском пикселей, чтобы не перегрузить память.
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sampleSize(Math.max(bounds.outWidth, bounds.outHeight), SAVE_MAX);
            Bitmap bitmap;
            try (InputStream in = context.getContentResolver().openInputStream(source)) {
                if (in == null) {
                    return null;
                }
                bitmap = BitmapFactory.decodeStream(in, null, options);
            }
            if (bitmap == null) {
                return null;
            }

            // 3. Сохраняем копию в JPEG.
            File file = new File(avatarsDir(context), UUID.randomUUID() + ".jpg");
            try (OutputStream out = new FileOutputStream(file)) {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out);
            }
            bitmap.recycle();
            return file.getAbsolutePath();
        } catch (IOException | SecurityException e) {
            return null;
        }
    }

    /** Загружает аватар размером не больше {@code maxSize} px; null, если файла нет. */
    @Nullable
    public static Bitmap load(@Nullable String path, int maxSize) {
        if (path == null) {
            return null;
        }
        File file = new File(path);
        if (!file.exists()) {
            return null;
        }
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, bounds);
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                return null;
            }
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sampleSize(Math.max(bounds.outWidth, bounds.outHeight), maxSize);
            return BitmapFactory.decodeFile(path, options);
        } catch (OutOfMemoryError e) {
            return null;
        }
    }

    /** Удаляет файл аватара (вызывается при удалении/замене контакта). */
    public static void delete(@Nullable String path) {
        if (path == null) {
            return;
        }
        File file = new File(path);
        if (file.exists()) {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        }
    }

    private static File avatarsDir(Context context) {
        File dir = new File(context.getFilesDir(), DIR_NAME);
        if (!dir.exists()) {
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
        }
        return dir;
    }

    private static int sampleSize(int originalMax, int targetMax) {
        int sample = 1;
        while (originalMax / (sample * 2) >= targetMax) {
            sample *= 2;
        }
        return sample;
    }
}
