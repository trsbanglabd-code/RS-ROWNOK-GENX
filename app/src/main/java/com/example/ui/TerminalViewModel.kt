package com.example.ui

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.BUILTIN_ENGINE_DISPLAY
import com.example.data.BUILTIN_ENGINE_KEY
import com.example.data.ConsoleLine
import com.example.data.PreferencesRepository
import com.example.data.PythonOutputListener
import com.example.data.PythonPackageInfo
import com.example.data.PythonRuntimeEngine
import com.example.data.QuickPresetConfig
import com.example.data.TerminalPreferences
import com.example.data.TerminalStatus
import com.example.data.UpdateCheckState
import com.example.data.UpdateManifest
import com.example.data.UpdateRepository
import com.example.data.WorkspaceFile
import com.example.data.WorkspaceRepository
import com.example.util.AnsiState
import com.example.util.AnsiTerminalParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.example.data.QuickReplyChip

data class TerminalUiState(
  val status: TerminalStatus = TerminalStatus.IDLE,
  val isOnline: Boolean = true,
  val elapsedSeconds: Long = 0L,
  val activeScriptName: String = BUILTIN_ENGINE_KEY,
  val consoleLines: List<ConsoleLine> = emptyList(),
  val quickReplyChips: List<QuickReplyChip> = emptyList(),
  val waitingPrompt: String? = null,
  val workspaceFiles: List<WorkspaceFile> = emptyList(),
  val packages: List<PythonPackageInfo> = emptyList(),
  val packagesLoaded: Boolean = false,
  val preferences: TerminalPreferences = TerminalPreferences(),
  val updateState: UpdateCheckState = UpdateCheckState.Idle,
  val activeScriptSha: String = "",
  val statusBannerMessage: String? = null,
  val previewFileName: String? = null,
  val previewFileContent: String? = null,
)

class TerminalViewModel(application: Application) : AndroidViewModel(application) {

  private val prefsRepo = PreferencesRepository(application)
  private val workspaceRepo = WorkspaceRepository(application)
  private val updateRepo = UpdateRepository(workspaceRepo)
  private val pythonEngine = PythonRuntimeEngine(application)

  private val _uiState = MutableStateFlow(TerminalUiState())
  val uiState: StateFlow<TerminalUiState> = _uiState.asStateFlow()

  private var nextLineId = 1L
  private val lineBuffer = StringBuilder()
  private var currentAnsiState = AnsiState()
  private var activeLineIndex: Int? = null
  private var timerJob: Job? = null
  private var networkCallback: ConnectivityManager.NetworkCallback? = null

  init {
    observeConnectivity()
    viewModelScope.launch {
      workspaceRepo.cleanupLegacyPrivateFiles()
      refreshWorkspaceFiles()

      launch {
        prefsRepo.preferencesFlow.collectLatest { prefs ->
          _uiState.update { it.copy(preferences = prefs, activeScriptName = prefs.activeScriptName) }
          refreshScriptHash(prefs.activeScriptName)
        }
      }

      val initialPrefs = prefsRepo.preferencesFlow.first()
      appendSystemBootBanner(initialPrefs.activeScriptName)

      // Pre-warm Python engine and bundled imports in background so START takes < 1s
      launch(Dispatchers.IO) {
        val initResult = pythonEngine.ensureInitialized()
        if (initResult.isSuccess) {
          val pkgs = pythonEngine.getInstalledPackages()
          _uiState.update { it.copy(packages = pkgs, packagesLoaded = true) }
          appendRawOutput(
            "\u001B[38;5;82m  ✔ Python runtime & ${pkgs.count { it.available }} libraries pre-loaded (0s pkg install needed).\u001B[0m\n",
            false,
          )
        } else {
          appendRawOutput(
            "\u001B[91m  ✘ Python runtime warning: ${initResult.exceptionOrNull()?.message}\u001B[0m\n",
            true,
          )
        }
      }

      if (initialPrefs.autoCheckUpdates) {
        checkForUpdates(silent = true)
      }
    }
  }

  private fun displayEngineName(scriptKey: String): String =
    if (scriptKey == BUILTIN_ENGINE_KEY) BUILTIN_ENGINE_DISPLAY else scriptKey

  private fun appendSystemBootBanner(scriptName: String) {
    val label = displayEngineName(scriptName)
    val banner = buildString {
      append("\u001B[38;5;51m╔══════════════════════════════════════════════════════════╗\u001B[0m\n")
      append("\u001B[38;5;51m║\u001B[1m\u001B[97m  RS ROWNOK GEN v${BuildConfig.VERSION_NAME}  •  PRIVATE PYTHON TERMINAL      \u001B[0m\u001B[38;5;51m║\u001B[0m\n")
      append("\u001B[38;5;51m╠══════════════════════════════════════════════════════════╣\u001B[0m\n")
      append("\u001B[38;5;51m║\u001B[0m  \u001B[38;5;82m●\u001B[0m Active Engine : \u001B[97m$label\u001B[0m\n")
      append("\u001B[38;5;51m║\u001B[0m  \u001B[38;5;51m●\u001B[0m Libraries     : \u001B[38;5;220mrequests, aiohttp, Crypto, scraper\u001B[0m \u001B[38;5;51m║\u001B[0m\n")
      append("\u001B[38;5;51m║\u001B[0m  \u001B[38;5;201m●\u001B[0m Tap \u001B[38;5;82m▶ START\u001B[0m to launch automatically in seconds.      \u001B[38;5;51m║\u001B[0m\n")
      append("\u001B[38;5;51m╚══════════════════════════════════════════════════════════╝\u001B[0m\n")
    }
    appendRawOutput(banner, false)
  }

  fun startScript() {
    val currentStatus = _uiState.value.status
    if (currentStatus == TerminalStatus.RUNNING || currentStatus == TerminalStatus.WAITING_INPUT) {
      return
    }
    val scriptName = _uiState.value.activeScriptName
    val isBuiltin = scriptName == BUILTIN_ENGINE_KEY
    val scriptFile = if (isBuiltin) null else workspaceRepo.resolveScriptFile(scriptName)
    if (!isBuiltin && (scriptFile == null || !scriptFile.exists())) {
      appendRawOutput("\u001B[91m  ✘ Script not found: $scriptName\u001B[0m\n", true)
      return
    }

    clearConsole()
    startElapsedTimer()
    _uiState.update {
      it.copy(
        status = TerminalStatus.RUNNING,
        quickReplyChips = emptyList(),
        waitingPrompt = null,
      )
    }
    appendRawOutput(
      "\u001B[38;5;51m[RS ROWNOK GEN]\u001B[0m Launching \u001B[97m${displayEngineName(scriptName)}\u001B[0m...\n",
      false,
    )

    val listener =
      object : PythonOutputListener {
        override fun onOutput(chunk: String, isError: Boolean) {
          viewModelScope.launch(Dispatchers.Main) { appendRawOutput(chunk, isError) }
        }

        override fun onWaitingInput(prompt: String) {
          viewModelScope.launch(Dispatchers.Main) { handleWaitingInput(prompt) }
        }

        override fun onClear() {
          viewModelScope.launch(Dispatchers.Main) { clearConsole() }
        }

        override fun onFinished(exitCode: Int) {
          viewModelScope.launch(Dispatchers.Main) {
            stopElapsedTimer()
            val nextStatus =
              when {
                exitCode == 0 -> TerminalStatus.COMPLETED
                exitCode == 130 -> TerminalStatus.IDLE
                else -> TerminalStatus.ERROR
              }
            _uiState.update {
              it.copy(
                status = nextStatus,
                quickReplyChips = emptyList(),
                waitingPrompt = null,
              )
            }
            appendRawOutput(
              "\n\u001B[38;5;51m[RS ROWNOK GEN]\u001B[0m Process exited (code $exitCode).\n",
              exitCode != 0 && exitCode != 130,
            )
            refreshWorkspaceFiles()
            val syncedFiles = workspaceRepo.syncOutputsToDownloads()
            if (syncedFiles.isNotEmpty()) {
              appendRawOutput(
                "\u001B[38;5;82m  ✔ Saved to Phone Storage: Downloads/RS_ROWNOK_GEN/ (${syncedFiles.joinToString(", ")})\u001B[0m\n",
                false,
              )
            }
          }
        }
      }

    if (isBuiltin) {
      pythonEngine.startBuiltinEngine(workspaceDir = workspaceRepo.workspaceDir, listener = listener)
    } else {
      pythonEngine.startScript(
        scriptFile = scriptFile!!,
        workspaceDir = workspaceRepo.workspaceDir,
        listener = listener,
      )
    }
  }

  fun stopScript() {
    val st = _uiState.value.status
    if (st != TerminalStatus.RUNNING && st != TerminalStatus.WAITING_INPUT) return
    _uiState.update {
      it.copy(
        status = TerminalStatus.STOPPING,
        quickReplyChips = emptyList(),
        waitingPrompt = null,
      )
    }
    pythonEngine.stopScript()
  }

  fun restartScript() {
    viewModelScope.launch {
      val st = _uiState.value.status
      if (st == TerminalStatus.RUNNING || st == TerminalStatus.WAITING_INPUT) {
        stopScript()
        var waits = 0
        while (
          waits < 25 &&
            (_uiState.value.status == TerminalStatus.STOPPING ||
              _uiState.value.status == TerminalStatus.RUNNING)
        ) {
          delay(100)
          waits++
        }
      }
      startScript()
    }
  }

  fun sendCommandOrInput(rawInput: String) {
    val st = _uiState.value.status
    if (st == TerminalStatus.RUNNING || st == TerminalStatus.WAITING_INPUT) {
      _uiState.update {
        it.copy(
          status = TerminalStatus.RUNNING,
          quickReplyChips = emptyList(),
          waitingPrompt = null,
        )
      }
      pythonEngine.sendInput(rawInput)
      return
    }

    val cmd = rawInput.trim()
    if (cmd.isEmpty()) return
    appendRawOutput("\u001B[38;5;51m>\u001B[0m \u001B[97m$cmd\u001B[0m\n", false)
    handleLocalCommand(cmd)
  }

  private fun handleLocalCommand(cmd: String) {
    val parts = cmd.split(Regex("\\s+"), limit = 2)
    when (parts[0].lowercase()) {
      "start",
      "run" -> startScript()
      "clear",
      "cls" -> clearConsole()
      "ls",
      "dir" -> {
        viewModelScope.launch {
          refreshWorkspaceFiles()
          val files = _uiState.value.workspaceFiles
          if (files.isEmpty()) {
            appendRawOutput("  \u001B[93m(workspace empty)\u001B[0m\n", false)
          } else {
            files.forEach { f ->
              val tag = if (f.name == _uiState.value.activeScriptName) " \u001B[38;5;82m[ACTIVE]\u001B[0m" else ""
              appendRawOutput("  • \u001B[96m${f.name}\u001B[0m (${formatSize(f.sizeBytes)})$tag\n", false)
            }
          }
        }
      }
      "pkgs",
      "packages" -> {
        val pkgs = _uiState.value.packages
        if (pkgs.isEmpty()) {
          appendRawOutput("  \u001B[93mPackages still initializing...\u001B[0m\n", false)
        } else {
          pkgs.forEach { p ->
            val badge = if (p.available) "\u001B[38;5;82mREADY\u001B[0m" else "\u001B[91mMISSING\u001B[0m"
            appendRawOutput("  [$badge] \u001B[97m${p.name}\u001B[0m (${p.version}) — ${p.description}\n", false)
          }
        }
      }
      "cat" -> {
        val fileName = parts.getOrNull(1)?.trim()
        if (fileName.isNullOrBlank()) {
          appendRawOutput("  \u001B[93mUsage: cat <filename>\u001B[0m\n", false)
        } else if (workspaceRepo.isPrivateProtectedName(fileName)) {
          appendRawOutput("  \u001B[91m✘ Access denied: Built-in engine is private.\u001B[0m\n", true)
        } else {
          viewModelScope.launch {
            val content = workspaceRepo.readFileContent(fileName)
            if (content.isEmpty()) {
              appendRawOutput("  \u001B[91mFile not found or empty: $fileName\u001B[0m\n", true)
            } else {
              appendRawOutput("\u001B[38;5;220m--- $fileName ---\u001B[0m\n$content\n", false)
            }
          }
        }
      }
      "update" -> checkForUpdates(silent = false)
      "help" -> {
        val helpText = buildString {
          append("  \u001B[38;5;51mBeginner Commands:\u001B[0m\n")
          append("   • \u001B[38;5;82mstart\u001B[0m   — Run active engine (${displayEngineName(_uiState.value.activeScriptName)})\n")
          append("   • \u001B[38;5;82mls\u001B[0m      — List output files (accounts.txt, accounts.json)\n")
          append("   • \u001B[38;5;82mcat <f>\u001B[0m — View output file contents in console\n")
          append("   • \u001B[38;5;82mpkgs\u001B[0m    — List pre-installed Python libraries\n")
          append("   • \u001B[38;5;82mupdate\u001B[0m  — Check auto-update system\n")
          append("   • \u001B[38;5;82mclear\u001B[0m   — Clear console output\n")
        }
        appendRawOutput(helpText, false)
      }
      else -> {
        appendRawOutput(
          "  \u001B[93mUnknown command '$cmd'. Type 'help' or tap ▶ START.\u001B[0m\n",
          false,
        )
      }
    }
  }

  private fun handleWaitingInput(prompt: String) {
    val clean = AnsiTerminalParser.stripAnsi(prompt).lowercase()
    val preset = _uiState.value.preferences.quickPreset

    if (preset.autoFillOnStart) {
      val autoValue: String? =
        when {
          clean.contains("region") || clean.contains("(1/2)") -> preset.regionChoice
          clean.contains("how many") || clean.contains("accounts") -> preset.accountCount
          clean.contains("threads") -> preset.threads.ifBlank { "auto" }
          clean.contains("guild") || clean.contains("clan") -> preset.guildUid
          else -> null
        }
      if (autoValue != null) {
        viewModelScope.launch {
          delay(80)
          if (_uiState.value.status == TerminalStatus.RUNNING ||
              _uiState.value.status == TerminalStatus.WAITING_INPUT
          ) {
            pythonEngine.sendInput(autoValue)
          }
        }
        return
      }
    }

    val chips =
      when {
        clean.contains("region") || clean.contains("(1/2)") ->
          listOf(
            QuickReplyChip("🇧🇩 BD (1)", "1"),
            QuickReplyChip("🇮🇳 IND (2)", "2"),
          )
        clean.contains("how many") || clean.contains("accounts") ->
          listOf(
            QuickReplyChip("4 Accounts", "4"),
            QuickReplyChip("8 Accounts", "8"),
            QuickReplyChip("20 Accounts", "20"),
            QuickReplyChip("50 Accounts", "50"),
          )
        clean.contains("threads") ->
          listOf(
            QuickReplyChip("⚡ Turbo Auto", "auto"),
            QuickReplyChip("15 Threads", "15"),
            QuickReplyChip("30 Threads", "30"),
            QuickReplyChip("50 Threads", "50"),
          )
        clean.contains("guild") || clean.contains("clan") ->
          buildList {
            if (preset.guildUid.isNotBlank()) {
              add(QuickReplyChip("Saved: ${preset.guildUid}", preset.guildUid))
            }
            add(QuickReplyChip("Skip (No Guild)", ""))
          }
        clean.contains("(y/n)") ->
          listOf(
            QuickReplyChip("Yes (y)", "y"),
            QuickReplyChip("No (n)", "n"),
          )
        else -> emptyList()
      }

    _uiState.update {
      it.copy(
        status = TerminalStatus.WAITING_INPUT,
        quickReplyChips = chips,
        waitingPrompt = AnsiTerminalParser.stripAnsi(prompt).trim(),
      )
    }
  }

  fun importPythonScript(uri: Uri) {
    viewModelScope.launch {
      val result = workspaceRepo.importPythonFile(uri)
      result
        .onSuccess { file ->
          prefsRepo.setActiveScriptName(file.name)
          refreshWorkspaceFiles()
          showMessage("Imported ${file.name} & set as active script!")
          appendRawOutput(
            "\u001B[38;5;82m  ✔ Imported script '${file.name}' (${formatSize(file.sizeBytes)}). Ready on ▶ START.\u001B[0m\n",
            false,
          )
        }
        .onFailure { err -> showMessage(err.message ?: "Import failed") }
    }
  }

  fun selectActiveScript(fileName: String) {
    viewModelScope.launch {
      prefsRepo.setActiveScriptName(fileName)
      showMessage("Active script: $fileName")
    }
  }

  fun useBuiltinEngine() {
    viewModelScope.launch {
      prefsRepo.setActiveScriptName(BUILTIN_ENGINE_KEY)
      showMessage("Switched to $BUILTIN_ENGINE_DISPLAY")
    }
  }

  fun deleteWorkspaceFile(fileName: String) {
    viewModelScope.launch {
      workspaceRepo.deleteFile(fileName)
      if (_uiState.value.activeScriptName == fileName) {
        prefsRepo.setActiveScriptName(BUILTIN_ENGINE_KEY)
      }
      refreshWorkspaceFiles()
      showMessage("Deleted $fileName")
    }
  }

  fun openFilePreview(fileName: String) {
    viewModelScope.launch {
      val content = workspaceRepo.readFileContent(fileName)
      _uiState.update { it.copy(previewFileName = fileName, previewFileContent = content) }
    }
  }

  fun closeFilePreview() {
    _uiState.update { it.copy(previewFileName = null, previewFileContent = null) }
  }

  fun exportFile(fileName: String, destUri: Uri) {
    viewModelScope.launch {
      workspaceRepo
        .exportFileToUri(fileName, destUri)
        .onSuccess { showMessage("Saved $fileName successfully!") }
        .onFailure { showMessage(it.message ?: "Export failed") }
    }
  }

  fun saveQuickPreset(config: QuickPresetConfig) {
    viewModelScope.launch {
      prefsRepo.saveQuickPreset(config)
      showMessage(
        if (config.autoFillOnStart) "5-Second Auto-Fill enabled!" else "Quick preset saved."
      )
    }
  }

  fun toggleAutoUpdateCheck(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setAutoCheckUpdates(enabled) }
  }

  fun saveUpdateManifestUrl(url: String) {
    viewModelScope.launch {
      prefsRepo.setUpdateManifestUrl(url)
      checkForUpdates(silent = false)
    }
  }

  fun checkForUpdates(silent: Boolean = false) {
    viewModelScope.launch {
      _uiState.update { it.copy(updateState = UpdateCheckState.Checking) }
      val prefs = prefsRepo.preferencesFlow.first()
      val state = updateRepo.checkForUpdates(prefs.updateManifestUrl, prefs.activeScriptName)
      val checkedTime = System.currentTimeMillis()
      prefsRepo.setLastUpdateCheckMillis(checkedTime)
      _uiState.update { it.copy(updateState = state) }
      if (!silent) {
        when (state) {
          is UpdateCheckState.UpToDate -> showMessage(state.message)
          is UpdateCheckState.UpdateAvailable ->
            showMessage("Update available: v${state.manifest.latestAppVersion}")
          is UpdateCheckState.Error -> showMessage(state.message)
          else -> Unit
        }
      }
    }
  }

  fun applyScriptUpdate(manifest: UpdateManifest) {
    viewModelScope.launch {
      val target = _uiState.value.activeScriptName
      updateRepo
        .syncScriptFromManifest(manifest, target)
        .onSuccess {
          refreshWorkspaceFiles()
          refreshScriptHash(target)
          _uiState.update {
            it.copy(
              updateState =
                UpdateCheckState.UpToDate(
                  System.currentTimeMillis(),
                  "Script '$target' updated & verified!",
                )
            )
          }
          showMessage("Updated $target cleanly!")
        }
        .onFailure { showMessage(it.message ?: "Script update failed") }
    }
  }

  fun clearBannerMessage() {
    _uiState.update { it.copy(statusBannerMessage = null) }
  }

  private fun showMessage(msg: String) {
    _uiState.update { it.copy(statusBannerMessage = msg) }
  }

  fun clearConsole() {
    lineBuffer.clear()
    currentAnsiState = AnsiState()
    activeLineIndex = null
    _uiState.update { it.copy(consoleLines = emptyList()) }
  }

  private fun refreshWorkspaceFiles() {
    viewModelScope.launch {
      val files = workspaceRepo.listFiles()
      _uiState.update { it.copy(workspaceFiles = files) }
    }
  }

  private fun refreshScriptHash(fileName: String) {
    viewModelScope.launch {
      val sha = workspaceRepo.sha256(fileName)
      _uiState.update { it.copy(activeScriptSha = sha) }
    }
  }

  private fun appendRawOutput(chunk: String, isError: Boolean) {
    val current = _uiState.value.consoleLines.toMutableList()

    for (ch in chunk) {
      when (ch) {
        '\r' -> {
          // Carriage return overwrites current active line in-place (for progress bars)
          if (lineBuffer.isNotEmpty()) {
            val lineStr = lineBuffer.toString()
            val (parsed, _) = AnsiTerminalParser.parse(lineStr, currentAnsiState)
            val newLine = ConsoleLine(nextLineId++, parsed, lineStr, isError)
            val idx = activeLineIndex
            if (idx != null && idx in current.indices) {
              current[idx] = newLine
            } else {
              current.add(newLine)
              activeLineIndex = current.lastIndex
            }
            lineBuffer.clear()
          } else if (current.isNotEmpty() && activeLineIndex == null) {
            activeLineIndex = current.lastIndex
          }
        }
        '\n' -> {
          val lineStr = lineBuffer.toString()
          val (parsed, nextAnsi) = AnsiTerminalParser.parse(lineStr, currentAnsiState)
          currentAnsiState = nextAnsi
          val newLine = ConsoleLine(nextLineId++, parsed, lineStr, isError)
          val idx = activeLineIndex
          if (idx != null && idx in current.indices) {
            current[idx] = newLine
          } else {
            current.add(newLine)
          }
          lineBuffer.clear()
          activeLineIndex = null
        }
        else -> {
          lineBuffer.append(ch)
        }
      }
    }

    // Flush trailing partial prompt immediately (like `Choose Region (1/2) : `)
    if (lineBuffer.isNotEmpty()) {
      val partial = lineBuffer.toString()
      val (parsed, _) = AnsiTerminalParser.parse(partial, currentAnsiState)
      val newLine = ConsoleLine(nextLineId++, parsed, partial, isError)
      val idx = activeLineIndex
      if (idx != null && idx in current.indices) {
        current[idx] = newLine
      } else {
        current.add(newLine)
        activeLineIndex = current.lastIndex
      }
    }

    // Cap console history to keep UI smooth
    if (current.size > 1200) {
      val dropCount = current.size - 1200
      repeat(dropCount) { current.removeAt(0) }
      activeLineIndex = activeLineIndex?.let { (it - dropCount).coerceAtLeast(0) }
    }

    _uiState.update { it.copy(consoleLines = current) }
  }

  private fun startElapsedTimer() {
    timerJob?.cancel()
    _uiState.update { it.copy(elapsedSeconds = 0L) }
    timerJob =
      viewModelScope.launch {
        while (true) {
          delay(1000L)
          _uiState.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1L) }
        }
      }
  }

  private fun stopElapsedTimer() {
    timerJob?.cancel()
    timerJob = null
  }

  private fun observeConnectivity() {
    val cm =
      getApplication<Application>().getSystemService(Context.CONNECTIVITY_SERVICE)
        as? ConnectivityManager ?: return
    val initialOnline =
      cm.getNetworkCapabilities(cm.activeNetwork)
        ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
    _uiState.update { it.copy(isOnline = initialOnline) }

    val callback =
      object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
          _uiState.update { it.copy(isOnline = true) }
        }

        override fun onLost(network: Network) {
          val stillOnline =
            cm.getNetworkCapabilities(cm.activeNetwork)
              ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
          _uiState.update { it.copy(isOnline = stillOnline) }
        }
      }
    networkCallback = callback
    try {
      cm.registerDefaultNetworkCallback(callback)
    } catch (_: Exception) {}
  }

  override fun onCleared() {
    super.onCleared()
    stopElapsedTimer()
    val cm =
      getApplication<Application>().getSystemService(Context.CONNECTIVITY_SERVICE)
        as? ConnectivityManager
    networkCallback?.let { cb ->
      try {
        cm?.unregisterNetworkCallback(cb)
      } catch (_: Exception) {}
    }
  }

  private fun formatSize(bytes: Long): String =
    when {
      bytes < 1024 -> "$bytes B"
      bytes < 1024 * 1024 -> "${bytes / 1024} KB"
      else -> String.format("%.1f MB", bytes / (1024.0 * 1024.0))
    }
}
