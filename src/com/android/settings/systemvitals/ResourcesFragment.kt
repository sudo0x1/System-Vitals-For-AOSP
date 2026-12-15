package com.android.settings.systemvitals

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.android.settings.R
import java.io.BufferedReader
import java.io.File
import java.io.FileReader
import java.util.concurrent.Executors
import com.android.settings.systemvitals.models.*

class ResourcesFragment : Fragment() {

    private var views: ResourceViews? = null
    private var activityManager: ActivityManager? = null

    private val uiHandler = Handler(Looper.getMainLooper())
    private val ioExecutor = Executors.newSingleThreadExecutor()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_resources, container, false).also { root ->
        views = ResourceViews(
            cpuText = root.findViewById(R.id.cpu_usage_text),
            memoryText = root.findViewById(R.id.memory_usage_text),
            batteryText = root.findViewById(R.id.battery_level_text),
            temperatureText = root.findViewById(R.id.temperature_text),
            cpuProgress = root.findViewById(R.id.cpu_progress_bar),
            memoryProgress = root.findViewById(R.id.memory_progress_bar),
            batteryProgress = root.findViewById(R.id.battery_progress_bar)
        )
        activityManager = requireActivity()
            .getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        refreshData()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        views = null
        ioExecutor.shutdownNow()
    }

    fun refreshData() {
        val context = context ?: return
        val manager = activityManager ?: return

        // Battery is readable synchronously via a sticky broadcast
        val battery = readBattery(context)

        ioExecutor.execute {
            val metrics = Metrics(
                cpuPercent = readCpuPercent(),
                memoryPercent = 0f, // filled below
                usedMemBytes = 0L,
                totalMemBytes = 0L,
                batteryPercent = battery.first,
                temperatureC = battery.second
            ).let { base ->
                val (used, total) = readMemory(manager)
                val memPercent = if (total > 0) used.toFloat() / total * 100f else 0f
                base.copy(
                    memoryPercent = memPercent,
                    usedMemBytes = used,
                    totalMemBytes = total
                )
            }
            uiHandler.post { render(metrics) }
        }
    }

    private fun render(metrics: Metrics) {
        val v = views ?: return

        v.cpuText.text = String.format("%.1f%%", metrics.cpuPercent)
        v.cpuProgress.progress = metrics.cpuPercent.toInt().coerceIn(0, 100)

        v.memoryText.text = String.format(
            "%.1f%% (%.1f GB / %.1f GB)",
            metrics.memoryPercent,
            metrics.usedMemBytes / GIB,
            metrics.totalMemBytes / GIB
        )
        v.memoryProgress.progress = metrics.memoryPercent.toInt().coerceIn(0, 100)

        v.batteryText.text = String.format("%d%%", metrics.batteryPercent)
        v.batteryProgress.progress = metrics.batteryPercent.coerceIn(0, 100)

        v.temperatureText.text = String.format("%.1f°C", metrics.temperatureC)
    }

    private fun readMemory(manager: ActivityManager): Pair<Long, Long> {
        val info = ActivityManager.MemoryInfo()
        manager.getMemoryInfo(info)
        val used = info.totalMem - info.availMem
        return used to info.totalMem
    }

    private fun readBattery(context: Context): Pair<Int, Float> {
        val intent: Intent? = context.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )
        intent ?: return 0 to 0f

        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val percent = if (scale > 0) (level / scale.toFloat() * 100).toInt() else 0

        val tempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1)
        val temperature = if (tempTenths >= 0) tempTenths / 10.0f else 0f

        return percent to temperature
    }

    private fun readCpuPercent(): Float =
        readFromLoadAvg() ?: readFromUptime() ?: FALLBACK_CPU_PERCENT

    private fun readFromLoadAvg(): Float? = readLine(File("/proc/loadavg"))?.let { line ->
        val load = line.split(WHITESPACE).firstOrNull()?.toFloatOrNull() ?: return null
        (load * 100f).coerceIn(0f, 100f)
    }

    private fun readFromUptime(): Float? = readLine(File("/proc/uptime"))?.let { line ->
        val parts = line.split(WHITESPACE)
        if (parts.size < 2) return null

        val uptime = parts[0].toFloatOrNull() ?: return null
        val idle = parts[1].toFloatOrNull() ?: return null
        if (uptime <= 0f) return null

        ((uptime - idle) / uptime * 100f).coerceIn(0f, 100f)
    }

    private fun readLine(file: File): String? =
        runCatching { BufferedReader(FileReader(file)).use { it.readLine() } }.getOrNull()

    companion object {
        private const val WHITESPACE = "\\s+"
        private const val FALLBACK_CPU_PERCENT = 15f
        private const val GIB = 1024.0 * 1024.0 * 1024.0
    }
}