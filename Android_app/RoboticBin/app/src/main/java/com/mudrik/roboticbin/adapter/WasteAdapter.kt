package com.mudrik.roboticbin.adapter

import android.annotation.SuppressLint
import android.graphics.Color
import android.icu.text.SimpleDateFormat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.mudrik.roboticbin.R
import com.mudrik.roboticbin.model.WasteData
import java.util.Locale

class WasteAdapter(
    private var dataList: List<WasteData>,
    private val onDeleteClick: (WasteData) -> Unit
) : RecyclerView.Adapter<WasteAdapter.WasteViewHolder>() {

    inner class WasteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val index = itemView.findViewById<TextView>(R.id.index)
        val metal = itemView.findViewById<TextView>(R.id.metalLevel)
        val nonMetal = itemView.findViewById<TextView>(R.id.nonmetalLevel)
        val timeText = itemView.findViewById<TextView>(R.id.textTimestamp)
        val btnDelete = itemView.findViewById<ImageButton>(R.id.btnDelete)
        val eachRow = itemView.findViewById<CardView>(R.id.myRow)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WasteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_waste_data, parent, false)
        return WasteViewHolder(view)
    }

    override fun onBindViewHolder(holder: WasteViewHolder, position: Int) {
        val pos = dataList.size - position - 1
        val item = dataList[pos]
        holder.index.text = (pos + 1).toString()
        holder.metal.text = "${item.levelMetal}%"
        holder.nonMetal.text = "${item.levelNonMetal}%"
        val formattedDate = formatDateTime(item.timestamp)
        holder.timeText.text = formattedDate

        holder.btnDelete.setOnClickListener {
            onDeleteClick(item)
        }
        val nonDelete = pos == (dataList.size - 1)
        if(nonDelete){
            holder.btnDelete.visibility = View.INVISIBLE
        }

        val lightBlue = Color.parseColor("#ADD8E6")

        if(pos % 2 == 0){
            holder.eachRow.setBackgroundColor(lightBlue)
        }
        else{
            holder.eachRow.setBackgroundColor(Color.CYAN)
        }


    }

    override fun getItemCount(): Int = dataList.size

    fun updateData(newData: List<WasteData>) {
        dataList = newData
        notifyDataSetChanged()
    }

    @SuppressLint("NewApi")
    fun formatDateTime(inputDate: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSSSS", Locale.getDefault())
            val outputFormat = SimpleDateFormat("dd MMM yyyy, h:mm a", Locale.getDefault())
            val date = inputFormat.parse(inputDate)
            outputFormat.format(date!!)
        } catch (e: Exception) {
            inputDate
        }
    }

}