package com.example.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.AutoUpdateSheet
import com.example.ui.components.BeginnerQuickBar
import com.example.ui.components.CommandInputBar
import com.example.ui.components.ControlButtonsRow
import com.example.ui.components.CyberCircuitBackground
import com.example.ui.components.FilePreviewDialog
import com.example.ui.components.LiveConsoleCard
import com.example.ui.components.PackagesSheet
import com.example.ui.components.QuickPresetSheet
import com.example.ui.components.TopBrandHeader
import com.example.ui.components.WorkspaceFilesSheet
import kotlinx.coroutines.launch

@Composable
fun TerminalScreen(viewModel: TerminalViewModel = viewModel()) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val listState = rememberLazyListState()
  val snackbarHostState = remember { SnackbarHostState() }

  var commandInput by remember { mutableStateOf("") }
  var showWorkspaceSheet by remember { mutableStateOf(false) }
  var showPresetSheet by remember { mutableStateOf(false) }
  var showPackagesSheet by remember { mutableStateOf(false) }
  var showUpdateSheet by remember { mutableStateOf(false) }
  var pendingExportFileName by remember { mutableStateOf<String?>(null) }

  // Zero-permission SAF Python file importer
  val importPyLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      uri?.let { viewModel.importPythonScript(it) }
    }

  // Zero-permission SAF file exporter (for accounts.txt, accounts.json, etc.)
  val exportFileLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("*/*")) { uri ->
      val fileName = pendingExportFileName
      pendingExportFileName = null
      if (uri != null && fileName != null) {
        viewModel.exportFile(fileName, uri)
      }
    }

  LaunchedEffect(uiState.statusBannerMessage) {
    val msg = uiState.statusBannerMessage
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearBannerMessage()
    }
  }

  val isAtBottom by remember {
    derivedStateOf {
      val layoutInfo = listState.layoutInfo
      val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
      layoutInfo.totalItemsCount == 0 || lastVisible >= layoutInfo.totalItemsCount - 2
    }
  }

  LaunchedEffect(uiState.consoleLines.size) {
    if (uiState.consoleLines.isNotEmpty() && isAtBottom) {
      listState.animateScrollToItem(uiState.consoleLines.lastIndex)
    }
  }

  Box(modifier = Modifier.fillMaxSize()) {
    CyberCircuitBackground(modifier = Modifier.fillMaxSize())

    Scaffold(
      containerColor = Color.Transparent,
      contentWindowInsets = WindowInsets(0, 0, 0, 0),
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
      Column(
        modifier =
          Modifier.fillMaxSize()
            .padding(innerPadding)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(
          modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          TopBrandHeader(
            status = uiState.status,
            elapsedSeconds = uiState.elapsedSeconds,
            activeScriptName = uiState.activeScriptName,
          )

          LiveConsoleCard(
            lines = uiState.consoleLines,
            isOnline = uiState.isOnline,
            outputFileCount = uiState.workspaceFiles.count { it.isOutputArtifact },
            updateState = uiState.updateState,
            listState = listState,
            showScrollToBottom = !isAtBottom && uiState.consoleLines.isNotEmpty(),
            onScrollToBottom = {
              scope.launch {
                if (uiState.consoleLines.isNotEmpty()) {
                  listState.animateScrollToItem(uiState.consoleLines.lastIndex)
                }
              }
            },
            onImportClick = {
              importPyLauncher.launch(arrayOf("text/x-python", "text/plain", "*/*"))
            },
            onWorkspaceClick = { showWorkspaceSheet = true },
            onPackagesClick = { showPackagesSheet = true },
            onAutoUpdateClick = { showUpdateSheet = true },
            modifier = Modifier.weight(1f),
          )

          BeginnerQuickBar(
            quickReplyChips = uiState.quickReplyChips,
            waitingPrompt = uiState.waitingPrompt,
            autoPresetEnabled = uiState.preferences.quickPreset.autoFillOnStart,
            onChipClick = { value -> viewModel.sendCommandOrInput(value) },
            onOpenQuickPreset = { showPresetSheet = true },
          )

          ControlButtonsRow(
            status = uiState.status,
            onStart = { viewModel.startScript() },
            onStop = { viewModel.stopScript() },
            onRestart = { viewModel.restartScript() },
          )

          CommandInputBar(
            value = commandInput,
            waitingPrompt = uiState.waitingPrompt,
            onValueChange = { commandInput = it },
            onSend = {
              val toSend = commandInput
              commandInput = ""
              viewModel.sendCommandOrInput(toSend)
            },
          )
          Spacer(modifier = Modifier.height(2.dp))
        }
      }
    }
  }

  if (showWorkspaceSheet) {
    WorkspaceFilesSheet(
      files = uiState.workspaceFiles,
      activeScriptName = uiState.activeScriptName,
      onDismiss = { showWorkspaceSheet = false },
      onImportScript = {
        importPyLauncher.launch(arrayOf("text/x-python", "text/plain", "*/*"))
      },
      onSelectScript = { viewModel.selectActiveScript(it) },
      onRunScript = {
        viewModel.selectActiveScript(it)
        viewModel.startScript()
      },
      onPreviewFile = { viewModel.openFilePreview(it) },
      onExportFile = { name ->
        pendingExportFileName = name
        exportFileLauncher.launch(name)
      },
      onDeleteFile = { viewModel.deleteWorkspaceFile(it) },
      onRestoreDefaultMain = { viewModel.restoreBundledMainScript() },
    )
  }

  if (showPresetSheet) {
    QuickPresetSheet(
      current = uiState.preferences.quickPreset,
      onSave = { viewModel.saveQuickPreset(it) },
      onSaveAndStart = {
        viewModel.saveQuickPreset(it)
        viewModel.startScript()
      },
      onDismiss = { showPresetSheet = false },
    )
  }

  if (showPackagesSheet) {
    PackagesSheet(
      packages = uiState.packages,
      onDismiss = { showPackagesSheet = false },
    )
  }

  if (showUpdateSheet) {
    AutoUpdateSheet(
      updateState = uiState.updateState,
      autoCheckEnabled = uiState.preferences.autoCheckUpdates,
      manifestUrl = uiState.preferences.updateManifestUrl,
      lastCheckedMillis = uiState.preferences.lastUpdateCheckMillis,
      activeScriptName = uiState.activeScriptName,
      activeScriptSha = uiState.activeScriptSha,
      onToggleAutoCheck = { viewModel.toggleAutoUpdateCheck(it) },
      onCheckNow = { url -> viewModel.saveUpdateManifestUrl(url) },
      onApplyScriptUpdate = { manifest -> viewModel.applyScriptUpdate(manifest) },
      onOpenReleaseUrl = { releaseUrl ->
        runCatching {
          context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(releaseUrl)))
        }
      },
      onDismiss = { showUpdateSheet = false },
    )
  }

  val previewName = uiState.previewFileName
  val previewContent = uiState.previewFileContent
  if (previewName != null && previewContent != null) {
    FilePreviewDialog(
      fileName = previewName,
      content = previewContent,
      onExport = {
        pendingExportFileName = previewName
        exportFileLauncher.launch(previewName)
      },
      onDismiss = { viewModel.closeFilePreview() },
    )
  }
}
