package com.compress.zstd.utils

import com.compress.zstd.utils.FileUtils.existsAndReadable
import com.compress.zstd.utils.FileUtils.withExtension
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FileUtilsTest {

    private lateinit var tempFile: Path
    private lateinit var tempDir: Path

    @Before
    fun setup() {
        // create temp file and directory
        tempDir = Files.createTempDirectory("fileUtilsTest")
        tempFile = Files.createTempFile(tempDir, "test", ".txt")
        Files.writeString(tempFile, "Hello World")
    }

    @After
    fun cleanup() {
        // Delete temp files
        Files.walk(tempDir)
            .sorted(Comparator.reverseOrder()) // delete children first
            .forEach { Files.deleteIfExists(it) }
    }

    @Test
    fun `withExtension changes extension correctly`() {
        val newPath = tempFile.withExtension("zst")
        // Only check that base name ends with .zst
        assertTrue(newPath.fileName.toString().endsWith(".zst"))
    }

    @Test
    fun `withExtension handles files without extension`() {
        val fileNoExt = tempDir.resolve("file")
        Files.createFile(fileNoExt)
        val newPath = fileNoExt.withExtension("log")
        assertEquals(tempDir.resolve("file.log"), newPath)
    }

    @Test
    fun `existsAndReadable returns true for readable file`() {
        assertTrue(tempFile.existsAndReadable())
    }

    @Test
    fun `existsAndReadable returns false for non-existent file`() {
        val missing = tempDir.resolve("missing.txt")
        assertFalse(missing.existsAndReadable())
    }

    @Test
    fun `existsAndReadable returns false for unreadable file`() {
        if (System.getProperty("os.name").lowercase().contains("win")) return

        val unreadableFile = tempDir.resolve("unreadable.txt")
        Files.writeString(unreadableFile, "content")
        unreadableFile.toFile().setReadable(false)

        assertFalse(unreadableFile.existsAndReadable())
    }

    @Test
    fun `createSaveDescriptor returns correct descriptor`() {
        val title = "Save File"
        val extension = "zst"

        val descriptor = FileUtils.createSaveDescriptor(title, extension)

        assertEquals(title, descriptor.title)
        assertEquals("Select where to save your file", descriptor.description)
    }

    @Test
    fun `buildDefaultFileName appends extension if missing`() {
        val baseName = "file"
        val extension = "zst"

        val result = FileUtils.buildDefaultFileName(baseName, extension)
        assertEquals("file.zst", result)
    }

    @Test
    fun `buildDefaultFileName keeps extension if already present`() {
        val baseName = "file.zst"
        val extension = "zst"

        val result = FileUtils.buildDefaultFileName(baseName, extension)
        assertEquals("file.zst", result)
    }

}
