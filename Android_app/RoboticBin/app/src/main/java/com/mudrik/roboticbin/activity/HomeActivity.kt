package com.mudrik.roboticbin.activity

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.mudrik.roboticbin.R
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import com.mudrik.roboticbin.api.RetrofitClient
import com.mudrik.roboticbin.model.WasteData
import com.mudrik.roboticbin.notification.NotificationUtils

class HomeActivity : AppCompatActivity() {

    private val handler = Handler(Looper.getMainLooper())
    private var timeTake = 60
    private var openApp = false
    private lateinit var progressMetal: ProgressBar
    private lateinit var progressNonMetal: ProgressBar
    private lateinit var txtMetalLevel: TextView
    private lateinit var txtNonMetalLevel: TextView
    private lateinit var wasteType:ImageView


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        openApp = true
        progressMetal = findViewById(R.id.progressMetal)
        progressNonMetal = findViewById(R.id.progressNonMetal)
        txtMetalLevel = findViewById(R.id.txtMetalLevel)
        txtNonMetalLevel = findViewById(R.id.txtNonMetalLevel)
        wasteType = findViewById(R.id.wasteType)


        alarmDone()
        val topAppBar: MaterialToolbar = findViewById(R.id.topAppBar)
        topAppBar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_home -> true
                R.id.nav_cry_history -> {
                    startActivity(Intent(this, HistoryActivity::class.java))
                    true
                }
                R.id.nav_settings -> {
                    startActivity(Intent(this, SettingsActivity::class.java))
                    true
                }
                else -> false
            }
        }


        handler.post(wasteLevelChecker)
    }


    private fun alarmDone(){
        RetrofitClient.getInstance(this).getLatest().enqueue(object : Callback<WasteData> {
            override fun onResponse(call: Call<WasteData>, response: Response<WasteData>) {
                if (response.isSuccessful) {
                    val event = response.body()
                    event?.let {
                        val metal = it.levelMetal
                        val nonMetal = it.levelNonMetal
                        val id = it.id


                        if (metal >= 83 || nonMetal >= 83) {
                            val sharedPre = getSharedPreferences("alarmPre", MODE_PRIVATE)
                            val editor = sharedPre.edit()
                            editor.putLong("alarmDone", id)
                            editor.apply()
                        }
                    }


                }
            }

            override fun onFailure(call: Call<WasteData>, t: Throwable) {
            }
        })
    }
    private fun updateProgressBar(progressBar: ProgressBar, level: Int) {
        when {
            level <= 30 -> progressBar.progressTintList =
                android.content.res.ColorStateList.valueOf(android.graphics.Color.GREEN)
            level <= 70 -> progressBar.progressTintList =
                android.content.res.ColorStateList.valueOf(android.graphics.Color.YELLOW)
            else -> progressBar.progressTintList =
                android.content.res.ColorStateList.valueOf(android.graphics.Color.RED)
        }
        progressBar.progress = level
    }


    private val wasteLevelChecker = object : Runnable {
        override fun run() {
            RetrofitClient.getInstance(this@HomeActivity).getLatest().enqueue(object : Callback<WasteData> {
                override fun onResponse(call: Call<WasteData>, response: Response<WasteData>) {
                    if (response.isSuccessful) {
                        val event = response.body()

                        event?.let {
                            val sharedPre = getSharedPreferences("alarmPre", MODE_PRIVATE)
                            val alarmDone = sharedPre.getLong("alarmDone", -1)
                            val metal = it.levelMetal
                            val nonMetal = it.levelNonMetal
                            val id = it.id
                            val typeWaste = it.typeWaste

                            updateProgressBar(progressMetal, metal)
                            updateProgressBar(progressNonMetal, nonMetal)

                            if(metal > 70){
                                txtMetalLevel.setTextColor(Color.CYAN)
                            }
                            else{
                                txtMetalLevel.setTextColor(Color.BLUE)
                            }
                            if(nonMetal > 70){
                                txtNonMetalLevel.setTextColor(Color.CYAN)
                            }
                            else{
                                txtNonMetalLevel.setTextColor(Color.BLUE)
                            }
                            txtMetalLevel.text = "Metal:\n${metal}%"
                            txtNonMetalLevel.text = "Non-Metal:\n${nonMetal}%"
                            when(typeWaste.lowercase()){
                                "metal" -> wasteType.setImageResource(R.drawable.met)
                                "non-metal" -> wasteType.setImageResource(R.drawable.nmt)
                                else -> wasteType.setImageResource(R.drawable.bin)
                            }

                            if ((metal >= 83 || nonMetal >= 83) && id != alarmDone) {

                                val fullWaste = if (metal >= 83 && nonMetal >= 83) {
                                    "both waste"
                                } else if (metal >= 83) {
                                    "metal waste"
                                } else {
                                    "non-metal waste"
                                }

                                if (openApp) {

                                    NotificationUtils.showCryNotification(
                                        this@HomeActivity,
                                        openApp,
                                        fullWaste
                                    )
                                    NotificationUtils.playLoudSound(this@HomeActivity)
                                    alarmDone()
                                } else {

                                    if (timeTake % 60 == 0) {
                                        NotificationUtils.showCryNotification(
                                            this@HomeActivity,
                                            openApp,
                                            fullWaste
                                        )
                                        NotificationUtils.playLoudSound(this@HomeActivity)
                                    }
                                    timeTake += 6
                                }
                            } else {
                                timeTake = 60
                            }
                        }
                    }
                }

                override fun onFailure(call: Call<WasteData>, t: Throwable) {
                    if(openApp){
                        Toast.makeText(this@HomeActivity, "Failed to load data", Toast.LENGTH_SHORT).show()
                    }
                }
            })

            handler.postDelayed(this, 6000)
        }
    }


    override fun onDestroy() {
        super.onDestroy()
        openApp = false

    }

    override fun onPause() {
        super.onPause()
        openApp = false

    }

    override fun onStop() {
        super.onStop()
        openApp = false
    }

    override fun onResume() {
        super.onResume()
        openApp = true
    }

}

