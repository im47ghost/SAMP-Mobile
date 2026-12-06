package com.samp.mobile.launcher.util;

import android.content.Context;
import android.content.res.AssetManager;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class ConfigValidator {
    private static final String TAG = "ConfigValidator";

    public static void validateConfigFiles(Context context) {
        File externalFilesDir = context.getExternalFilesDir(null);

        if (externalFilesDir == null) {
            Log.e(TAG, "External files directory is unavailable");
            return;
        }

        File file = new File(externalFilesDir, "SAMP/settings.ini");
        File parent = file.getParentFile();

        if (parent == null ||
                (!parent.isDirectory() && !parent.mkdirs())) {
            Log.e(TAG, "Cannot create settings directory: " + parent);
            return;
        }

        if (!file.isFile() || file.length() == 0) {
            if (!copyAsset(context.getAssets(), "settings.ini",
                    file.toString())) {
                Log.e(TAG, "Failed to create settings.ini");
                return;
            }
        }

        if (!file.isFile() || file.length() == 0) {
            Log.e(TAG, "Settings file is missing or empty: " + file);
        } else {
            Log.i(TAG, "Settings file ready: " + file);
        }
    }

    static boolean copyAsset(AssetManager assetManager,
                             String source, String destination) {
        try (InputStream input = assetManager.open(source);
             OutputStream output = new FileOutputStream(destination)) {
            copyFile(input, output);
            output.flush();
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Asset copy failed: " + source, e);
            return false;
        }
    }

    static void copyFile(InputStream inputStream,
                         OutputStream outputStream) throws IOException {
        byte[] buffer = new byte[1024];
        int read;

        while ((read = inputStream.read(buffer)) != -1) {
            outputStream.write(buffer, 0, read);
        }
    }
}
