/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.music.patches;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import java.io.PrintWriter;
import java.io.StringWriter;

import app.morphe.extension.shared.Utils;

/**
 * Installs a crash handler that copies the stack trace to the clipboard and shows a toast,
 * so a crash can be reported from the phone without a computer or adb.
 */
public final class CrashLoggerPatch {
    private static final String TAG = "MorpheCrash";
    private static boolean installed;

    private CrashLoggerPatch() {
    }

    /**
     * Injection point. Called when the main activity is created.
     */
    public static void install() {
        if (installed) {
            return;
        }
        installed = true;

        final Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();

        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            final String log = buildLog(throwable);

            try {
                Log.e(TAG, log);
            } catch (Throwable ignored) {
            }

            try {
                Context context = Utils.getContext();
                if (context != null) {
                    ClipboardManager clipboard =
                            (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (clipboard != null) {
                        clipboard.setPrimaryClip(ClipData.newPlainText("Morphe crash log", log));
                    }
                    new Handler(Looper.getMainLooper()).post(() ->
                            Toast.makeText(context, "Crash log copied to clipboard", Toast.LENGTH_LONG).show());
                }
            } catch (Throwable ex) {
                Log.e(TAG, "Could not copy the crash log", ex);
            }

            try {
                // Give the clipboard and toast a moment to reach the system before the process dies.
                Thread.sleep(1500);
            } catch (InterruptedException ignored) {
            }

            if (previous != null) {
                previous.uncaughtException(thread, throwable);
            }
        });
    }

    private static String buildLog(Throwable throwable) {
        StringWriter writer = new StringWriter();
        writer.append("Morphe crash log\n")
                .append(Build.MANUFACTURER).append(' ').append(Build.MODEL)
                .append(" / Android ").append(Build.VERSION.RELEASE)
                .append(" (SDK ").append(String.valueOf(Build.VERSION.SDK_INT)).append(")\n\n");
        throwable.printStackTrace(new PrintWriter(writer));
        return writer.toString();
    }
}
