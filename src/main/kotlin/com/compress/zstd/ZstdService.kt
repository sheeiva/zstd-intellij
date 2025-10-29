package com.compress.zstd

import com.github.luben.zstd.Zstd
import java.nio.file.Files
import java.nio.file.NoSuchFileException
import java.nio.file.Path
import kotlin.io.path.exists

/**
 * Service responsible for compressing files using Zstandard (zstd) compression.
 *
 * Supports optional compression of empty files by inserting a placeholder byte.
 */
class ZstdService {

    /**
     * Compresses a file using zstd-jni.
     *
     * Reads the input file into memory, optionally handles empty files, compresses the bytes,
     * and writes the compressed content to the specified output path.
     *
     * @param input the path to the file to compress
     * @param output the path where the compressed file will be written
     * @param allowEmpty if true, compresses even empty files by writing a single placeholder byte
     * @return a [Result] containing the path of the compressed file on success, or the exception on failure
     *
     * @throws NoSuchFileException if the input file does not exist
     * @throws IllegalStateException if the input file is empty and `allowEmpty` is false,
     * or if compression produces an empty output (unexpected)
     */
    fun compress(input: Path, output: Path, allowEmpty: Boolean = false): Result<String> = runCatching {
        // Ensure input file exists
        if (!input.exists()) {
            throw NoSuchFileException(input.toString())
        }

        // Read file bytes
        var bytes = Files.readAllBytes(input)

        // Handle empty file
        if (bytes.isEmpty()) {
            if (!allowEmpty) {
                throw IllegalStateException("File on disk is empty. Did you save it?")
            } else {
                bytes = byteArrayOf(0) // single zero byte
                Files.write(input, bytes) // ensure file exists on disk
            }
        }

        // Compress using Zstd
        val compressed = Zstd.compress(bytes)
        if (compressed.isEmpty()) {
            throw IllegalStateException("Empty ZSTD content")
        }

        // Ensure output directory exists
        Files.createDirectories(output.parent)
        // Write compressed content
        Files.write(output, compressed)
        output.toString()
    }
}
