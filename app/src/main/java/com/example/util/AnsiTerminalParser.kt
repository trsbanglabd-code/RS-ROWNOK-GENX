package com.example.util

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import com.example.ui.theme.CyberTextPrimary

data class AnsiState(
  val color: Color = CyberTextPrimary,
  val bold: Boolean = false,
  val dim: Boolean = false,
)

object AnsiTerminalParser {

  private val ansiRegex = Regex("\u001B\\[([0-9;]*)m")

  private val standardColors =
    mapOf(
      30 to Color(0xFF475569),
      31 to Color(0xFFEF4444),
      32 to Color(0xFF22C55E),
      33 to Color(0xFFEAB308),
      34 to Color(0xFF3B82F6),
      35 to Color(0xFFD946EF),
      36 to Color(0xFF06B6D4),
      37 to Color(0xFFE2E8F0),
      90 to Color(0xFF64748B),
      91 to Color(0xFFF43F5E),
      92 to Color(0xFF4ADE80),
      93 to Color(0xFFFACC15),
      94 to Color(0xFF60A5FA),
      95 to Color(0xFFF472B6),
      96 to Color(0xFF22D3EE),
      97 to Color(0xFFF8FAFC),
    )

  private fun xterm256Color(index: Int): Color {
    return when (index) {
      220 -> Color(0xFFFFD700) // GOLD
      201 -> Color(0xFFFF2EC4) // PINK
      51 -> Color(0xFF00F0FF) // AQUA
      82 -> Color(0xFF5CE65C) // LIME
      208 -> Color(0xFFFF8C00) // ORANGE
      135 -> Color(0xFFAF5FFF) // PURPLE
      in 0..15 -> {
        val std =
          listOf(
            Color(0xFF1E293B),
            Color(0xFFEF4444),
            Color(0xFF22C55E),
            Color(0xFFEAB308),
            Color(0xFF3B82F6),
            Color(0xFFD946EF),
            Color(0xFF06B6D4),
            Color(0xFFE2E8F0),
            Color(0xFF64748B),
            Color(0xFFF43F5E),
            Color(0xFF4ADE80),
            Color(0xFFFACC15),
            Color(0xFF60A5FA),
            Color(0xFFF472B6),
            Color(0xFF22D3EE),
            Color(0xFFF8FAFC),
          )
        std[index]
      }
      in 16..231 -> {
        val c = index - 16
        val r = (c / 36)
        val g = (c % 36) / 6
        val b = c % 6
        fun comp(v: Int) = if (v == 0) 0 else 55 + v * 40
        Color(comp(r), comp(g), comp(b))
      }
      in 232..255 -> {
        val gray = 8 + (index - 232) * 10
        Color(gray, gray, gray)
      }
      else -> CyberTextPrimary
    }
  }

  fun parse(text: String, initialState: AnsiState = AnsiState()): Pair<AnnotatedString, AnsiState> {
    var state = initialState
    var lastIndex = 0
    val annotated = buildAnnotatedString {
      for (match in ansiRegex.findAll(text)) {
        if (match.range.first > lastIndex) {
          val segment = text.substring(lastIndex, match.range.first)
          appendStyled(segment, state)
        }
        state = applySgr(state, match.groupValues[1])
        lastIndex = match.range.last + 1
      }
      if (lastIndex < text.length) {
        appendStyled(text.substring(lastIndex), state)
      }
    }
    return annotated to state
  }

  private fun AnnotatedString.Builder.appendStyled(segment: String, state: AnsiState) {
    val start = length
    append(segment)
    val effectiveColor = if (state.dim) state.color.copy(alpha = 0.6f) else state.color
    addStyle(
      SpanStyle(
        color = effectiveColor,
        fontWeight = if (state.bold) FontWeight.Bold else FontWeight.Normal,
      ),
      start,
      length,
    )
  }

  private fun applySgr(current: AnsiState, rawCodes: String): AnsiState {
    if (rawCodes.isEmpty()) return AnsiState()
    val codes = rawCodes.split(";").mapNotNull { it.toIntOrNull() }
    if (codes.isEmpty()) return AnsiState()

    var state = current
    var i = 0
    while (i < codes.size) {
      when (val code = codes[i]) {
        0 -> state = AnsiState()
        1 -> state = state.copy(bold = true)
        2 -> state = state.copy(dim = true)
        22 -> state = state.copy(bold = false, dim = false)
        39 -> state = state.copy(color = CyberTextPrimary)
        in 30..37,
        in 90..97 -> {
          state = state.copy(color = standardColors[code] ?: state.color)
        }
        38 -> {
          if (i + 2 < codes.size && codes[i + 1] == 5) {
            state = state.copy(color = xterm256Color(codes[i + 2]))
            i += 2
          } else if (i + 4 < codes.size && codes[i + 1] == 2) {
            val r = codes[i + 2].coerceIn(0, 255)
            val g = codes[i + 3].coerceIn(0, 255)
            val b = codes[i + 4].coerceIn(0, 255)
            state = state.copy(color = Color(r, g, b))
            i += 4
          }
        }
      }
      i++
    }
    return state
  }

  fun stripAnsi(text: String): String = ansiRegex.replace(text, "")
}
