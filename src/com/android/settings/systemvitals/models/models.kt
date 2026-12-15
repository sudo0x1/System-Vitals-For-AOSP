package com.android.settings.systemvitals.models

import android.widget.ProgressBar
import android.widget.TextView

data class ProcessEntry(
    var processName: String = "",
    var pid: Int = 0,
    var memoryKb: Int = 0,
)

data class Metrics(
    val cpuPercent: Float,
    val memoryPercent: Float,
    val usedMemBytes: Long,
    val totalMemBytes: Long,
    val batteryPercent: Int,
    val temperatureC: Float
)

data class ResourceViews(
    val cpuText: TextView,
    val memoryText: TextView,
    val batteryText: TextView,
    val temperatureText: TextView,
    val cpuProgress: ProgressBar,
    val memoryProgress: ProgressBar,
    val batteryProgress: ProgressBar
)

data class StorageStats(val total: Long, val free: Long) {
    val used: Long
        get() = total - free

    val usedPercent: Int
        get() = if (total > 0) ((used * 100) / total).toInt() else 0
}

data class StorageViews(
    val used: TextView,
    val free: TextView,
    val total: TextView,
    val progress: ProgressBar
)
