package com.compress.zstd.utils

import java.io.File
import java.nio.file.Path
import com.intellij.openapi.fileChooser.FileSaverDescriptor

/**
 * Utility functions for handling files and file paths.
 *
 * Provides helpers to manipulate extensions, check file existence/readability,
 * and create file chooser descriptors.
 */
object FileUtils {

    /**
     * Returns a new [Path] with the specified extension.
     *
     * @param newExt the new file extension (without dot)
     * @return a [Path] pointing to the same directory with the updated file extension
     */
    fun Path.withExtension(newExt: String): Path {
        val fileName = this.fileName.toString()
        val base = fileName.substringBeforeLast(".")
        return this.resolveSibling("$base.$newExt")
    }

    /**
     * Checks if the file exists and is readable.
     *
     * @return true if the file exists and can be read, false otherwise
     */
    fun Path.existsAndReadable(): Boolean = File(this.toUri()).exists() && File(this.toUri()).canRead()

    /**
     * Creates a [FileSaverDescriptor] for saving a file with the given extension.
     *
     * @param dialogTitle the title of the save file dialog
     * @param extension the file extension that the user should save as
     * @return a [FileSaverDescriptor] configured with the given title and extension
     */
    fun createSaveDescriptor(dialogTitle: String, extension: String): FileSaverDescriptor {
        return FileSaverDescriptor(
            dialogTitle,
            "Select where to save your file",
            extension
        )
    }

    /**
     * Returns a default file name by appending the given extension if not already present.
     *
     * @param baseName the base name of the file
     * @param extension the desired file extension (without dot)
     * @return the file name with the extension appended if needed
     */
    fun buildDefaultFileName(baseName: String, extension: String): String {
        return if (baseName.endsWith(".$extension")) baseName else "$baseName.$extension"
    }

}
