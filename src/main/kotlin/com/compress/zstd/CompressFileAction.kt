package com.compress.zstd

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.fileChooser.FileChooserFactory
import com.intellij.openapi.fileEditor.FileDocumentManager
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.progress.Task
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.project.Project
import com.compress.zstd.utils.FileUtils
import java.nio.file.Files
import java.nio.file.Path

@Suppress("DialogTitleCapitalization")
class CompressFileAction : AnAction("Compress File (Zstd)") {

    private val service = ZstdService()

    /**
     * Entry point for the action when user triggers "Compress File".
     *
     * Opens a file chooser to select output path and then starts compression.
     */
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val editor = e.getData(CommonDataKeys.EDITOR) ?: return
        val file = FileDocumentManager.getInstance().getFile(editor.document) ?: return

        val defaultFileName = FileUtils.buildDefaultFileName(file.nameWithoutExtension, "zst")
        val descriptor = FileUtils.createSaveDescriptor("Save Compressed File", "zst")
        val fileChooser = FileChooserFactory.getInstance().createSaveFileDialog(descriptor, project)
        val saveTarget = fileChooser.save(null as Path?, defaultFileName) ?: return

        val input = Path.of(file.path)
        val output = saveTarget.file.toPath()

        runCompressionTask(project, file.name, input, output)
    }

    /**
     * Runs the actual compression in a background task.
     *
     * Checks if the file is empty, optionally prompts the user to save empty file,
     * and performs compression with UI updates for progress and final success/error messages.
     *
     * @param project the IntelliJ project context
     * @param fileName the name of the file being compresse
     * @param input path to the input file to compress
     * @param output path where compressed file will be saved
     */
    private fun runCompressionTask(
        project: Project,
        fileName: String,
        input: Path,
        output: Path
    ) {
        ProgressManager.getInstance().run(object : Task.Backgroundable(project, "Compressing $fileName") {
            override fun run(indicator: ProgressIndicator) {
                indicator.isIndeterminate = true

                // Check for empty file on EDT
                var answer = 0
                if (Files.readAllBytes(input).isEmpty()) {
                    ApplicationManager.getApplication().invokeAndWait {
                        answer = Messages.showYesNoDialog(
                            project,
                            "The file on disk is empty. Do you want to save it and compress anyway?",
                            "Zstd Compression",
                            "Save and Compress",
                            "Cancel",
                            Messages.getQuestionIcon()
                        )
                    }

                    if (answer != Messages.YES) {
                        ApplicationManager.getApplication().invokeLater {
                            Messages.showInfoMessage(project, "Compression canceled.", "Zstd Compression")
                        }
                        return
                    }

                    // Save the empty file on EDT
                    ApplicationManager.getApplication().invokeAndWait {
                        FileDocumentManager.getInstance().saveAllDocuments()
                        if (!Files.exists(input) || Files.size(input) == 0L) {
                            Files.write(input, ByteArray(0))
                        }
                    }

                    indicator.text = "Empty file saved, proceeding with compression..."
                } else {
                    indicator.text = "Compressing $fileName..."
                }

                // Perform compression in background
                val result = service.compress(input, output, allowEmpty = true)

                // Show final success/error message on EDT
                ApplicationManager.getApplication().invokeLater {
                    result.onSuccess { compressedPath ->
                        Messages.showInfoMessage(
                            project,
                            "File successfully compressed to:\n$compressedPath",
                            "Zstd Compression"
                        )
                    }.onFailure { throwable ->
                        Messages.showErrorDialog(
                            project,
                            "Compression failed: ${throwable.message ?: throwable}",
                            "Zstd Compression"
                        )
                    }
                }
            }
        })
    }
}