package com.android.settings.systemvitals


import android.content.Context
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.os.StatFs
import android.os.storage.StorageManager
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.android.settings.R
import java.io.File
import java.text.DecimalFormat
import java.util.concurrent.Executors
import com.android.settings.systemvitals.models.*

class StorageFragment : Fragment() {



    private var internalViews: StorageViews? = null
    private var externalViews: StorageViews? = null

    private val uiHandler = Handler(Looper.getMainLooper())
    private val ioExecutor = Executors.newSingleThreadExecutor()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_storage, container, false).also { root ->
        internalViews = bindViews(
            root,
            R.id.storage_internal_used,
            R.id.storage_internal_free,
            R.id.storage_internal_total,
            R.id.storage_internal_progress
        )
        externalViews = bindViews(
            root,
            R.id.storage_external_used,
            R.id.storage_external_free,
            R.id.storage_external_total,
            R.id.storage_external_progress
        )
        refreshData()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        internalViews = null
        externalViews = null
        ioExecutor.shutdownNow()
    }

    private fun bindViews(
        root: View,
        usedRes: Int,
        freeRes: Int,
        totalRes: Int,
        progressRes: Int
    ) = StorageViews(
        used = root.findViewById(usedRes),
        free = root.findViewById(freeRes),
        total = root.findViewById(totalRes),
        progress = root.findViewById(progressRes)
    )

    fun refreshData() {
        ioExecutor.execute {
            val internal = measureVolume(Environment.getDataDirectory())
            val external = locateExternalVolume()
            uiHandler.post {
                render(internalViews, internal)
                render(externalViews, external)
            }
        }
    }

    private fun render(views: StorageViews?, stats: StorageStats?) {
        if (views == null) return

        if (stats == null) {
            views.total.text = getString(R.string.storage_none)
            views.free.text = getString(R.string.storage_na)
            views.used.text = getString(R.string.storage_na)
            views.progress.progress = 0
            return
        }

        views.total.text = formatBytes(stats.total)
        views.free.text = formatBytes(stats.free)
        views.used.text = formatBytes(stats.used)
        views.progress.progress = stats.usedPercent
    }

    private fun measureVolume(dir: File): StorageStats {
        val stat = StatFs(dir.path)
        val blockSize = stat.blockSizeLong
        return StorageStats(
            total = stat.blockCountLong * blockSize,
            free = stat.availableBlocksLong * blockSize
        )
    }

    /**
     * Resolves a removable/mounted external volume. Tries the StorageManager
     * API first, then falls back to probing common SD card mount points.
     */
    private fun locateExternalVolume(): StorageStats? {
        findViaStorageManager()?.let { return it }
        return findViaMountPointProbe()
    }

    private fun findViaStorageManager(): StorageStats? {
        val manager = requireContext()
            .getSystemService(Context.STORAGE_SERVICE) as? StorageManager
            ?: return null

        return try {
            val volumes = manager.javaClass
                .getMethod("getVolumes")
                .invoke(manager) as? List<*>
                ?: return null

            volumes.filterNotNull().firstNotNullOfOrNull { volume ->
                val removable = volume.javaClass
                    .getMethod("isRemovable")
                    .invoke(volume) as Boolean
                val state = volume.javaClass
                    .getMethod("getState")
                    .invoke(volume) as String
                val path = volume.javaClass
                    .getMethod("getPath")
                    .invoke(volume) as? File

                if (removable && state == "mounted" && path != null) {
                    runCatching { measureVolume(path) }
                        .onSuccess { Log.d(TAG, "External storage at: ${path.path}") }
                        .onFailure { Log.e(TAG, "Error reading ${path.path}: ${it.message}") }
                        .getOrNull()
                } else {
                    null
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "StorageManager reflection failed: ${e.message}")
            null
        }
    }

    private fun findViaMountPointProbe(): StorageStats? {
        val internalTotal = measureVolume(Environment.getDataDirectory()).total

        return CANDIDATE_MOUNT_POINTS
            .asSequence()
            .map(::File)
            .filter { it.exists() && it.canRead() }
            .firstNotNullOfOrNull { dir ->
                runCatching {
                    val stat = StatFs(dir.path)
                    val total = stat.blockCountLong * stat.blockSizeLong
                    // Ignore paths that resolve to internal storage (allow 5% margin)
                    if (Math.abs(total - internalTotal) <= internalTotal * 0.05) {
                        return@runCatching null
                    }
                    StorageStats(
                        total = total,
                        free = stat.availableBlocksLong * stat.blockSizeLong
                    ).also { Log.d(TAG, "External storage at: ${dir.path}") }
                }.onFailure {
                    Log.e(TAG, "Failed to check ${dir.path}: ${it.message}")
                }.getOrNull()
            }
    }

    private fun formatBytes(bytes: Long): String {
        val df = DecimalFormat("#.##")
        return when {
            bytes >= GIB -> df.format(bytes / GIB) + " GB"
            bytes >= MIB -> df.format(bytes / MIB) + " MB"
            else -> df.format(bytes / KIB) + " KB"
        }
    }

    companion object {
        private const val TAG = "StorageFragment"
        private const val KIB = 1024.0
        private const val MIB = KIB * 1024
        private const val GIB = MIB * 1024

        private val CANDIDATE_MOUNT_POINTS = arrayOf(
            "/storage/sdcard1",
            "/storage/extSdCard",
            "/mnt/extSdCard",
            "/mnt/external_sd",
            "/storage/external_SD",
            "/mnt/sdcard/external_sd"
        )
    }
}