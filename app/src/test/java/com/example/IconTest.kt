package com.example

import android.graphics.BitmapFactory
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35])
class IconTest {
  /** Android 7 shows these pictures as the app icon; newer versions use the one in drawable-xxxhdpi. */
  @Test
  fun `the app icons are readable pictures`() {
    val icons = File("src/main/res").walk().filter { it.name.startsWith("ic_launcher") && it.extension == "webp" }.toList()
    assertEquals(11, icons.size) // two for each of five sizes, and the one for newer versions
    icons.forEach { assertNotNull(it.path, BitmapFactory.decodeFile(it.path)) }
  }
}
