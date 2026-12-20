package com.example.alphavpn

import android.content.pm.ApplicationInfo
import android.os.Bundle
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

data class AppItem(val label: String, val packageName: String, var checked: Boolean)

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private val appList = mutableListOf<AppItem>()
    private lateinit var selectedPackages: MutableSet<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        title = "Alpha - 自动开启 Clash"

        selectedPackages = PrefsHelper.getTargetPackages(this).toMutableSet()

        recyclerView = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
        }
        setContentView(recyclerView)

        loadInstalledApps()
    }

    private fun loadInstalledApps() {
        val pm = packageManager
        val installed = pm.getInstalledApplications(0)
            .filter { (it.flags and ApplicationInfo.FLAG_SYSTEM) == 0 }
            .sortedBy { it.loadLabel(pm).toString().lowercase() }

        appList.clear()
        for (info in installed) {
            appList.add(
                AppItem(
                    label = info.loadLabel(pm).toString(),
                    packageName = info.packageName,
                    checked = selectedPackages.contains(info.packageName)
                )
            )
        }

        recyclerView.adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
                val container = LinearLayout(parent.context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    setPadding(32, 24, 32, 24)
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                }
                val textLayout = LinearLayout(parent.context).apply {
                    orientation = LinearLayout.VERTICAL
                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                }
                val tvName = TextView(parent.context).apply {
                    textSize = 16f
                    id = android.R.id.text1
                }
                val tvPkg = TextView(parent.context).apply {
                    textSize = 12f
                    alpha = 0.7f
                    id = android.R.id.text2
                }
                textLayout.addView(tvName)
                textLayout.addView(tvPkg)

                val checkBox = CheckBox(parent.context).apply { id = android.R.id.checkbox }
                container.addView(textLayout)
                container.addView(checkBox)
                return object : RecyclerView.ViewHolder(container) {}
            }

            override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                val item = appList[position]
                val tvName = holder.itemView.findViewById<TextView>(android.R.id.text1)
                val tvPkg = holder.itemView.findViewById<TextView>(android.R.id.text2)
                val cb = holder.itemView.findViewById<CheckBox>(android.R.id.checkbox)

                tvName.text = item.label
                tvPkg.text = item.packageName
                cb.setOnCheckedChangeListener(null)
                cb.isChecked = item.checked

                cb.setOnCheckedChangeListener { _, isChecked ->
                    item.checked = isChecked
                    if (isChecked) selectedPackages.add(item.packageName)
                    else selectedPackages.remove(item.packageName)
                    PrefsHelper.setTargetPackages(this@MainActivity, selectedPackages)
                }

                holder.itemView.setOnClickListener { cb.toggle() }
            }

            override fun getItemCount(): Int = appList.size
        }

        if (appList.isEmpty()) {
            Toast.makeText(this, "未读取到用户应用，请检查权限", Toast.LENGTH_SHORT).show()
        }
    }
}
