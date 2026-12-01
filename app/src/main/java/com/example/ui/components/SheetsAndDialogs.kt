package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.BUILTIN_ENGINE_DISPLAY
import com.example.data.BUILTIN_ENGINE_KEY
import com.example.data.PythonPackageInfo
import com.example.data.QuickPresetConfig
import com.example.data.UpdateCheckState
import com.example.data.UpdateManifest
import com.example.data.WorkspaceFile
import com.example.ui.theme.CyberCardBorder
import com.example.ui.theme.CyberDeepBg
import com.example.ui.theme.CyberGold
import com.example.ui.theme.CyberNeonAqua
import com.example.ui.theme.CyberNeonCyan
import com.example.ui.theme.CyberNeonEmerald
import com.example.ui.theme.CyberNeonLime
import com.example.ui.theme.CyberNeonPink
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceElevated
import com.example.ui.theme.CyberTextMuted
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.CyberVoid
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkspaceFilesSheet(
  files: List<WorkspaceFile>,
  activeScriptName: String,
  onDismiss: () -> Unit,
  onImportScript: () -> Unit,
  onSelectScript: (String) -> Unit,
  onRunScript: (String) -> Unit,
  onPreviewFile: (String) -> Unit,
  onExportFile: (String) -> Unit,
  onDeleteFile: (String) -> Unit,
  onUseBuiltinEngine: () -> Unit,
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = CyberSurface,
    contentColor = CyberTextPrimary,
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Output & Workspace Files",
            style = MaterialTheme.typography.titleMedium,
            color = CyberTextPrimary,
          )
          Text(
            text = "Auto-saved in Downloads/RS_ROWNOK_GEN (Built-in engine is private)",
            style = MaterialTheme.typography.bodyMedium,
            color = CyberTextSecondary,
          )
        }
        Button(
          onClick = onImportScript,
          colors = ButtonDefaults.buttonColors(containerColor = CyberNeonCyan, contentColor = CyberVoid),
          modifier = Modifier.minimumInteractiveComponentSize().testTag("sheet_import_py_button"),
        ) {
          Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(4.dp))
          Text("Import .py")
        }
      }

      Spacer(Modifier.height(12.dp))
      HorizontalDivider(color = CyberCardBorder)
      Spacer(Modifier.height(10.dp))

      if (files.isEmpty()) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = CyberSurfaceElevated,
          border = BorderStroke(1.dp, CyberCardBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = "No output files yet",
              style = MaterialTheme.typography.labelLarge,
              color = CyberTextPrimary,
            )
            Text(
              text = "Tap ▶ START to generate accounts.txt and accounts.json. Built-in engine source is private and hidden.",
              style = MaterialTheme.typography.bodyMedium,
              color = CyberTextSecondary,
            )
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(files, key = { it.name }) { file ->
            val isActive = file.name == activeScriptName
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = if (isActive) CyberNeonCyan.copy(alpha = 0.1f) else CyberSurfaceElevated,
              border =
                BorderStroke(
                  1.dp,
                  if (isActive) CyberNeonCyan else CyberCardBorder,
                ),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector =
                    if (file.isPythonScript) Icons.Default.Code else Icons.Default.Description,
                  contentDescription = null,
                  tint = if (file.isPythonScript) CyberNeonCyan else CyberNeonEmerald,
                  modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = if (isActive) "${file.name}  • ACTIVE" else file.name,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                    color = if (isActive) CyberNeonCyan else CyberTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = "${formatBytes(file.sizeBytes)} • ${formatTime(file.lastModifiedMillis)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyberTextMuted,
                  )
                }

                if (file.isPythonScript) {
                  IconButton(
                    onClick = {
                      onSelectScript(file.name)
                      onRunScript(file.name)
                      onDismiss()
                    },
                    modifier = Modifier.minimumInteractiveComponentSize(),
                  ) {
                    Icon(
                      Icons.Default.PlayArrow,
                      contentDescription = "Run ${file.name}",
                      tint = CyberNeonLime,
                    )
                  }
                }
                IconButton(
                  onClick = { onPreviewFile(file.name) },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Icon(
                    Icons.Default.Description,
                    contentDescription = "View ${file.name}",
                    tint = CyberNeonAqua,
                  )
                }
                IconButton(
                  onClick = { onExportFile(file.name) },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Icon(
                    Icons.Default.Download,
                    contentDescription = "Export ${file.name}",
                    tint = CyberGold,
                  )
                }
                IconButton(
                  onClick = { onDeleteFile(file.name) },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Icon(
                    Icons.Default.DeleteOutline,
                    contentDescription = "Delete ${file.name}",
                    tint = CyberNeonPink,
                  )
                }
              }
            }
          }
        }
      }

      if (activeScriptName != BUILTIN_ENGINE_KEY) {
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
          onClick = {
            onUseBuiltinEngine()
            onDismiss()
          },
          border = BorderStroke(1.dp, CyberCardBorder),
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        ) {
          Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("Use $BUILTIN_ENGINE_DISPLAY")
        }
      }
      Spacer(Modifier.height(18.dp))
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickPresetSheet(
  current: QuickPresetConfig,
  onSave: (QuickPresetConfig) -> Unit,
  onSaveAndStart: (QuickPresetConfig) -> Unit,
  onDismiss: () -> Unit,
) {
  var autoFill by remember(current) { mutableStateOf(current.autoFillOnStart) }
  var region by remember(current) { mutableStateOf(current.regionChoice) }
  var count by remember(current) { mutableStateOf(current.accountCount) }
  var threads by remember(current) { mutableStateOf(current.threads) }
  var guildUid by remember(current) { mutableStateOf(current.guildUid) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = CyberSurface,
    contentColor = CyberTextPrimary,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = "5-Second Quick Preset (Beginner Mode)",
        style = MaterialTheme.typography.titleMedium,
        color = CyberNeonCyan,
      )
      Text(
        text = "Enable Auto-Fill so tapping START runs your full workflow automatically with zero typing.",
        style = MaterialTheme.typography.bodyMedium,
        color = CyberTextSecondary,
      )

      Surface(
        shape = RoundedCornerShape(14.dp),
        color = CyberSurfaceElevated,
        border = BorderStroke(1.dp, if (autoFill) CyberNeonEmerald else CyberCardBorder),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Auto-Fill Prompts on START",
              style = MaterialTheme.typography.labelLarge,
              color = CyberTextPrimary,
            )
            Text(
              text = "Turns 5-minute manual setup into 5 seconds",
              style = MaterialTheme.typography.bodyMedium,
              color = CyberTextSecondary,
            )
          }
          Switch(
            checked = autoFill,
            onCheckedChange = { autoFill = it },
            modifier = Modifier.testTag("preset_autofill_switch"),
          )
        }
      }

      Text("Server / Region", style = MaterialTheme.typography.labelMedium, color = CyberTextSecondary)
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        FilterChip(
          selected = region == "1",
          onClick = { region = "1" },
          label = { Text("🇧🇩 Bangladesh (1)") },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyberNeonCyan.copy(alpha = 0.2f)),
        )
        FilterChip(
          selected = region == "2",
          onClick = { region = "2" },
          label = { Text("🇮🇳 India (2)") },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyberNeonCyan.copy(alpha = 0.2f)),
        )
      }

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = count,
          onValueChange = { if (it.all(Char::isDigit)) count = it },
          label = { Text("Accounts") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = threads,
          onValueChange = { val clean = it.trim().lowercase(); if (clean.isEmpty() || clean == "auto" || "auto".startsWith(clean) || clean.all(Char::isDigit)) threads = it.trim() },
          label = { Text("Threads (auto / 1-60)") },
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
      }

      OutlinedTextField(
        value = guildUid,
        onValueChange = { if (it.all(Char::isDigit)) guildUid = it },
        label = { Text("Guild UID (optional — leave blank to skip)") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth(),
      )

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
          onClick = {
            onSave(
              QuickPresetConfig(
                autoFillOnStart = autoFill,
                regionChoice = region,
                accountCount = count.ifBlank { "4" },
                threads = threads.ifBlank { "auto" },
                guildUid = guildUid,
              )
            )
            onDismiss()
          },
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
        ) {
          Text("Save Preset")
        }
        Button(
          onClick = {
            onSaveAndStart(
              QuickPresetConfig(
                autoFillOnStart = true,
                regionChoice = region,
                accountCount = count.ifBlank { "4" },
                threads = threads.ifBlank { "auto" },
                guildUid = guildUid,
              )
            )
            onDismiss()
          },
          colors = ButtonDefaults.buttonColors(containerColor = CyberNeonLime, contentColor = CyberVoid),
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("preset_save_run_button"),
        ) {
          Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(4.dp))
          Text("Save & Run")
        }
      }
      Spacer(Modifier.height(14.dp))
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PackagesSheet(
  packages: List<PythonPackageInfo>,
  onDismiss: () -> Unit,
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = CyberSurface,
    contentColor = CyberTextPrimary,
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp)) {
      Text(
        text = "Pre-Installed Python Libraries",
        style = MaterialTheme.typography.titleMedium,
        color = CyberNeonEmerald,
      )
      Text(
        text = "All libraries & file-system tools are pre-bundled. Zero pkg install required.",
        style = MaterialTheme.typography.bodyMedium,
        color = CyberTextSecondary,
      )
      Spacer(Modifier.height(12.dp))
      LazyColumn(
        modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items(packages, key = { it.name }) { pkg ->
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = CyberSurfaceElevated,
            border = BorderStroke(1.dp, CyberCardBorder),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = if (pkg.available) CyberNeonLime else CyberNeonPink,
                modifier = Modifier.size(20.dp),
              )
              Spacer(Modifier.width(10.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "${pkg.name} (${pkg.version})",
                  style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                  color = CyberTextPrimary,
                )
                Text(
                  text = pkg.description,
                  style = MaterialTheme.typography.bodyMedium,
                  color = CyberTextSecondary,
                )
              }
              Text(
                text = if (pkg.available) "READY" else "ERROR",
                style = MaterialTheme.typography.labelMedium,
                color = if (pkg.available) CyberNeonEmerald else CyberNeonPink,
              )
            }
          }
        }
      }
      Spacer(Modifier.height(18.dp))
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoUpdateSheet(
  updateState: UpdateCheckState,
  autoCheckEnabled: Boolean,
  manifestUrl: String,
  lastCheckedMillis: Long,
  activeScriptName: String,
  activeScriptSha: String,
  onToggleAutoCheck: (Boolean) -> Unit,
  onCheckNow: (String) -> Unit,
  onApplyScriptUpdate: (UpdateManifest) -> Unit,
  onOpenReleaseUrl: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  var urlInput by remember(manifestUrl) { mutableStateOf(manifestUrl) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = CyberSurface,
    contentColor = CyberTextPrimary,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.SystemUpdate, contentDescription = null, tint = CyberNeonCyan)
        Spacer(Modifier.width(8.dp))
        Text(
          text = "RS ROWNOK GEN Auto-Update System",
          style = MaterialTheme.typography.titleMedium,
          color = CyberTextPrimary,
        )
      }

      Surface(
        shape = RoundedCornerShape(14.dp),
        color = CyberSurfaceElevated,
        border = BorderStroke(1.dp, CyberCardBorder),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "App Version: v${BuildConfig.VERSION_NAME} (Code ${BuildConfig.VERSION_CODE})",
            style = MaterialTheme.typography.labelLarge,
            color = CyberNeonCyan,
          )
          Text(
            text =
              "Active Engine: ${if (activeScriptName == BUILTIN_ENGINE_KEY) BUILTIN_ENGINE_DISPLAY else activeScriptName}",
            style = MaterialTheme.typography.bodyMedium,
            color = CyberTextPrimary,
          )
          Text(
            text = "SHA-256: ${activeScriptSha.take(24)}...",
            style = MaterialTheme.typography.labelMedium,
            color = CyberTextMuted,
          )
          if (lastCheckedMillis > 0L) {
            Text(
              text = "Last Checked: ${formatTime(lastCheckedMillis)}",
              style = MaterialTheme.typography.labelMedium,
              color = CyberTextSecondary,
            )
          }
        }
      }

      when (updateState) {
        is UpdateCheckState.Checking -> {
          LinearProgressIndicator(
            modifier = Modifier.fillMaxWidth(),
            color = CyberNeonCyan,
            trackColor = CyberSurfaceElevated,
          )
        }
        is UpdateCheckState.UpToDate -> {
          Text(updateState.message, style = MaterialTheme.typography.bodyMedium, color = CyberNeonEmerald)
        }
        is UpdateCheckState.Error -> {
          Text(updateState.message, style = MaterialTheme.typography.bodyMedium, color = CyberNeonPink)
        }
        is UpdateCheckState.UpdateAvailable -> {
          val manifest = updateState.manifest
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = CyberNeonLime.copy(alpha = 0.1f),
            border = BorderStroke(1.dp, CyberNeonLime),
          ) {
            Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(
                text = "New Version Ready: v${manifest.latestAppVersion}",
                style = MaterialTheme.typography.labelLarge,
                color = CyberNeonLime,
              )
              Text(
                text = manifest.changelog,
                style = MaterialTheme.typography.bodyMedium,
                color = CyberTextPrimary,
              )
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!manifest.scriptUrl.isNullOrBlank()) {
                  Button(
                    onClick = { onApplyScriptUpdate(manifest) },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberNeonLime, contentColor = CyberVoid),
                    modifier = Modifier.minimumInteractiveComponentSize(),
                  ) {
                    Text("Sync Script")
                  }
                }
                if (manifest.releaseUrl.isNotBlank()) {
                  OutlinedButton(
                    onClick = { onOpenReleaseUrl(manifest.releaseUrl) },
                    modifier = Modifier.minimumInteractiveComponentSize(),
                  ) {
                    Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Open Release")
                  }
                }
              }
            }
          }
        }
        UpdateCheckState.Idle -> Unit
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("Auto-Check on Startup", style = MaterialTheme.typography.labelLarge)
          Text(
            "Automatically verifies updates & script hashes when opened",
            style = MaterialTheme.typography.bodyMedium,
            color = CyberTextSecondary,
          )
        }
        Switch(checked = autoCheckEnabled, onCheckedChange = onToggleAutoCheck)
      }

      OutlinedTextField(
        value = urlInput,
        onValueChange = { urlInput = it },
        label = { Text("HTTPS Update Manifest JSON URL (optional)") },
        placeholder = { Text("https://example.com/rs-rownok-update.json") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )

      Button(
        onClick = { onCheckNow(urlInput) },
        colors = ButtonDefaults.buttonColors(containerColor = CyberNeonCyan, contentColor = CyberVoid),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("check_updates_now_button"),
      ) {
        Icon(Icons.Default.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text("Check & Verify Updates Now")
      }
      Spacer(Modifier.height(14.dp))
    }
  }
}

@Composable
fun FilePreviewDialog(
  fileName: String,
  content: String,
  onExport: () -> Unit,
  onDismiss: () -> Unit,
) {
  val clipboard = LocalClipboardManager.current
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = CyberSurface,
    titleContentColor = CyberNeonCyan,
    textContentColor = CyberTextPrimary,
    title = { Text(fileName, maxLines = 1, overflow = TextOverflow.Ellipsis) },
    text = {
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = CyberDeepBg,
        border = BorderStroke(1.dp, CyberCardBorder),
        modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp, max = 340.dp),
      ) {
        Text(
          text = content.ifEmpty { "(Empty file)" },
          style = MaterialTheme.typography.bodySmall.copy(
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
          ),
          modifier =
            Modifier.padding(10.dp)
              .verticalScroll(rememberScrollState())
              .horizontalScroll(rememberScrollState()),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = onExport,
        colors = ButtonDefaults.buttonColors(containerColor = CyberNeonCyan, contentColor = CyberVoid),
      ) {
        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text("Save Copy")
      }
    },
    dismissButton = {
      Row {
        TextButton(onClick = { clipboard.setText(AnnotatedString(content)) }) {
          Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Copy")
        }
        TextButton(onClick = onDismiss) { Text("Close") }
      }
    },
  )
}

private fun formatBytes(bytes: Long): String =
  when {
    bytes < 1024 -> "$bytes B"
    bytes < 1024 * 1024 -> "${bytes / 1024} KB"
    else -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
  }

private fun formatTime(millis: Long): String =
  SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(Date(millis))
