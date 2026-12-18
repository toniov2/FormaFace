package com.example

import com.example.model.BuiltInWatchfaces
import com.example.model.ClockLayoutStyle
import com.example.model.ComplicationType
import com.example.model.M3ShapeStyle
import com.example.model.MaterialPalettes
import com.example.model.RedmiWatchProfile
import com.example.model.WatchShortcutAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun presets_and_palettes_resolve_cleanly() {
    assertEquals(16, BuiltInWatchfaces.defaults.size)
    BuiltInWatchfaces.defaults.forEach { preset ->
      val palette = preset.resolvedPalette()
      assertEquals(preset.paletteId, palette.id)
      assertFalse(preset.pulseColon)
      assertTrue(preset.topShortcut in WatchShortcutAction.entries)
      assertTrue(preset.bottomLeftShortcut in WatchShortcutAction.entries)
      assertTrue(preset.bottomRightShortcut in WatchShortcutAction.entries)
    }
    assertEquals(WatchShortcutAction.WORKOUT, ComplicationType.STEPS.defaultShortcut)
    assertEquals(WatchShortcutAction.HEART_RATE, ComplicationType.HEART_RATE.defaultShortcut)
    assertEquals(390, RedmiWatchProfile.REDMI_WATCH_6_ACTIVE.widthPx)
    assertEquals(450, RedmiWatchProfile.REDMI_WATCH_6_ACTIVE.heightPx)
    assertEquals(15, M3ShapeStyle.entries.size)
    assertTrue(MaterialPalettes.presets.size >= 14)
  }

  @Test
  fun custom_accent_and_layouts_are_valid() {
    val base = BuiltInWatchfaces.defaults.first()
    val customHex = 0xFFFFB4A9L
    val overridden = base.copy(customAccentHex = customHex).resolvedPalette()
    assertEquals(customHex, overridden.primaryHex)

    ClockLayoutStyle.entries.forEach { layout ->
      assertTrue(layout.labelRu.isNotBlank())
      assertTrue(layout.descriptionRu.isNotBlank())
    }
  }
}
