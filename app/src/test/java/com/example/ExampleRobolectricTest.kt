package com.example

import com.example.l10n.AppLanguage
import com.example.l10n.Localization
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleRobolectricTest {

  @Test
  fun testLocalizationStrings() {
    val enStrings = Localization.stringsFor(AppLanguage.ENGLISH)
    val mrStrings = Localization.stringsFor(AppLanguage.MARATHI)
    assertEquals("जय महाराष्ट्र 🚩", enStrings.splashTitle)
    assertEquals("जय महाराष्ट्र 🚩", mrStrings.splashTitle)
    assertTrue(enStrings.navHome.isNotBlank())
    assertTrue(mrStrings.navHome.isNotBlank())
  }
}
