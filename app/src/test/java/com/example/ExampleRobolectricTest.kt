package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.buildMapsUri
import com.example.data.buildPhoneUri
import com.example.data.buildWhatsAppUri
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Sundar Salon", appName)
  }

  @Test
  fun `external uri builders format Indian numbers and queries`() {
    val waUri = buildWhatsAppUri("9829054321", "Hello Salon")
    assertEquals("https", waUri.scheme)
    assertEquals("wa.me", waUri.host)
    assertTrue(waUri.path?.contains("919829054321") == true)

    val telUri = buildPhoneUri("8824445666")
    assertEquals("tel:+918824445666", telUri.toString())

    val mapsUri = buildMapsUri("Sundar Hair Salon", "Kota Road, Mandalgarh")
    assertEquals("https", mapsUri.scheme)
    assertTrue(mapsUri.toString().contains("Sundar"))
  }
}
