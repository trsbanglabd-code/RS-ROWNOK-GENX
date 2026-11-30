package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BUILTIN_ENGINE_DISPLAY
import com.example.data.BUILTIN_ENGINE_KEY
import com.example.data.ConsoleLine
import com.example.data.QuickReplyChip
import com.example.data.TerminalStatus
import com.example.data.UpdateCheckState
import com.example.ui.theme.CyberCardBorder
import com.example.ui.theme.CyberDeepBg
import com.example.ui.theme.CyberGold
import com.example.ui.theme.CyberNeonAqua
import com.example.ui.theme.CyberNeonBlue
import com.example.ui.theme.CyberNeonCyan
import com.example.ui.theme.CyberNeonEmerald
import com.example.ui.theme.CyberNeonLime
import com.example.ui.theme.CyberNeonMagenta
import com.example.ui.theme.CyberNeonPink
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceElevated
import com.example.ui.theme.CyberTextMuted
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.CyberVoid
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun CyberCircuitBackground(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.background(CyberVoid)) {
    val w = size.width
    val h = size.height

    // Subtle radial cyber glow top and bottom
    drawRect(
      brush =
        Brush.radialGradient(
          colors = listOf(CyberNeonCyan.copy(alpha = 0.14f), Color.Transparent),
          center = Offset(w * 0.5f, 0f),
          radius = w * 0.9f,
        )
    )
    drawRect(
      brush =
        Brush.radialGradient(
          colors = listOf(CyberNeonEmerald.copy(alpha = 0.08f), Color.Transparent),
          center = Offset(w * 0.5f, h),
          radius = w * 0.85f,
        )
    )

    // Subtle circuit trace lines
    val traceColor = CyberNeonCyan.copy(alpha = 0.12f)
    val nodeColor = CyberNeonCyan.copy(alpha = 0.25f)
    val stroke = Stroke(width = 1.5f)
    val step = 72f

    var x = step
    while (x < w) {
      drawLine(traceColor, Offset(x, 0f), Offset(x, h * 0.09f), strokeWidth = 1.2f)
      drawLine(
        traceColor,
        Offset(x, h * 0.09f),
        Offset(x + 18f, h * 0.12f),
        strokeWidth = 1.2f,
      )
      drawCircle(nodeColor, radius = 3.2f, center = Offset(x + 18f, h * 0.12f), style = stroke)

      drawLine(traceColor, Offset(x, h), Offset(x, h * 0.91f), strokeWidth = 1.2f)
      drawLine(
        traceColor,
        Offset(x, h * 0.91f),
        Offset(x - 16f, h * 0.88f),
        strokeWidth = 1.2f,
      )
      drawCircle(nodeColor, radius = 3.2f, center = Offset(x - 16f, h * 0.88f), style = stroke)
      x += step * 1.4f
    }
  }
}

@Composable
fun TopBrandHeader(
  status: TerminalStatus,
  elapsedSeconds: Long,
  activeScriptName: String,
  modifier: Modifier = Modifier,
) {
  val borderBrush =
    Brush.horizontalGradient(
      listOf(CyberNeonCyan.copy(alpha = 0.85f), CyberNeonEmerald.copy(alpha = 0.75f))
    )

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = CyberSurface.copy(alpha = 0.92f),
    border = BorderStroke(1.2.dp, borderBrush),
    shadowElevation = 6.dp,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f),
      ) {
        Image(
          painter = painterResource(id = R.drawable.terminal_emblem_1796034668354),
          contentDescription = stringResource(R.string.cd_app_emblem),
          modifier =
            Modifier.size(40.dp)
              .clip(RoundedCornerShape(10.dp))
              .border(1.dp, CyberNeonCyan.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
          contentScale = ContentScale.Crop,
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
          Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.Bold,
              letterSpacing = 1.2.sp,
            ),
            color = CyberTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text =
              if (activeScriptName == BUILTIN_ENGINE_KEY) BUILTIN_ENGINE_DISPLAY
              else activeScriptName,
            style = MaterialTheme.typography.labelMedium,
            color = CyberNeonAqua,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Spacer(modifier = Modifier.width(8.dp))
      StatusPill(status = status, elapsedSeconds = elapsedSeconds)
    }
  }
}

@Composable
private fun StatusPill(status: TerminalStatus, elapsedSeconds: Long) {
  val isRunning = status == TerminalStatus.RUNNING || status == TerminalStatus.WAITING_INPUT
  val infiniteTransition = rememberInfiniteTransition(label = "status_pulse")
  val pulseAlpha by
    infiniteTransition.animateFloat(
      initialValue = 0.45f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(850, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "pulse",
    )

  val dotColor =
    when (status) {
      TerminalStatus.RUNNING -> CyberNeonLime
      TerminalStatus.WAITING_INPUT -> CyberGold
      TerminalStatus.STOPPING -> CyberNeonPink
      TerminalStatus.COMPLETED -> CyberNeonCyan
      TerminalStatus.ERROR -> CyberNeonPink
      TerminalStatus.IDLE -> CyberNeonAqua
    }

  val mins = elapsedSeconds / 60
  val secs = elapsedSeconds % 60
  val timeStr = String.format("%02d:%02d", mins, secs)

  val label =
    when (status) {
      TerminalStatus.RUNNING -> "Running • $timeStr"
      TerminalStatus.WAITING_INPUT -> "Input • $timeStr"
      TerminalStatus.STOPPING -> "Stopping..."
      TerminalStatus.COMPLETED -> "Done • $timeStr"
      TerminalStatus.ERROR -> "Error • $timeStr"
      TerminalStatus.IDLE -> "Ready • 00:00"
    }

  Surface(
    shape = RoundedCornerShape(999.dp),
    color = dotColor.copy(alpha = 0.12f),
    border = BorderStroke(1.dp, dotColor.copy(alpha = 0.55f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.size(8.dp)
            .clip(CircleShape)
            .background(dotColor.copy(alpha = if (isRunning) pulseAlpha else 1f))
      )
      Spacer(modifier = Modifier.width(7.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = if (isRunning) CyberNeonEmerald else CyberTextPrimary,
        maxLines = 1,
      )
    }
  }
}

@Composable
fun LiveConsoleCard(
  lines: List<ConsoleLine>,
  isOnline: Boolean,
  outputFileCount: Int,
  updateState: UpdateCheckState,
  listState: LazyListState,
  showScrollToBottom: Boolean,
  onScrollToBottom: () -> Unit,
  onImportClick: () -> Unit,
  onWorkspaceClick: () -> Unit,
  onPackagesClick: () -> Unit,
  onAutoUpdateClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val frameBorder =
    Brush.linearGradient(
      colors = listOf(CyberNeonCyan, CyberNeonBlue, CyberNeonMagenta),
    )

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    color = CyberDeepBg.copy(alpha = 0.94f),
    border = BorderStroke(1.5.dp, frameBorder),
    shadowElevation = 10.dp,
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      // Console Title Bar (macOS dots + LIVE CONSOLE + ONLINE + action buttons)
      Row(
        modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(Modifier.size(10.dp).clip(CircleShape).background(Color(0xFFFF5F56)))
          Spacer(Modifier.width(6.dp))
          Box(Modifier.size(10.dp).clip(CircleShape).background(Color(0xFFFFBD2E)))
          Spacer(Modifier.width(6.dp))
          Box(Modifier.size(10.dp).clip(CircleShape).background(Color(0xFF27C93F)))
          Spacer(Modifier.width(12.dp))
          Text(
            text = stringResource(R.string.console_title),
            style = MaterialTheme.typography.titleSmall.copy(
              color = CyberTextSecondary,
              letterSpacing = 1.4.sp,
            ),
            maxLines = 1,
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text =
              if (isOnline) stringResource(R.string.status_online)
              else stringResource(R.string.status_offline),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = if (isOnline) CyberNeonLime else CyberNeonPink,
          )
          Spacer(Modifier.width(2.dp))

          IconButton(
            onClick = onImportClick,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("import_script_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Add,
              contentDescription = stringResource(R.string.cd_import_script),
              tint = CyberNeonCyan,
              modifier = Modifier.size(20.dp),
            )
          }

          IconButton(
            onClick = onWorkspaceClick,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("workspace_files_button"),
          ) {
            if (outputFileCount > 0) {
              BadgedBox(
                badge = {
                  Badge(containerColor = CyberNeonEmerald, contentColor = CyberVoid) {
                    Text(outputFileCount.toString(), fontSize = 9.sp)
                  }
                }
              ) {
                Icon(
                  imageVector = Icons.Default.FolderOpen,
                  contentDescription = stringResource(R.string.cd_workspace_files),
                  tint = CyberNeonAqua,
                  modifier = Modifier.size(19.dp),
                )
              }
            } else {
              Icon(
                imageVector = Icons.Default.FolderOpen,
                contentDescription = stringResource(R.string.cd_workspace_files),
                tint = CyberNeonAqua,
                modifier = Modifier.size(19.dp),
              )
            }
          }

          IconButton(
            onClick = onAutoUpdateClick,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("auto_update_button"),
          ) {
            val hasUpdate = updateState is UpdateCheckState.UpdateAvailable
            BadgedBox(
              badge = {
                if (hasUpdate) {
                  Badge(containerColor = CyberNeonPink)
                }
              }
            ) {
              Icon(
                imageVector = Icons.Default.SystemUpdate,
                contentDescription = stringResource(R.string.cd_auto_update),
                tint = if (hasUpdate) CyberGold else CyberNeonMagenta,
                modifier = Modifier.size(19.dp),
              )
            }
          }
        }
      }

      HorizontalDivider(color = CyberCardBorder, thickness = 1.dp)

      // Pre-installed Library Ready Strip (Clickable to inspect packages)
      Surface(
        modifier =
          Modifier.fillMaxWidth()
            .clickable(onClick = onPackagesClick)
            .testTag("packages_banner"),
        color = CyberSurface.copy(alpha = 0.85f),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
              imageVector = Icons.Default.Memory,
              contentDescription = stringResource(R.string.cd_packages),
              tint = CyberNeonEmerald,
              modifier = Modifier.size(15.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
              text = "PRE-INSTALLED: requests • aiohttp • Crypto • play-scraper • fs",
              style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
              color = CyberTextSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Text(
            text = "NO PKG NEEDED",
            style = MaterialTheme.typography.labelMedium.copy(
              fontSize = 9.5.sp,
              fontWeight = FontWeight.Bold,
            ),
            color = CyberNeonEmerald,
          )
        }
      }

      HorizontalDivider(color = CyberCardBorder.copy(alpha = 0.6f), thickness = 0.8.dp)

      // Terminal Output Scroll Area
      Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
        val hScrollState = rememberScrollState()
        LazyColumn(
          state = listState,
          modifier = Modifier.fillMaxSize().horizontalScroll(hScrollState),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        ) {
          items(items = lines, key = { it.id }) { line ->
            Text(
              text = line.text,
              style = TextStyle(
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.5.sp,
                lineHeight = 16.sp,
                color = if (line.isError) CyberNeonPink else CyberTextPrimary,
              ),
              softWrap = false,
            )
          }
        }

        if (showScrollToBottom) {
          SmallFloatingActionButton(
            onClick = onScrollToBottom,
            containerColor = CyberSurfaceElevated.copy(alpha = 0.95f),
            contentColor = CyberNeonCyan,
            shape = CircleShape,
            modifier =
              Modifier.align(Alignment.BottomEnd)
                .padding(12.dp)
                .border(1.dp, CyberNeonCyan.copy(alpha = 0.6f), CircleShape)
                .testTag("scroll_bottom_fab"),
          ) {
            Icon(
              imageVector = Icons.Default.ArrowDownward,
              contentDescription = stringResource(R.string.cd_scroll_bottom),
            )
          }
        }
      }
    }
  }
}

@Composable
fun BeginnerQuickBar(
  quickReplyChips: List<QuickReplyChip>,
  waitingPrompt: String?,
  autoPresetEnabled: Boolean,
  onChipClick: (String) -> Unit,
  onOpenQuickPreset: () -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyRow(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    item {
      Surface(
        onClick = onOpenQuickPreset,
        shape = RoundedCornerShape(999.dp),
        color =
          if (autoPresetEnabled) CyberNeonEmerald.copy(alpha = 0.16f)
          else CyberSurfaceElevated,
        border =
          BorderStroke(
            1.dp,
            if (autoPresetEnabled) CyberNeonEmerald else CyberNeonCyan.copy(alpha = 0.45f),
          ),
        modifier = Modifier.minimumInteractiveComponentSize().testTag("quick_preset_chip"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Default.Bolt,
            contentDescription = stringResource(R.string.cd_quick_preset),
            tint = if (autoPresetEnabled) CyberNeonEmerald else CyberGold,
            modifier = Modifier.size(16.dp),
          )
          Spacer(Modifier.width(5.dp))
          Text(
            text = if (autoPresetEnabled) "5s Auto-Fill: ON" else "5s Quick Preset",
            style = MaterialTheme.typography.labelMedium,
            color = if (autoPresetEnabled) CyberNeonEmerald else CyberTextPrimary,
          )
        }
      }
    }

    if (waitingPrompt != null && quickReplyChips.isNotEmpty()) {
      items(quickReplyChips) { chip ->
        Surface(
          onClick = { onChipClick(chip.value) },
          shape = RoundedCornerShape(999.dp),
          color = CyberNeonCyan.copy(alpha = 0.15f),
          border = BorderStroke(1.dp, CyberNeonCyan.copy(alpha = 0.75f)),
          modifier = Modifier.minimumInteractiveComponentSize().testTag("quick_reply_${chip.label}"),
        ) {
          Text(
            text = chip.label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = CyberNeonCyan,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
          )
        }
      }
    }
  }
}

@Composable
fun ControlButtonsRow(
  status: TerminalStatus,
  onStart: () -> Unit,
  onStop: () -> Unit,
  onRestart: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isRunning = status == TerminalStatus.RUNNING || status == TerminalStatus.WAITING_INPUT
  val isStopping = status == TerminalStatus.STOPPING

  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    CyberControlPillButton(
      label = stringResource(R.string.btn_start),
      icon = Icons.Default.PlayArrow,
      accentColor = CyberNeonLime,
      enabled = !isRunning && !isStopping,
      onClick = onStart,
      modifier = Modifier.weight(1f).testTag("start_button"),
    )
    CyberControlPillButton(
      label = stringResource(R.string.btn_stop),
      icon = Icons.Default.Stop,
      accentColor = CyberNeonPink,
      enabled = isRunning,
      onClick = onStop,
      modifier = Modifier.weight(1f).testTag("stop_button"),
    )
    CyberControlPillButton(
      label = stringResource(R.string.btn_restart),
      icon = Icons.Default.Refresh,
      accentColor = CyberNeonCyan,
      enabled = !isStopping,
      onClick = onRestart,
      modifier = Modifier.weight(1f).testTag("restart_button"),
    )
  }
}

@Composable
private fun CyberControlPillButton(
  label: String,
  icon: ImageVector,
  accentColor: Color,
  enabled: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val borderColor by
    animateColorAsState(
      targetValue = if (enabled) accentColor else accentColor.copy(alpha = 0.25f),
      label = "btn_border",
    )
  val contentColor by
    animateColorAsState(
      targetValue = if (enabled) accentColor else CyberTextMuted,
      label = "btn_content",
    )

  OutlinedButton(
    onClick = onClick,
    enabled = enabled,
    shape = RoundedCornerShape(999.dp),
    border = BorderStroke(1.4.dp, borderColor),
    colors =
      ButtonDefaults.outlinedButtonColors(
        containerColor =
          if (enabled) accentColor.copy(alpha = 0.12f) else CyberSurface.copy(alpha = 0.6f),
        contentColor = contentColor,
        disabledContainerColor = CyberSurface.copy(alpha = 0.45f),
        disabledContentColor = CyberTextMuted,
      ),
    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp),
    modifier = modifier.minimumInteractiveComponentSize().height(50.dp),
  ) {
    Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
    Spacer(Modifier.width(5.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
      maxLines = 1,
    )
  }
}

@Composable
fun CommandInputBar(
  value: String,
  waitingPrompt: String?,
  onValueChange: (String) -> Unit,
  onSend: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val borderColor =
    if (waitingPrompt != null) CyberGold.copy(alpha = 0.85f)
    else CyberCardBorder

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(999.dp),
    color = CyberSurface.copy(alpha = 0.96f),
    border = BorderStroke(1.2.dp, borderColor),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = ">",
        style = MaterialTheme.typography.titleSmall.copy(
          color = if (waitingPrompt != null) CyberGold else CyberNeonCyan,
          fontWeight = FontWeight.Bold,
          fontSize = 16.sp,
        ),
      )
      Spacer(Modifier.width(10.dp))

      Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
        if (value.isEmpty()) {
          Text(
            text = waitingPrompt ?: stringResource(R.string.command_hint),
            style = MaterialTheme.typography.bodyMedium.copy(
              fontFamily = JetBrainsMonoFontFamily,
              color = CyberTextMuted,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        BasicTextField(
          value = value,
          onValueChange = onValueChange,
          singleLine = true,
          textStyle =
            TextStyle(
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 14.sp,
              color = CyberTextPrimary,
            ),
          cursorBrush = SolidColor(CyberNeonCyan),
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
          keyboardActions = KeyboardActions(onSend = { onSend() }),
          modifier = Modifier.fillMaxWidth().testTag("command_input"),
        )
      }

      Spacer(Modifier.width(8.dp))
      Surface(
        onClick = onSend,
        shape = CircleShape,
        color = CyberNeonCyan,
        modifier = Modifier.size(44.dp).minimumInteractiveComponentSize().testTag("send_command_button"),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.Send,
            contentDescription = stringResource(R.string.cd_send_command),
            tint = CyberVoid,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }
  }
}
