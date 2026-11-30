package com.example.data

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import java.io.File
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WorkspaceRepository(private val context: Context) {

  val workspaceDir: File
    get() = File(context.filesDir, "workspace").apply { if (!exists()) mkdirs() }

  suspend fun cleanupLegacyPrivateFiles() =
    withContext(Dispatchers.IO) {
      val legacyMain = File(workspaceDir, "main.py")
      if (legacyMain.exists()) {
        legacyMain.delete()
      }
    }

  suspend fun listFiles(): List<WorkspaceFile> =
    withContext(Dispatchers.IO) {
      val files =
        workspaceDir.listFiles()?.filter {
          it.isFile &&
            !it.name.equals("main.py", ignoreCase = true) &&
            !it.name.startsWith("_rownok", ignoreCase = true)
        } ?: emptyList()
      files
        .sortedWith(
          compareByDescending<File> { it.extension == "py" }
            .thenByDescending { it.lastModified() }
        )
        .map { it.toWorkspaceFile() }
    }

  suspend fun importPythonFile(uri: Uri): Result<WorkspaceFile> =
    withContext(Dispatchers.IO) {
      runCatching {
        val displayName = resolveFileName(uri) ?: "imported_${System.currentTimeMillis()}.py"
        val rawSanitized =
          displayName.replace(Regex("[^a-zA-Z0-9._-]"), "_").let {
            if (it.endsWith(".py", ignoreCase = true)) it else "$it.py"
          }
        val sanitized =
          if (rawSanitized.equals("main.py", ignoreCase = true)) "custom_main.py"
          else rawSanitized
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
          val withExt = if (it.endsWith(".py", ignoreCase = true)) it else "$it.py"
          if (withExt.equals("main.py", ignoreCase = true)) "custom_main.py" else withExt
        }
      val file = File(workspaceDir, safeName)
      file.writeText(content, Charsets.UTF_8)
      file.toWorkspaceFile()
    }

  suspend fun readFileContent(fileName: String): String =
    withContext(Dispatchers.IO) {
      if (isPrivateProtectedName(fileName)) return@withContext ""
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
        require(!isPrivateProtectedName(fileName)) { "Built-in engine is private." }
        val src = File(workspaceDir, File(fileName).name)
        require(src.exists()) { "File not found: $fileName" }
        context.contentResolver.openOutputStream(destUri)?.use { output ->
          src.inputStream().use { input -> input.copyTo(output) }
        } ?: error("Unable to open destination file.")
        Unit
      }
    }

  /**
   * Automatically mirrors generated output files (e.g., accounts.txt, accounts.json)
   * into Downloads/RS_ROWNOK_GEN via MediaStore on Android 10+ (zero permissions required).
   */
  suspend fun syncOutputsToDownloads(): List<String> =
    withContext(Dispatchers.IO) {
      if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return@withContext emptyList()
      val outputs =
        workspaceDir.listFiles()?.filter {
          it.isFile && !it.extension.equals("py", ignoreCase = true) && it.length() > 0L
        } ?: return@withContext emptyList()

      val resolver = context.contentResolver
      val relativePath = "${Environment.DIRECTORY_DOWNLOADS}/RS_ROWNOK_GEN"
      val synced = mutableListOf<String>()

      for (file in outputs) {
        try {
          val mimeType =
            when (file.extension.lowercase()) {
              "json" -> "application/json"
              "txt",
              "log" -> "text/plain"
              else -> "application/octet-stream"
            }

          var targetUri: Uri? = null
          val selection =
            "${MediaStore.MediaColumns.DISPLAY_NAME} = ? AND ${MediaStore.MediaColumns.RELATIVE_PATH} LIKE ?"
          val selectionArgs = arrayOf(file.name, "%RS_ROWNOK_GEN%")
          resolver
            .query(
              MediaStore.Downloads.EXTERNAL_CONTENT_URI,
              arrayOf(MediaStore.MediaColumns._ID),
              selection,
              selectionArgs,
              null,
            )
            ?.use { cursor ->
              if (cursor.moveToFirst()) {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID))
                targetUri =
                  Uri.withAppendedPath(MediaStore.Downloads.EXTERNAL_CONTENT_URI, id.toString())
              }
            }

          val written =
            if (targetUri != null) {
              try {
                resolver.openOutputStream(targetUri!!, "wt")?.use { out ->
                  file.inputStream().use { input -> input.copyTo(out) }
                }
                true
              } catch (_: SecurityException) {
                false
              }
            } else {
              false
            }

          if (!written) {
            val values =
              ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, file.name)
                put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath)
                put(MediaStore.MediaColumns.IS_PENDING, 1)
              }
            val insertedUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            if (insertedUri != null) {
              resolver.openOutputStream(insertedUri)?.use { out ->
                file.inputStream().use { input -> input.copyTo(out) }
              }
              val doneValues = ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }
              resolver.update(insertedUri, doneValues, null, null)
            }
          }
          synced.add(file.name)
        } catch (_: Exception) {}
      }
      synced
    }

  suspend fun deleteFile(fileName: String): Boolean =
    withContext(Dispatchers.IO) {
      val file = File(workspaceDir, File(fileName).name)
      if (file.exists()) file.delete() else false
    }

  suspend fun sha256(fileName: String): String =
    withContext(Dispatchers.IO) {
      if (isPrivateProtectedName(fileName)) {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update("RS_ROWNOK_PRIVATE_VAULT_V1".toByteArray(Charsets.UTF_8))
        return@withContext digest.digest().joinToString("") { "%02x".format(it) }
      }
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

  fun isPrivateProtectedName(name: String): Boolean {
    val base = File(name).name.lowercase()
    return name == BUILTIN_ENGINE_KEY ||
      base == "main.py" ||
      base == "_rownok_vault.py" ||
      base == "runner_bridge.py"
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
