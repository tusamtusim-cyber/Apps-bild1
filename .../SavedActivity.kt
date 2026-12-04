package com.venice.wifiaudit

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class SavedActivity : AppCompatActivity() {

    private lateinit var adapter: Adapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_saved)

        val inSsid = findViewById<EditText>(R.id.inSsid)
        val inPw = findViewById<EditText>(R.id.inPw)
        val inAdmin = findViewById<EditText>(R.id.inAdmin)

        adapter = Adapter()
        findViewById<RecyclerView>(R.id.list).apply {
            layoutManager = LinearLayoutManager(this@SavedActivity)
            adapter = this@SavedActivity.adapter
        }

        findViewById<Button>(R.id.btnAdd).setOnClickListener {
            val s = inSsid.text.toString().trim()
            if (s.isEmpty()) {
                Toast.makeText(this, "WiFi নাম দিন", Toast.LENGTH_SHORT).show(); return@setOnClickListener
            }
            SavedStore.save(this, Saved(s, inPw.text.toString(), inAdmin.text.toString()))
            inSsid.setText(""); inPw.setText(""); inAdmin.setText("")
            adapter.reload()
        }
    }

    override fun onResume() {
        super.onResume()
        adapter.reload()
    }

    private fun copy(label: String, v: String) {
        (getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager)
            .setPrimaryClip(ClipData.newPlainText(label, v))
        Toast.makeText(this, "$label কপি হয়েছে", Toast.LENGTH_SHORT).show()
    }

    inner class Adapter : RecyclerView.Adapter<Adapter.VH>() {

        private var items: List<Saved> = emptyList()

        fun reload() {
            items = SavedStore.all(this@SavedActivity)
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val v = LayoutInflater.from(parent.context).inflate(R.layout.item_saved, parent, false)
            return VH(v)
        }

        override fun getItemCount() = items.size

        override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(items[position])

        inner class VH(v: View) : RecyclerView.ViewHolder(v) {
            private val tSsid: TextView = v.findViewById(R.id.tSsid)
            private val tPw: TextView = v.findViewById(R.id.tPw)
            private val tAdmin: TextView = v.findViewById(R.id.tAdmin)

            fun bind(s: Saved) {
                tSsid.text = s.ssid
                tPw.text = "পাসওয়ার্ড: ${s.password.ifBlank { "-" }}"
                tAdmin.text = "অ্যাডমিন: ${s.admin.ifBlank { "-" }}"
                itemView.findViewById<Button>(R.id.cSsid).setOnClickListener { copy("নাম", s.ssid) }
                itemView.findViewById<Button>(R.id.cPw).setOnClickListener { copy("পাসওয়ার্ড", s.password) }
                itemView.findViewById<Button>(R.id.cAdmin).setOnClickListener { copy("অ্যাডমিন", s.admin) }
                itemView.findViewById<Button>(R.id.cDel).setOnClickListener {
                    SavedStore.remove(this@SavedActivity, s.ssid)
                    reload()
                }
            }
        }
    }
}
