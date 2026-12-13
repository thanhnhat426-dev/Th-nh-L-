package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.CompressorCatalog
import com.example.qr.generateQrCodeBitmap
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches Khoa may tau bien`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Khoa máy tàu biển", appName)
    }

    @Test
    fun `compressor catalog and qr bitmap are valid`() {
        assertTrue(CompressorCatalog.practiceQuestions.size >= 15)
        assertTrue(CompressorCatalog.principleStages.size == 4)
        val qrBitmap = generateQrCodeBitmap(CompressorCatalog.EQUIPMENT_QR_CODE, 128)
        assertNotNull(qrBitmap)
    }
}
