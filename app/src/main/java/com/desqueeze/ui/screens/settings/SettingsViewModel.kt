package com.desqueeze.ui.screens.settings

import android.app.Application
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.desqueeze.domain.model.SqueezeRatio
import com.desqueeze.domain.processor.VideoProcessor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

private val Application.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@HiltViewModel
class SettingsViewModel @Inject constructor(
    application: Application
) : AndroidViewModel(application) {

    private val dataStore = application.dataStore

    // Preference keys
    companion object {
        private val DEFAULT_RATIO_KEY = stringPreferencesKey("default_ratio")
        private val VIDEO_QUALITY_KEY = stringPreferencesKey("video_quality")
        private val IMAGE_QUALITY_KEY = intPreferencesKey("image_quality")
        private val PRESERVE_ORIGINALS_KEY = booleanPreferencesKey("preserve_originals")
        private val AUTO_DETECT_RATIO_KEY = booleanPreferencesKey("auto_detect_ratio")
    }

    private val _defaultRatio = MutableStateFlow(SqueezeRatio.RATIO_1_33)
    val defaultRatio: StateFlow<SqueezeRatio> = _defaultRatio

    private val _videoQuality = MutableStateFlow(VideoProcessor.VideoQuality.HIGH)
    val videoQuality: StateFlow<VideoProcessor.VideoQuality> = _videoQuality

    private val _imageQuality = MutableStateFlow(95)
    val imageQuality: StateFlow<Int> = _imageQuality

    private val _preserveOriginals = MutableStateFlow(true)
    val preserveOriginals: StateFlow<Boolean> = _preserveOriginals

    private val _autoDetectRatio = MutableStateFlow(true)
    val autoDetectRatio: StateFlow<Boolean> = _autoDetectRatio

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            val preferences = dataStore.data.first()

            _defaultRatio.value = preferences[DEFAULT_RATIO_KEY]?.let { ratioName ->
                try {
                    SqueezeRatio.valueOf(ratioName)
                } catch (e: Exception) {
                    SqueezeRatio.RATIO_1_33
                }
            } ?: SqueezeRatio.RATIO_1_33

            _videoQuality.value = preferences[VIDEO_QUALITY_KEY]?.let { qualityName ->
                try {
                    VideoProcessor.VideoQuality.valueOf(qualityName)
                } catch (e: Exception) {
                    VideoProcessor.VideoQuality.HIGH
                }
            } ?: VideoProcessor.VideoQuality.HIGH

            _imageQuality.value = preferences[IMAGE_QUALITY_KEY] ?: 95
            _preserveOriginals.value = preferences[PRESERVE_ORIGINALS_KEY] ?: true
            _autoDetectRatio.value = preferences[AUTO_DETECT_RATIO_KEY] ?: true
        }
    }

    fun setDefaultRatio(ratio: SqueezeRatio) {
        _defaultRatio.value = ratio
        viewModelScope.launch {
            dataStore.edit { preferences ->
                preferences[DEFAULT_RATIO_KEY] = ratio.name
            }
        }
    }

    fun setVideoQuality(quality: VideoProcessor.VideoQuality) {
        _videoQuality.value = quality
        viewModelScope.launch {
            dataStore.edit { preferences ->
                preferences[VIDEO_QUALITY_KEY] = quality.name
            }
        }
    }

    fun setImageQuality(quality: Int) {
        _imageQuality.value = quality
        viewModelScope.launch {
            dataStore.edit { preferences ->
                preferences[IMAGE_QUALITY_KEY] = quality
            }
        }
    }

    fun setPreserveOriginals(preserve: Boolean) {
        _preserveOriginals.value = preserve
        viewModelScope.launch {
            dataStore.edit { preferences ->
                preferences[PRESERVE_ORIGINALS_KEY] = preserve
            }
        }
    }

    fun setAutoDetectRatio(autoDetect: Boolean) {
        _autoDetectRatio.value = autoDetect
        viewModelScope.launch {
            dataStore.edit { preferences ->
                preferences[AUTO_DETECT_RATIO_KEY] = autoDetect
            }
        }
    }
}