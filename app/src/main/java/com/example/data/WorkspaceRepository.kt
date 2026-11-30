package com.example.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WorkspaceRepository(private val context: Context) {

  val workspaceDir: File
    get() = File(context.filesDir, "workspace").apply { if (!exists()) mkdirs() }

  suspend fun ensureBundledScriptsInstalled() =
    withContext(Dispatchers.IO) {
      val targetMain = File(workspaceDir, "main.py")
      if (!targetMain.exists()) {
        context.assets.open("scripts/main.py").use { input ->
          targetMain.outputStream().use { output -> input.copyTo(output) }
        }
      }
    }

  suspend fun restoreDefaultMainScript(): WorkspaceFile =
    withContext(Dispatchers.IO) {
      val targetMain = File(workspaceDir, "main.py")
      context.assets.open("scripts/main.py").use { input ->
        targetMain.outputStream().use { output -> input.copyTo(output) }
      }
      targetMain.toWorkspaceFile()
    }

  suspend fun listFiles(): List<WorkspaceFile> =
    withContext(Dispatchers.IO) {
      val files = workspaceDir.listFiles()?.filter { it.isFile } ?: emptyList()
      files
        .sortedWith(
          compareByDescending<File> { it.name == "main.py" }
            .thenByDescending { it.extension == "py" }
            .thenByDescending { it.lastModified() }
        )
        .map { it.toWorkspaceFile() }
    }

  suspend fun importPythonFile(uri: Uri): Result<WorkspaceFile> =
    withContext(Dispatchers.IO) {
      runCatching {
        val displayName = resolveFileName(uri) ?: "imported_${System.currentTimeMillis()}.py"
        val sanitized =
          displayName.replace(Regex("[^a-zA-Z0-9._-]"), "_").let {
            if (it.endsWith(".py", ignoreCase = true)) it else "$it.py"
          }
        val dest = File(workspaceDir, sanitized)
        context.contentResolver.openInputStream(uri)?.use { input ->
          dest.outputStream().use { output -> input.copyTo(output) }
        } ?: error("Unable to read selected file.")
        if (dest.length() == 0L) {
          dest.delete()
          error("Selected file is empty.")
        }
        dest.toWorkspaceFile()
      }
    }

  suspend fun saveScriptText(fileName: String, content: String): WorkspaceFile =
    withContext(Dispatchers.IO) {
      val safeName =
        fileName.trim().replace(Regex("[^a-zA-Z0-9._-]"), "_").ifBlank { "script.py" }.let {
          if (it.endsWith(".py", ignoreCase = true)) it else "$it.py"
        }
      val file = File(workspaceDir, safeName)
      file.writeText(content, Charsets.UTF_8)
      file.toWorkspaceFile()
    }

  suspend fun readFileContent(fileName: String): String =
    withContext(Dispatchers.IO) {
      val file = File(workspaceDir, File(fileName).name)
      if (!file.exists()) return@withContext ""
      val maxBytes = 512 * 1024
      val bytes = file.readBytes()
      if (bytes.size > maxBytes) {
        String(bytes, 0, maxBytes, Charsets.UTF_8) + "\n\n... [Truncated at 512 KB]"
      } else {
        String(bytes, Charsets.UTF_8)
      }
    }

  suspend fun exportFileToUri(fileName: String, destUri: Uri): Result<Unit> =
    withContext(Dispatchers.IO) {
      runCatching {
        val src = File(workspaceDir, File(fileName).name)
        require(src.exists()) { "File not found: $fileName" }
        context.contentResolver.openOutputStream(destUri)?.use { output ->
          src.inputStream().use { input -> input.copyTo(output) }
        } ?: error("Unable to open destination file.")
        Unit
      }
    }

  suspend fun deleteFile(fileName: String): Boolean =
    withContext(Dispatchers.IO) {
      val file = File(workspaceDir, File(fileName).name)
      if (file.exists()) file.delete() else false
    }

  suspend fun sha256(fileName: String): String =
    withContext(Dispatchers.IO) {
      val file = File(workspaceDir, File(fileName).name)
      if (!file.exists()) return@withContext "unavailable"
      val digest = MessageDigest.getInstance("SHA-256")
      file.inputStream().use { input ->
        val buffer = ByteArray(8192)
        var read = input.read(buffer)
        while (read > 0) {
          digest.update(buffer, 0, read)
          read = input.read(buffer)
        }
      }
      digest.digest().joinToString("") { "%02x".format(it) }
    }

  fun resolveScriptFile(name: String): File = File(workspaceDir, File(name).name)

  private fun resolveFileName(uri: Uri): String? {
    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
      val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
      if (idx >= 0 && cursor.moveToFirst()) {
        return cursor.getString(idx)
      }
    }
    return uri.lastPathSegment?.substringAfterLast('/')
  }

  private fun File.toWorkspaceFile(): WorkspaceFile {
    val isPy = extension.equals("py", ignoreCase = true)
    val isOutput = name == "accounts.txt" || name == "accounts.json" || !isPy
    return WorkspaceFile(
      name = name,
      absolutePath = absolutePath,
      sizeBytes = length(),
      lastModifiedMillis = lastModified(),
      isPythonScript = isPy,
      isOutputArtifact = isOutput,
    )
  }
}
