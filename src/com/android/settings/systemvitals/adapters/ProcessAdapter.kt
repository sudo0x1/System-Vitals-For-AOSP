package com.android.settings.systemvitals.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import android.widget.ProgressBar
import com.android.settings.R
import com.android.settings.systemvitals.models.ProcessEntry



class ProcessAdapter : RecyclerView.Adapter<ProcessAdapter.ProcessViewHolder>() {

    private val items = mutableListOf<ProcessEntry>()
    private var totalMemKb: Int = 1

    fun submitList(list: List<ProcessEntry>, totalMemKb: Int) {
        items.clear()
        items.addAll(list)
        this.totalMemKb = totalMemKb.coerceAtLeast(1)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProcessViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.process_item, parent, false)
        return ProcessViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProcessViewHolder, position: Int) {
        holder.bind(items[position], totalMemKb)
    }

    override fun getItemCount(): Int = items.size

    inner class ProcessViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val name: TextView = itemView.findViewById(R.id.process_name)
        private val memory: TextView = itemView.findViewById(R.id.process_memory)
        private val memoryBar: ProgressBar = itemView.findViewById(R.id.process_memory_bar)
        private val pid: TextView = itemView.findViewById(R.id.process_pid)

        fun bind(item: ProcessEntry, totalMemKb: Int) {
            name.text = item.processName
            memory.text = String.format("%.1f MB", item.memoryKb / 1024.0f)
            memoryBar.progress =
                ((item.memoryKb * 100f) / totalMemKb).toInt().coerceIn(0, 100)
            pid.text = itemView.context.getString(R.string.process_pid_format, item.pid)
        }
    }
}


