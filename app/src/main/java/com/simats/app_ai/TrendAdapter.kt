package com.simats.app_ai

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.simats.app_ai.models.TrendItem

class TrendAdapter(private val items: List<TrendItem>) : RecyclerView.Adapter<TrendAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvPercent: TextView = view.findViewById(R.id.tv_percent)
        val viewBar: View = view.findViewById(R.id.view_bar)
        val tvMonth: TextView = view.findViewById(R.id.tv_month)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_performance_trend, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.tvPercent.text = "${item.percent.toInt()}%"
        
        // Month name mapping
        val monthNames = listOf("", "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        holder.tvMonth.text = if (item.month in 1..12) monthNames[item.month] else "M${item.month}"

        // Adjust bar height proportionally (max height 150dp assumed)
        val params = holder.viewBar.layoutParams
        val maxHeightPx = 150 * holder.itemView.context.resources.displayMetrics.density
        params.height = ((item.percent / 100.0) * maxHeightPx).toInt().coerceAtLeast(10)
        holder.viewBar.layoutParams = params
    }

    override fun getItemCount() = items.size
}
