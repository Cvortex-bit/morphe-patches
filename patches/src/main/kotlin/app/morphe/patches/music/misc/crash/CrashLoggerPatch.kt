/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.music.misc.crash

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.music.misc.extension.sharedExtensionPatch
import app.morphe.patches.music.shared.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import app.morphe.patches.music.shared.MusicActivityOnCreateFingerprint

private const val EXTENSION_CLASS = "Lapp/morphe/extension/music/patches/CrashLoggerPatch;"

/**
 * Copies the stack trace of an uncaught exception to the clipboard and shows a toast,
 * so the log can be reported from the phone without a computer.
 */
val crashLoggerPatch = patch(
    name = "Copy crash logs",
    description = "Copies the stack trace of a crash to the clipboard and shows a toast.",
) {
    dependsOn(
        sharedExtensionPatch,
    )

    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    execute {
        MusicActivityOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $EXTENSION_CLASS->install(Landroid/app/Activity;)V"
        )
    }
}
