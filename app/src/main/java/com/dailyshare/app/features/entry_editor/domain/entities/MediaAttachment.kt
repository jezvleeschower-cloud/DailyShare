package com.dailyshare.app.features.entry_editor.domain.entities

import com.dailyshare.app.core.hardware.gps.domain.model.LocationModel

data class MediaAttachment(
    val kind: MediaKind,
    val localUri: String,
    val durationSeconds: Int? = null,
    val waveformData: List<Float> = emptyList(),
    val location: LocationModel? = null,
)
