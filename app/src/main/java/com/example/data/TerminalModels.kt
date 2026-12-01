package com.example.data

import androidx.compose.ui.text.AnnotatedString

const val BUILTIN_ENGINE_KEY = "__builtin__"
const val BUILTIN_ENGINE_DISPLAY = "RS ROWNOK CORE (Private)"

enum class TerminalStatus {
  IDLE,
  RUNNING,
  WAITING_INPUT,
  STOPPING,
  COMPLETED,
  ERROR,
}

data class ConsoleLine(
  val id: Long,
  val text: AnnotatedString,
  val rawText: String,
  val isError: Boolean = false,
)

data class WorkspaceFile(
  val name: String,
  val absolutePath: String,
  val sizeBytes: Long,
  val lastModifiedMillis: Long,
  val isPythonScript: Boolean,
  val isOutputArtifact: Boolean,
)

data class PythonPackageInfo(
  val name: String,
  val version: String,
  val description: String,
  val available: Boolean,
)

data class QuickReplyChip(
  val label: String,
  val value: String,
)

data class QuickPresetConfig(
  val autoFillOnStart: Boolean = false,
  val regionChoice: String = "1",
  val accountCount: String = "4",
  val threads: String = "auto",
  val guildUid: String = "",
)

data class UpdateManifest(
  val latestAppVersion: String,
  val latestAppVersionCode: Int,
  val releaseUrl: String,
  val changelog: String,
  val scriptVersion: String?,
  val scriptUrl: String?,
  val scriptSha256: String?,
)

sealed class UpdateCheckState {
  data object Idle : UpdateCheckState()

  data object Checking : UpdateCheckState()

  data class UpToDate(val checkedAtMillis: Long, val message: String) : UpdateCheckState()

  data class UpdateAvailable(val manifest: UpdateManifest, val checkedAtMillis: Long) :
    UpdateCheckState()

  data class Error(val message: String, val checkedAtMillis: Long) : UpdateCheckState()
}
