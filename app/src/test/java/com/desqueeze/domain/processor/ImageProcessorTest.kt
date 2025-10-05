package com.desqueeze.domain.processor

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.desqueeze.domain.model.ProcessingResult
import com.desqueeze.domain.model.SqueezeRatio
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import com.google.common.truth.Truth.assertThat
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

class ImageProcessorTest {

    private lateinit var context: Context
    private lateinit var imageProcessor: ImageProcessor
    private lateinit var mockUri: Uri
    private lateinit var mockFile: File
    private lateinit var mockBitmap: Bitmap

    @Before
    fun setup() {
        context = mockk(relaxed = true)
        imageProcessor = ImageProcessor(context)
        mockUri = mockk()
        mockFile = mockk(relaxed = true)
        mockBitmap = mockk(relaxed = true)

        mockkStatic(BitmapFactory::class)
        mockkStatic(Bitmap::class)
        mockkStatic(Uri::class)
    }

    @Test
    fun `processImage returns success when processing completes`() = runTest {
        // Given
        val inputStream = mockk<InputStream>(relaxed = true)
        val outputStream = mockk<FileOutputStream>(relaxed = true)
        val options = BitmapFactory.Options()

        every { context.contentResolver.openInputStream(mockUri) } returns inputStream
        every { mockFile.extension } returns "jpg"
        every { mockFile.absolutePath } returns "/test/output.jpg"
        every { Uri.fromFile(mockFile) } returns mockUri

        every { BitmapFactory.decodeStream(any(), any(), any<BitmapFactory.Options>()) } returns mockBitmap
        every { mockBitmap.width } returns 1920
        every { mockBitmap.height } returns 1080
        every { mockBitmap.compress(any(), any(), any()) } returns true
        every { mockBitmap.recycle() } just Runs

        every {
            Bitmap.createBitmap(any(), any(), any(), any(), any(), any<android.graphics.Matrix>(), any())
        } returns mockBitmap

        mockkConstructor(FileOutputStream::class)
        every { anyConstructed<FileOutputStream>().use(any<(FileOutputStream) -> Unit>()) } answers {
            val block = arg<(FileOutputStream) -> Unit>(0)
            block(outputStream)
            Unit
        }

        // When
        val result = imageProcessor.processImage(
            inputUri = mockUri,
            outputFile = mockFile,
            squeezeRatio = SqueezeRatio.RATIO_1_33,
            quality = 95
        )

        // Then
        assertThat(result).isInstanceOf(ProcessingResult.Success::class.java)
        val successResult = result as ProcessingResult.Success
        assertThat(successResult.outputUri).isEqualTo(mockUri)
    }

    @Test
    fun `processImage returns error when input stream cannot be opened`() = runTest {
        // Given
        every { context.contentResolver.openInputStream(mockUri) } returns null

        // When
        val result = imageProcessor.processImage(
            inputUri = mockUri,
            outputFile = mockFile,
            squeezeRatio = SqueezeRatio.RATIO_1_33
        )

        // Then
        assertThat(result).isInstanceOf(ProcessingResult.Error::class.java)
        val errorResult = result as ProcessingResult.Error
        assertThat(errorResult.message).contains("Cannot open input file")
    }

    @Test
    fun `processImage applies custom ratio when provided`() = runTest {
        // Given
        val customRatio = 1.65f
        val inputStream = mockk<InputStream>(relaxed = true)

        every { context.contentResolver.openInputStream(mockUri) } returns inputStream
        every { mockFile.extension } returns "jpg"
        every { Uri.fromFile(mockFile) } returns mockUri

        every { BitmapFactory.decodeStream(any(), any(), any<BitmapFactory.Options>()) } returns mockBitmap
        every { mockBitmap.width } returns 1920
        every { mockBitmap.height } returns 1080
        every { mockBitmap.compress(any(), any(), any()) } returns true
        every { mockBitmap.recycle() } just Runs

        val matrixSlot = slot<android.graphics.Matrix>()
        every {
            Bitmap.createBitmap(any(), any(), any(), any(), any(), capture(matrixSlot), any())
        } returns mockBitmap

        mockkConstructor(FileOutputStream::class)
        every { anyConstructed<FileOutputStream>().use(any<(FileOutputStream) -> Unit>()) } answers {
            Unit
        }

        // When
        val result = imageProcessor.processImage(
            inputUri = mockUri,
            outputFile = mockFile,
            squeezeRatio = SqueezeRatio.CUSTOM,
            customRatio = customRatio,
            quality = 95
        )

        // Then
        assertThat(result).isInstanceOf(ProcessingResult.Success::class.java)
    }

    @Test
    fun `processImage handles different image formats correctly`() = runTest {
        // Test PNG format
        testImageFormat("png", Bitmap.CompressFormat.PNG)

        // Test WebP format
        testImageFormat("webp", Bitmap.CompressFormat.WEBP_LOSSLESS)

        // Test JPEG format (default)
        testImageFormat("jpg", Bitmap.CompressFormat.JPEG)
        testImageFormat("jpeg", Bitmap.CompressFormat.JPEG)
        testImageFormat("unknown", Bitmap.CompressFormat.JPEG)
    }

    private suspend fun testImageFormat(extension: String, expectedFormat: Bitmap.CompressFormat) {
        // Given
        val inputStream = mockk<InputStream>(relaxed = true)
        val formatSlot = slot<Bitmap.CompressFormat>()

        every { context.contentResolver.openInputStream(mockUri) } returns inputStream
        every { mockFile.extension } returns extension
        every { Uri.fromFile(mockFile) } returns mockUri

        every { BitmapFactory.decodeStream(any(), any(), any<BitmapFactory.Options>()) } returns mockBitmap
        every { mockBitmap.width } returns 1920
        every { mockBitmap.height } returns 1080
        every { mockBitmap.compress(capture(formatSlot), any(), any()) } returns true
        every { mockBitmap.recycle() } just Runs

        every {
            Bitmap.createBitmap(any(), any(), any(), any(), any(), any<android.graphics.Matrix>(), any())
        } returns mockBitmap

        mockkConstructor(FileOutputStream::class)
        every { anyConstructed<FileOutputStream>().use(any<(FileOutputStream) -> Unit>()) } answers {
            Unit
        }

        // When
        imageProcessor.processImage(
            inputUri = mockUri,
            outputFile = mockFile,
            squeezeRatio = SqueezeRatio.RATIO_1_33
        )

        // Then
        assertThat(formatSlot.captured).isEqualTo(expectedFormat)
    }

    @Test
    fun `processImage handles processing exceptions gracefully`() = runTest {
        // Given
        every { context.contentResolver.openInputStream(mockUri) } throws Exception("Test exception")

        // When
        val result = imageProcessor.processImage(
            inputUri = mockUri,
            outputFile = mockFile,
            squeezeRatio = SqueezeRatio.RATIO_1_33
        )

        // Then
        assertThat(result).isInstanceOf(ProcessingResult.Error::class.java)
        val errorResult = result as ProcessingResult.Error
        assertThat(errorResult.message).contains("Processing failed")
    }
}