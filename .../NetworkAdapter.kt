package com.venice.wifiaudit

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

class NetworkAdapter(private val onClick: (WifiNetwork) -> Unit) :
    ListAdapter<WifiNetwork, NetworkAdapter.VH>(DIFF) {

    var savedSsids: Set<String> = emptySet()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_network, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    inner class VH(v: View) : RecyclerView.ViewHolder(v) {
        private val ssid: TextView = v.findViewById(R.id.ssid)
        private val bssid: TextView = v.findViewById(R.id.bssid)
        private val badge: TextView = v.findViewById(R.id.badge)
        private val meta: TextView = v.findViewById(R.id.meta)
        private val bar: ProgressBar = v.findViewById(R.id.signal)

        fun bind(n: WifiNetwork) {
            val ctx = itemView.context
            ssid.text = if (savedSsids.contains(n.ssid)) "★ ${n.ssid}" else n.ssid
            bssid.text = n.bssid
            meta.text = "${n.band} · ch ${n.channel} · ${n.signalPercent}%${if (n.hasWps) " · WPS" else ""}"
            badge.text = "${n.security.label} / ${n.riskLabel}"

            val color = when (n.risk) {
                Risk.CRITICAL -> R.color.critical
                Risk.HIGH -> R.color.high
                Risk.MEDIUM -> R.color.medium
                Risk.LOW -> R.color.low
                Risk.SAFE -> R.color.safe
            }
            badge.setTextColor(ContextCompat.getColor(ctx, color))
            bar.progress = n.signalPercent
            bar.progressTintList = ContextCompat.getColorStateList(ctx, color)
            itemView.setOnClickListener { onClick(n) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<WifiNetwork>() {
            override fun areItemsTheSame(a: WifiNetwork, b: WifiNetwork) = a.bssid == b.bssid
            override fun areContentsTheSame(a: WifiNetwork, b: WifiNetwork) = a == b
        }
    }
    }
