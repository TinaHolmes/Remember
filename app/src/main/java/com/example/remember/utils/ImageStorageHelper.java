// ImageStorageHelper.java
package com.example.remember.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class ImageStorageHelper {

    private static final String AVATAR_FILENAME = "avatar_%s.png"; // %s 是用户ID

    /**
     * 保存头像到应用私有目录
     * @param context 上下文
     * @param userId 用户ID
     * @param bitmap 头像图片
     * @return 保存成功返回true
     */
    public static boolean saveAvatar(Context context, String userId, Bitmap bitmap) {
        if (bitmap == null) return false;

        try {
            File avatarFile = getAvatarFile(context, userId);

            FileOutputStream fos = new FileOutputStream(avatarFile);
            bitmap.compress(Bitmap.CompressFormat.PNG, 80, fos);
            fos.close();

            Log.d("ImageStorage", "头像保存成功: " + avatarFile.getAbsolutePath());
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static File getAvatarFile(Context context, String userId) {
        File dir = context.getFilesDir();
        return new File(dir, String.format(AVATAR_FILENAME, userId));
    }

    /**
     * 加载头像
     * @param context 上下文
     * @param userId 用户ID
     * @return 头像Bitmap，如果没有则返回null
     */
    public static Bitmap loadAvatar(Context context, String userId) {
        try {
            File dir = context.getFilesDir();
            File avatarFile = new File(dir, String.format(AVATAR_FILENAME, userId));

            if (avatarFile.exists()) {
                return BitmapFactory.decodeFile(avatarFile.getAbsolutePath());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 删除头像
     * @param context 上下文
     * @param userId 用户ID
     */
    public static void deleteAvatar(Context context, String userId) {
        try {
            File dir = context.getFilesDir();
            File avatarFile = new File(dir, String.format(AVATAR_FILENAME, userId));
            if (avatarFile.exists()) {
                avatarFile.delete();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}