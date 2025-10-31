package com.compress.zstd

import org.junit.After
import org.junit.Before
import org.junit.Test
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.assertTrue

class ZstdServiceTest {

    private lateinit var tempFile: Path
    private lateinit var outputFile: Path

    @Before
    fun setup() {
        // create a temp input file
        tempFile = Files.createTempFile("test", ".txt")
        Files.writeString(tempFile, "Hello World")

        // define the output file path
        outputFile = tempFile.resolveSibling("test.zst")
    }

    @After
    fun cleanup() {
        Files.deleteIfExists(tempFile)
        Files.deleteIfExists(outputFile)
    }

    @Test
    fun `compress normal file should succeed`() {
        val service = ZstdService()
        val result = service.compress(tempFile, outputFile)

        assertTrue(result.isSuccess, "Compression should succeed")
        assertTrue(Files.exists(outputFile), "Compressed file should exist")
        assertTrue(Files.size(outputFile) > 0, "Compressed file should not be empty")
    }

    @Test
    fun `compress should overwrite existing file`() {
        val service = ZstdService()
        Files.writeString(outputFile, "Old Content")

        val result = service.compress(tempFile, outputFile)
        assertTrue(result.isSuccess, "Compression should succeed")

        val compressedBytes = Files.readAllBytes(outputFile)
        assertTrue(compressedBytes.isNotEmpty(), "Compressed file should have new content")
    }

    @Test
    fun `compress empty file with allowEmpty=true should succeed`() {
        val service = ZstdService()
        Files.writeString(tempFile, "") // empty file

        val result = service.compress(tempFile, outputFile, allowEmpty = true)
        assertTrue(result.isSuccess, "Compression should succeed for empty file")

        val compressedBytes = Files.readAllBytes(outputFile)
        assertTrue(compressedBytes.isNotEmpty(), "Compressed file should contain placeholder byte")
    }

    @Test
    fun `compress empty file with allowEmpty=false should fail`() {
        val service = ZstdService()
        Files.writeString(tempFile, "") // empty file

        val result = service.compress(tempFile, outputFile, allowEmpty = false)
        assertTrue(result.isFailure, "Compression should fail for empty file when allowEmpty=false")

        val exception = result.exceptionOrNull()
        assertTrue(exception is IllegalStateException, "Exception should be IllegalStateException")
        assertTrue(exception!!.message!!.contains("File on disk is empty"), "Message should indicate empty file")
    }

    @Test
    fun `compress non-existent input file should fail`() {
        val service = ZstdService()
        val badInput = tempFile.resolveSibling("nonexistent.txt")

        val result = service.compress(badInput, outputFile)
        assertTrue(result.isFailure, "Compression should fail for non-existent file")

        val exception = result.exceptionOrNull()
        assertTrue(exception is java.nio.file.NoSuchFileException, "Exception should be NoSuchFileException")
        assertTrue(exception!!.message!!.contains(badInput.toString()), "Message should mention missing file")
    }

    @Test
    fun `placeholder byte should be written for empty file with allowEmpty`() {
        val service = ZstdService()
        Files.writeString(tempFile, "") // empty file

        service.compress(tempFile, outputFile, allowEmpty = true)

        val bytesOnDisk = Files.readAllBytes(tempFile)
        assertTrue(bytesOnDisk.size == 1, "Empty file should be replaced with single placeholder byte")
        assertTrue(bytesOnDisk[0] == 0.toByte(), "Placeholder byte should be zero")
    }

    @Test
    fun `compressed output should not be empty`() {
        val service = ZstdService()
        val result = service.compress(tempFile, outputFile)
        val compressedBytes = Files.readAllBytes(outputFile)

        assertTrue(compressedBytes.isNotEmpty(), "Compressed data must not be empty")
    }

}
