# Zstd File Compressor (IntelliJ Plugin)

<!-- Plugin description -->
A lightweight IntelliJ IDEA plugin that compresses the currently opened file using the [Zstandard (Zstd)](https://facebook.github.io/zstd/) compression algorithm.  
Built with Kotlin and the [zstd-jni](https://github.com/luben/zstd-jni) library for native performance.

---

## Overview

**Zstd File Compressor** adds a simple IDE action — *“Compress File (Zstd)”* — allowing developers to compress any currently opened file directly from the editor.  
This is particularly useful for archiving large logs, artifacts, or other project files without leaving the IDE.

While the plugin is still under development (testing and refinement ongoing), the core functionality is working.

---

## Features

- Compress any open file directly from the IDE
- Uses high-performance [Zstandard (Zstd)](https://facebook.github.io/zstd/) compression via `zstd-jni`
- Handles empty files gracefully (configurable behavior)
- Provides clear UI feedback through progress and dialog messages
- Includes basic unit tests; integration and performance testing planned
<!-- Plugin description end -->

---

## Implementation Details

- **Action class:** [`CompressFileAction.kt`](src/main/kotlin/com/compress/zstd/CompressFileAction.kt)  
  Handles file selection, UI dialogs, and compression workflow within a background task.

- **Compression service:** [`ZstdService.kt`](src/main/kotlin/com/compress/zstd/ZstdService.kt)  
  Encapsulates the core compression logic using `zstd-jni`, including edge cases like empty files or missing paths.

- **Utility functions:** [`FileUtils.kt`](src/main/kotlin/com/compress/zstd/utils/FileUtils.kt)  
  Provides helper methods for file naming and saving operations.

---

## Usage

Once the plugin is running:

- Open any file in the editor.
- Right-click inside the editor and select **“Compress File (Zstd)”**.
- Choose where to save the `.zst` file when prompted.
- The plugin will show progress and confirmation dialogs upon completion.

---

## Current Status

The plugin is functional but still in progress.

Remaining work includes:
- Integration and performance tests
- Additional UI and edge-case testing

---

## Changelog

See [CHANGELOG.md](CHANGELOG.md) for details on implemented and planned updates.

---

## License

This project is licensed under the [MIT License](./LICENSE).
