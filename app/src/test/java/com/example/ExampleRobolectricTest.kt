package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read app branding strings from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertEquals("Task Earning BD", context.getString(R.string.app_name))
    assertEquals("TASK EARNING BD", context.getString(R.string.brand_title))
    assertEquals("POWERED BY CYBER TEAM HELP", context.getString(R.string.brand_subtitle))
    assertEquals("MEHEBUB HASAN SHIMUL", context.getString(R.string.developer_credit))
  }
}
