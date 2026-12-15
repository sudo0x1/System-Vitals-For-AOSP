package com.android.settings.systemvitals

import android.app.ActivityManager
import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.settings.systemvitals.adapter.ProcessAdapter
import com.android.settings.systemvitals.models.ProcessEntry
import com.android.settings.R
import java.util.concurrent.Executors




class ProcessesFragment : Fragment() {

    private var recyclerView: RecyclerView? = null
    private var adapter: ProcessAdapter? = null
    private var activityManager: ActivityManager? = null

    private val uiHandler = Handler(Looper.getMainLooper())
    private val ioExecutor = Executors.newSingleThreadExecutor()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_processes, container, false).also { root ->
        recyclerView = root.findViewById<RecyclerView>(R.id.recycler_view).apply {
            layoutManager = LinearLayoutManager(requireContext())
        }
        activityManager = requireActivity()
            .getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        adapter = ProcessAdapter().also { recyclerView?.adapter = it }
        refreshData()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        recyclerView?.adapter = null
        recyclerView = null
        adapter = null
        uiHandler.removeCallbacksAndMessages(null)
        ioExecutor.shutdownNow()
    }

    fun refreshData() {
        val manager = activityManager ?: return
        ioExecutor.execute {
            val entries = collectProcessEntries(manager)
            val totalMemKb = readTotalMemKb(manager)
            uiHandler.post { adapter?.submitList(entries, totalMemKb) }
        }
    }

    private fun collectProcessEntries(manager: ActivityManager): List<ProcessEntry> {
        val running = manager.runningAppProcesses ?: return emptyList()

        return running.mapNotNull { process ->
            runCatching {
                val pids = intArrayOf(process.pid)
                val memoryInfos = manager.getProcessMemoryInfo(pids)
                memoryInfos?.firstOrNull()?.let { memInfo ->
                    ProcessEntry(
                        processName = process.processName,
                        pid = process.pid,
                        memoryKb = memInfo.totalPss
                    )
                }
            }.getOrNull()
        }.sortedByDescending { it.memoryKb }
    }

    /** Total device RAM in KB, used to scale each process's memory bar to 0–100%. */
    private fun readTotalMemKb(manager: ActivityManager): Int {
        val memInfo = ActivityManager.MemoryInfo()
        manager.getMemoryInfo(memInfo)
        return (memInfo.totalMem / 1024L).toInt().coerceAtLeast(1)
    }
}