package com.desqueeze.ui.screens.home

import android.app.Application
import android.content.ContentResolver
import android.database.Cursor
import android.net.Uri
import android.provider.MediaStore
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private lateinit var application: Application
    private lateinit var contentResolver: ContentResolver
    private lateinit var viewModel: HomeViewModel
    private lateinit var testDispatcher: StandardTestDispatcher

    @Before
    fun setup() {
        testDispatcher = StandardTestDispatcher()
        Dispatchers.setMain(testDispatcher)

        application = mockk(relaxed = true)
        contentResolver = mockk(relaxed = true)

        every { application.contentResolver } returns contentResolver

        viewModel = HomeViewModel(application)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is empty media list and not loading`() = runTest {
        // Then
        assertThat(viewModel.mediaItems.value).isEmpty()
        assertThat(viewModel.isLoading.value).isFalse()
    }

    @Test
    fun `loadMedia sets loading state correctly`() = runTest {
        // Given
        val cursor = mockk<Cursor>(relaxed = true)
        every { cursor.moveToNext() } returns false
        every { contentResolver.query(any(), any(), any(), any(), any()) } returns cursor

        // When
        viewModel.isLoading.test {
            assertThat(awaitItem()).isFalse() // Initial state

            viewModel.loadMedia()
            advanceUntilIdle()

            assertThat(expectMostRecentItem()).isFalse() // After loading
        }
    }

    @Test
    fun `loadMedia loads images from MediaStore`() = runTest {
        // Given
        val imageCursor = createMockCursor(
            hasData = true,
            id = 1L,
            displayName = "test_image.jpg",
            size = 1024L,
            dateAdded = 1234567890L,
            width = 1920,
            height = 1080
        )

        val videoCursor = createMockCursor(hasData = false)

        every {
            contentResolver.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                any(),
                any(),
                any(),
                any()
            )
        } returns imageCursor

        every {
            contentResolver.query(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                any(),
                any(),
                any(),
                any()
            )
        } returns videoCursor

        // When
        viewModel.loadMedia()
        advanceUntilIdle()

        // Then
        val mediaItems = viewModel.mediaItems.value
        assertThat(mediaItems).hasSize(1)
        assertThat(mediaItems[0].name).isEqualTo("test_image.jpg")
        assertThat(mediaItems[0].width).isEqualTo(1920)
        assertThat(mediaItems[0].height).isEqualTo(1080)
    }

    @Test
    fun `loadMedia loads videos from MediaStore`() = runTest {
        // Given
        val imageCursor = createMockCursor(hasData = false)

        val videoCursor = createMockCursor(
            hasData = true,
            id = 2L,
            displayName = "test_video.mp4",
            size = 2048L,
            dateAdded = 1234567890L,
            width = 3840,
            height = 2160
        )

        every {
            contentResolver.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                any(),
                any(),
                any(),
                any()
            )
        } returns imageCursor

        every {
            contentResolver.query(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                any(),
                any(),
                any(),
                any()
            )
        } returns videoCursor

        // When
        viewModel.loadMedia()
        advanceUntilIdle()

        // Then
        val mediaItems = viewModel.mediaItems.value
        assertThat(mediaItems).hasSize(1)
        assertThat(mediaItems[0].name).isEqualTo("test_video.mp4")
        assertThat(mediaItems[0].width).isEqualTo(3840)
        assertThat(mediaItems[0].height).isEqualTo(2160)
    }

    @Test
    fun `loadMedia sorts media by date descending`() = runTest {
        // Given
        val imageCursor = createMockCursorWithMultipleItems(
            listOf(
                MediaItem(1L, "old_image.jpg", 1000000000L),
                MediaItem(2L, "new_image.jpg", 2000000000L)
            )
        )

        val videoCursor = createMockCursorWithMultipleItems(
            listOf(
                MediaItem(3L, "middle_video.mp4", 1500000000L)
            )
        )

        every {
            contentResolver.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                any(),
                any(),
                any(),
                any()
            )
        } returns imageCursor

        every {
            contentResolver.query(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                any(),
                any(),
                any(),
                any()
            )
        } returns videoCursor

        // When
        viewModel.loadMedia()
        advanceUntilIdle()

        // Then
        val mediaItems = viewModel.mediaItems.value
        assertThat(mediaItems).hasSize(3)
        assertThat(mediaItems[0].name).isEqualTo("new_image.jpg")
        assertThat(mediaItems[1].name).isEqualTo("middle_video.mp4")
        assertThat(mediaItems[2].name).isEqualTo("old_image.jpg")
    }

    @Test
    fun `loadMedia handles null cursor gracefully`() = runTest {
        // Given
        every { contentResolver.query(any(), any(), any(), any(), any()) } returns null

        // When
        viewModel.loadMedia()
        advanceUntilIdle()

        // Then
        assertThat(viewModel.mediaItems.value).isEmpty()
        assertThat(viewModel.isLoading.value).isFalse()
    }

    // Helper functions
    private fun createMockCursor(
        hasData: Boolean,
        id: Long = 1L,
        displayName: String = "test.jpg",
        size: Long = 1024L,
        dateAdded: Long = 1234567890L,
        width: Int = 1920,
        height: Int = 1080
    ): Cursor {
        val cursor = mockk<Cursor>(relaxed = true)

        if (hasData) {
            var firstCall = true
            every { cursor.moveToNext() } answers {
                if (firstCall) {
                    firstCall = false
                    true
                } else {
                    false
                }
            }

            every { cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID) } returns 0
            every { cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID) } returns 0
            every { cursor.getLong(0) } returns id

            every { cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME) } returns 1
            every { cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME) } returns 1
            every { cursor.getString(1) } returns displayName

            every { cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE) } returns 2
            every { cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE) } returns 2
            every { cursor.getLong(2) } returns size

            every { cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED) } returns 3
            every { cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED) } returns 3
            every { cursor.getLong(3) } returns dateAdded

            every { cursor.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH) } returns 4
            every { cursor.getColumnIndexOrThrow(MediaStore.Video.Media.WIDTH) } returns 4
            every { cursor.getInt(4) } returns width

            every { cursor.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT) } returns 5
            every { cursor.getColumnIndexOrThrow(MediaStore.Video.Media.HEIGHT) } returns 5
            every { cursor.getInt(5) } returns height
        } else {
            every { cursor.moveToNext() } returns false
        }

        return cursor
    }

    private fun createMockCursorWithMultipleItems(items: List<MediaItem>): Cursor {
        val cursor = mockk<Cursor>(relaxed = true)

        var currentIndex = -1
        every { cursor.moveToNext() } answers {
            currentIndex++
            currentIndex < items.size
        }

        every { cursor.getColumnIndexOrThrow(any<String>()) } answers {
            when (arg<String>(0)) {
                MediaStore.Images.Media._ID, MediaStore.Video.Media._ID -> 0
                MediaStore.Images.Media.DISPLAY_NAME, MediaStore.Video.Media.DISPLAY_NAME -> 1
                MediaStore.Images.Media.SIZE, MediaStore.Video.Media.SIZE -> 2
                MediaStore.Images.Media.DATE_ADDED, MediaStore.Video.Media.DATE_ADDED -> 3
                MediaStore.Images.Media.WIDTH, MediaStore.Video.Media.WIDTH -> 4
                MediaStore.Images.Media.HEIGHT, MediaStore.Video.Media.HEIGHT -> 5
                else -> -1
            }
        }

        every { cursor.getLong(0) } answers { items[currentIndex].id }
        every { cursor.getString(1) } answers { items[currentIndex].name }
        every { cursor.getLong(2) } returns 1024L
        every { cursor.getLong(3) } answers { items[currentIndex].dateAdded }
        every { cursor.getInt(4) } returns 1920
        every { cursor.getInt(5) } returns 1080

        return cursor
    }

    private data class MediaItem(
        val id: Long,
        val name: String,
        val dateAdded: Long
    )
}