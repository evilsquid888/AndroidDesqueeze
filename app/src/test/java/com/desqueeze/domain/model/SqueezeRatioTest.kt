package com.desqueeze.domain.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class SqueezeRatioTest {

    @Test
    fun `detectFromLensModel returns correct ratio for Sirui lenses`() {
        val testCases = mapOf(
            "Sirui 50mm F1.8 Anamorphic" to SqueezeRatio.RATIO_1_33,
            "sirui 35mm" to SqueezeRatio.RATIO_1_33,
            "SIRUI 24MM" to SqueezeRatio.RATIO_1_33,
            "Sirui 75mm Anamorphic Lens" to SqueezeRatio.RATIO_1_33
        )

        testCases.forEach { (lensModel, expectedRatio) ->
            val result = SqueezeRatio.detectFromLensModel(lensModel)
            assertThat(result).isEqualTo(expectedRatio)
        }
    }

    @Test
    fun `detectFromLensModel returns correct ratio for Moondog Labs lenses`() {
        val testCases = mapOf(
            "Moondog Labs 1.33X Anamorphic" to SqueezeRatio.RATIO_1_33,
            "moondog 1.55x" to SqueezeRatio.RATIO_1_5,
            "Moondog 1.33x Lens" to SqueezeRatio.RATIO_1_33
        )

        testCases.forEach { (lensModel, expectedRatio) ->
            val result = SqueezeRatio.detectFromLensModel(lensModel)
            assertThat(result).isEqualTo(expectedRatio)
        }
    }

    @Test
    fun `detectFromLensModel returns correct ratio for SLR Magic lenses`() {
        val testCases = mapOf(
            "SLR Magic 2x Anamorphot" to SqueezeRatio.RATIO_2_0,
            "slr magic 1.33x" to SqueezeRatio.RATIO_1_33,
            "SLR Magic Anamorphic 2X" to SqueezeRatio.RATIO_2_0
        )

        testCases.forEach { (lensModel, expectedRatio) ->
            val result = SqueezeRatio.detectFromLensModel(lensModel)
            assertThat(result).isEqualTo(expectedRatio)
        }
    }

    @Test
    fun `detectFromLensModel returns correct ratio for generic anamorphic lenses`() {
        val testCases = mapOf(
            "Generic Anamorphic 2x" to SqueezeRatio.RATIO_2_0,
            "anamorphic 1.8x adapter" to SqueezeRatio.RATIO_1_8,
            "1.5x Anamorphic" to SqueezeRatio.RATIO_1_5,
            "Anamorphic Lens 1.33x" to SqueezeRatio.RATIO_1_33
        )

        testCases.forEach { (lensModel, expectedRatio) ->
            val result = SqueezeRatio.detectFromLensModel(lensModel)
            assertThat(result).isEqualTo(expectedRatio)
        }
    }

    @Test
    fun `detectFromLensModel returns default ratio for generic anamorphic without specific ratio`() {
        val testCases = listOf(
            "Anamorphic Lens",
            "anamorphot",
            "Unknown Anamorphic"
        )

        testCases.forEach { lensModel ->
            val result = SqueezeRatio.detectFromLensModel(lensModel)
            assertThat(result).isEqualTo(SqueezeRatio.RATIO_1_33)
        }
    }

    @Test
    fun `detectFromLensModel returns null for non-anamorphic lenses`() {
        val testCases = listOf(
            "Canon EF 50mm f/1.8",
            "Nikon 35mm",
            "Sony FE 24-70mm",
            null
        )

        testCases.forEach { lensModel ->
            val result = SqueezeRatio.detectFromLensModel(lensModel)
            assertThat(result).isNull()
        }
    }

    @Test
    fun `detectFromLensModel is case insensitive`() {
        val testCases = mapOf(
            "SIRUI 50MM" to SqueezeRatio.RATIO_1_33,
            "SiRuI 50Mm" to SqueezeRatio.RATIO_1_33,
            "MOONDOG 1.33X" to SqueezeRatio.RATIO_1_33,
            "MoOnDoG 1.33x" to SqueezeRatio.RATIO_1_33
        )

        testCases.forEach { (lensModel, expectedRatio) ->
            val result = SqueezeRatio.detectFromLensModel(lensModel)
            assertThat(result).isEqualTo(expectedRatio)
        }
    }

    @Test
    fun `fromValue returns correct ratio for known values`() {
        assertThat(SqueezeRatio.fromValue(1.33f)).isEqualTo(SqueezeRatio.RATIO_1_33)
        assertThat(SqueezeRatio.fromValue(1.5f)).isEqualTo(SqueezeRatio.RATIO_1_5)
        assertThat(SqueezeRatio.fromValue(1.8f)).isEqualTo(SqueezeRatio.RATIO_1_8)
        assertThat(SqueezeRatio.fromValue(2.0f)).isEqualTo(SqueezeRatio.RATIO_2_0)
    }

    @Test
    fun `fromValue returns CUSTOM for unknown values`() {
        assertThat(SqueezeRatio.fromValue(1.65f)).isEqualTo(SqueezeRatio.CUSTOM)
        assertThat(SqueezeRatio.fromValue(2.5f)).isEqualTo(SqueezeRatio.CUSTOM)
        assertThat(SqueezeRatio.fromValue(1.1f)).isEqualTo(SqueezeRatio.CUSTOM)
    }

    @Test
    fun `all ratios have correct display names and descriptions`() {
        assertThat(SqueezeRatio.RATIO_1_33.displayName).isEqualTo("1.33x")
        assertThat(SqueezeRatio.RATIO_1_33.description).isEqualTo("4:3 → 16:9")

        assertThat(SqueezeRatio.RATIO_1_5.displayName).isEqualTo("1.5x")
        assertThat(SqueezeRatio.RATIO_1_5.description).isEqualTo("3:2 → 2.35:1")

        assertThat(SqueezeRatio.RATIO_1_8.displayName).isEqualTo("1.8x")
        assertThat(SqueezeRatio.RATIO_1_8.description).isEqualTo("16:9 → 2.8:1")

        assertThat(SqueezeRatio.RATIO_2_0.displayName).isEqualTo("2.0x")
        assertThat(SqueezeRatio.RATIO_2_0.description).isEqualTo("1:1 → 2:1")

        assertThat(SqueezeRatio.CUSTOM.displayName).isEqualTo("Custom")
        assertThat(SqueezeRatio.CUSTOM.description).isEqualTo("User defined")
    }
}