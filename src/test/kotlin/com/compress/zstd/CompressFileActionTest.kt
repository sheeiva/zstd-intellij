package com.compress.zstd

import org.junit.After
import org.junit.Before
import java.nio.file.Path
import java.nio.file.Files

import com.intellij.testFramework.TestActionEvent


class CompressFileActionTest {

    private lateinit var tempFile: Path
    private lateinit var outputFile: Path

    @Before
    fun setup() {
        // create a temp input file
        tempFile = Files.createTempFile("actionTest", ".txt")
        Files.writeString(tempFile, "Action file content")

        // define the output file path
        outputFile = tempFile.resolveSibling(tempFile.fileName.toString() + ".zst")
    }

    @After
    fun cleanup() {
        Files.deleteIfExists(tempFile)
        Files.deleteIfExists(outputFile)
    }

    fun `test compress action triggered`() {
        val action = CompressFileAction()
        val event = TestActionEvent.createTestEvent(action)

        // Simulate user triggering the action
        action.actionPerformed(event)

        // Now you can assert results, e.g. file existence, notifications, etc.
    }

}
