package com.mudrik.roboticbin.activity

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.mudrik.roboticbin.R
import com.mudrik.roboticbin.adapter.WasteAdapter
import com.mudrik.roboticbin.model.WasteData
import com.mudrik.roboticbin.api.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import android.app.DatePickerDialog
import android.graphics.Color
import android.icu.util.Calendar
import android.widget.Button



class HistoryActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: WasteAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)
        val btnDeleteAll = findViewById<Button>(R.id.btnDeleteAll)
        val btnDeleteByDate = findViewById<Button>(R.id.btnDeleteByDate)

        btnDeleteByDate.setBackgroundColor(Color.RED)
        btnDeleteAll.setBackgroundColor(Color.RED)

        btnDeleteAll.setOnClickListener {
            confirmDeleteAll()
        }

        btnDeleteByDate.setOnClickListener {
            showDatePicker()
        }

        recyclerView = findViewById(R.id.recyclerViewData)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = WasteAdapter(listOf()) { cryData ->
            deleteCryData(cryData)
        }
        recyclerView.adapter = adapter

        fetchCryData()
    }

    private fun fetchCryData() {
        RetrofitClient.getInstance(this).getAll().enqueue(object : Callback<List<WasteData>> {
            override fun onResponse(call: Call<List<WasteData>>, response: Response<List<WasteData>>) {
                if (response.isSuccessful) {
                    adapter.updateData(response.body() ?: listOf())
                }
            }

            override fun onFailure(call: Call<List<WasteData>>, t: Throwable) {
                Toast.makeText(this@HistoryActivity, "Failed to fetch data", Toast.LENGTH_SHORT).show()
            }
        })
    }
    private fun deleteCryData(item: WasteData) {
        val builder = androidx.appcompat.app.AlertDialog.Builder(this)
        builder.setTitle("Confirm Delete")
        builder.setMessage("Are you sure you want to delete this cry event?")

        builder.setPositiveButton("Yes") { dialog, _ ->
            // Proceed with deletion
            RetrofitClient.getInstance(this).deleteById(item.id).enqueue(object : Callback<Void> {
                override fun onResponse(call: Call<Void>, response: Response<Void>) {
                    if (response.isSuccessful) {
                        Toast.makeText(this@HistoryActivity, "Deleted", Toast.LENGTH_SHORT).show()
                        fetchCryData()
                    } else {
                        Toast.makeText(this@HistoryActivity, "Delete failed", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<Void>, t: Throwable) {
                    Toast.makeText(this@HistoryActivity, "Delete failed", Toast.LENGTH_SHORT).show()
                }
            })
            dialog.dismiss()
        }

        builder.setNegativeButton("No") { dialog, _ ->
            dialog.dismiss()
        }

        val dialog = builder.create()
        dialog.show()
    }

    private fun confirmDeleteAll() {
        val builder = androidx.appcompat.app.AlertDialog.Builder(this)
        builder.setTitle("Confirm")
        builder.setMessage("Are you sure you want to delete ALL records?")

        builder.setPositiveButton("Yes") { dialog, _ ->
            RetrofitClient.getInstance(this).deleteAll().enqueue(object : Callback<Void> {
                override fun onResponse(call: Call<Void>, response: Response<Void>) {
                    if (response.isSuccessful) {
                        Toast.makeText(this@HistoryActivity, "All records deleted", Toast.LENGTH_SHORT).show()
                        fetchCryData()
                    }
                }

                override fun onFailure(call: Call<Void>, t: Throwable) {
                    Toast.makeText(this@HistoryActivity, "Failed to delete all", Toast.LENGTH_SHORT).show()
                }
            })
            dialog.dismiss()
        }

        builder.setNegativeButton("No") { dialog, _ ->
            dialog.dismiss()
        }

        builder.create().show()
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialogStart = DatePickerDialog(this, { _, y1, m1, d1 ->
            val start = String.format("%04d-%02d-%02d", y1, m1 + 1, d1)

            val datePickerDialogEnd = DatePickerDialog(this, { _, y2, m2, d2 ->
                val end = String.format("%04d-%02d-%02d", y2, m2 + 1, d2)
                deleteByDate(start, end) // Now safely called
            }, year, month, day)

            datePickerDialogEnd.setTitle("Select End Date")
            datePickerDialogEnd.show()

        }, year, month, day)

        datePickerDialogStart.setTitle("Select Start Date")
        datePickerDialogStart.show()
    }


    private fun deleteByDate(start: String, end: String) {
        val builder = androidx.appcompat.app.AlertDialog.Builder(this)
        builder.setTitle("Confirm")
        builder.setMessage("Delete between for $start and $end ?")

        builder.setPositiveButton("Yes") { dialog, _ ->
            RetrofitClient.getInstance(this).deleteByDate(start, end).enqueue(object : Callback<Void> {
                override fun onResponse(call: Call<Void>, response: Response<Void>) {
                    if (response.isSuccessful) {
                        Toast.makeText(this@HistoryActivity, "Deleted between for $start and $end", Toast.LENGTH_SHORT).show()
                        fetchCryData()
                    }
                }

                override fun onFailure(call: Call<Void>, t: Throwable) {
                    Toast.makeText(this@HistoryActivity, "Failed to delete by date", Toast.LENGTH_SHORT).show()
                }
            })
            dialog.dismiss()
        }

        builder.setNegativeButton("No") { dialog, _ ->
            dialog.dismiss()
        }

        builder.create().show()
    }



}
