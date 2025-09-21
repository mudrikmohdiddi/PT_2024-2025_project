package com.mudrik.svhc.activity

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.mudrik.svhc.R
import com.mudrik.svhc.model.DeviceStatus
import com.mudrik.svhc.model.TemStatus
import com.mudrik.svhc.service.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*
import java.net.URL
import java.net.HttpURLConnection
import org.json.JSONObject
import kotlinx.coroutines.*

import android.hardware.Camera
import android.media.MediaRecorder
import android.net.Uri
import android.os.Environment
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.widget.Toast
import java.io.File

class HomeActivity : AppCompatActivity(), SurfaceHolder.Callback {

    private lateinit var tempProgress: ProgressBar
    private lateinit var tempText: TextView
    private lateinit var humidityProgress: ProgressBar
    private lateinit var tvHumidityPercent: TextView
    private lateinit var imgLightStatus: ImageView
    private lateinit var imgFanStatus: ImageView
    private lateinit var doorLayout: LinearLayout
    private lateinit var myHomeScreen: LinearLayout
    private lateinit var onlineTxt: TextView
    private lateinit var onlineSbl: ImageView
    private lateinit var swahili: TextView
    private lateinit var english: TextView
    private lateinit var barTem: TextView
    private lateinit var barHum: TextView
    private lateinit var barFan: TextView
    private lateinit var barLight: TextView
    private lateinit var kivuli: LinearLayout


    private lateinit var myRecord: ImageView
    private lateinit var surfaceView: SurfaceView
    private lateinit var holder: SurfaceHolder
    private lateinit var viewCom: LinearLayout

    private var mediaRecorder: MediaRecorder? = null
    private var camera: Camera? = null
    private lateinit var outputFile: String

    private var taa = 0
    private var fan = 0
    private var door = 0
    private var mycom = 0

    private val VOICE_REQUEST_CODE = 200

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        tempProgress = findViewById(R.id.tempProgress)
        tempText = findViewById(R.id.tempText)
        humidityProgress = findViewById(R.id.humidityProgress)
        tvHumidityPercent = findViewById(R.id.tvHumidityPercent)
        imgLightStatus = findViewById(R.id.imgLightStatus)
        imgFanStatus = findViewById(R.id.imgFanStatus)
        doorLayout = findViewById(R.id.doorStatus)
        myHomeScreen = findViewById(R.id.homeScreen)
        onlineTxt = findViewById(R.id.isOnlineTxt)
        onlineSbl = findViewById(R.id.isOnlineSbl)
        swahili = findViewById(R.id.swahili)
        english = findViewById(R.id.english)
        barLight = findViewById(R.id.barLight)
        barFan = findViewById(R.id.barFan)
        barHum = findViewById(R.id.barHum)
        barTem = findViewById(R.id.barTem)
        kivuli = findViewById(R.id.kivuli)

        //camera
        myRecord = findViewById(R.id.myRecord)
        viewCom = findViewById(R.id.viewCom)
        surfaceView = findViewById(R.id.surfaceView)
        holder = surfaceView.holder
        holder.addCallback(this)


        if (!checkPermissions()) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.CAMERA,
                    Manifest.permission.RECORD_AUDIO,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                ),
                101
            )
        }
        myRecord.setOnClickListener{
            if(mycom == 0){
                viewCom.visibility = View.VISIBLE
                startRecording()
                mycom = 1
                myRecord.setImageResource(R.drawable.videocam_24px)
            }
            else{
                stopRecording()
                viewCom.visibility = View.INVISIBLE
                mycom = 0
                myRecord.setImageResource(R.drawable.videocam_off_24px)
                openVideosInGallery()
            }

        }
        //camera

        // Ruhusu microphone
        if (ContextCompat.checkSelfPermission(
                this, Manifest.permission.RECORD_AUDIO
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.RECORD_AUDIO),
                VOICE_REQUEST_CODE
            )
        }

        // Bonyeza screen kuanzisha voice recognition
        myHomeScreen.setOnClickListener {
            startVoiceRecognition()
        }

        // Language select
        swahili.setOnClickListener {
            val prefs = getSharedPreferences("app_settings", Context.MODE_PRIVATE)
            prefs.edit().putString("language", "swahili").apply()
            Toast.makeText(this, "Lugha: Kiswahili", Toast.LENGTH_SHORT).show()
            swahili.setBackgroundColor(Color.parseColor("#BDC4F4"))
            english.setBackgroundColor(Color.WHITE)
            barFan.setText("FENI");barLight.setText("TAA");barTem.setText("JOTO");barHum.setText("UNYEVUNYEVU")
        }

        english.setOnClickListener {
            val prefs = getSharedPreferences("app_settings", Context.MODE_PRIVATE)
            prefs.edit().putString("language", "english").apply()
            Toast.makeText(this, "Language: English", Toast.LENGTH_SHORT).show()
            english.setBackgroundColor(Color.parseColor("#BDC4F4"))
            swahili.setBackgroundColor(Color.WHITE)
            barFan.setText("FAN");barLight.setText("LIGHT");barTem.setText("TEMPERATURE");barHum.setText("HUMIDITY")
        }

        kivuli.setOnClickListener{
            val prefs = getSharedPreferences("app_settings", Context.MODE_PRIVATE)
            val language = prefs.getString("language", "swahili") ?: "swahili"
            if(language.equals("swahili")){
                Toast.makeText(this,"Tafadhali angalia kifaa chako hakipo hewani",Toast.LENGTH_SHORT).show()
            }
            else{
                Toast.makeText(this,"Please check your device is offline",Toast.LENGTH_SHORT).show()
            }

        }

        val prefs = getSharedPreferences("app_settings", Context.MODE_PRIVATE)
        val language = prefs.getString("language", "swahili") ?: "swahili"
        if(language.equals("swahili")){
            swahili.setBackgroundColor(Color.parseColor("#BDC4F4"))
            english.setBackgroundColor(Color.WHITE)
            barFan.setText("FENI");barLight.setText("TAA");barTem.setText("JOTO");barHum.setText("UNYEVUNYEVU")
        }
        else{
            english.setBackgroundColor(Color.parseColor("#BDC4F4"))
            swahili.setBackgroundColor(Color.WHITE)
            barFan.setText("FAN");barLight.setText("LIGHT");barTem.setText("TEMPERATURE");barHum.setText("HUMIDITY")
        }

        setupIpChanger()
    }
    //camera

    private fun openVideosInGallery() {
        val prefs = getSharedPreferences("app_settings", Context.MODE_PRIVATE)
        var numb = prefs.getInt("svhcVideo",0)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(
                Uri.parse(Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_MOVIES
                ).absolutePath + "/svhc/svhcVideo_$numb.mp4"),
                "video/*"
            )
        }
        startActivity(intent)
    }
        private fun startRecording() {
            val prefs = getSharedPreferences("app_settings", Context.MODE_PRIVATE)
            var numb = prefs.getInt("svhcVideo",0)
            try {
                camera = Camera.open()
                camera?.setDisplayOrientation(90) // kwa portrait mode
                camera?.unlock()

                val moviesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES)

                val outputDir = File(moviesDir, "svhc")
                if (!outputDir.exists()) {
                    outputDir.mkdirs()
                }
                numb++
                val prefs2 = getSharedPreferences("app_settings", Context.MODE_PRIVATE)
                prefs2.edit().putInt("svhcVideo", numb).apply()
                val videoFile = File(outputDir, "svhcVideo_$numb.mp4")
                outputFile = videoFile.absolutePath


                mediaRecorder = MediaRecorder().apply {
                    setCamera(camera)
                    setAudioSource(MediaRecorder.AudioSource.MIC)
                    setVideoSource(MediaRecorder.VideoSource.CAMERA)
                    setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                    setOutputFile(outputFile)
                    setVideoEncoder(MediaRecorder.VideoEncoder.DEFAULT)
                    setAudioEncoder(MediaRecorder.AudioEncoder.DEFAULT)
                    setVideoFrameRate(30)
                    setVideoSize(1280,720)
                    setPreviewDisplay(holder.surface) // 🔥 muhimu kwa preview
                    prepare()
                    start()
                }

                Toast.makeText(this, "Recording started", Toast.LENGTH_SHORT).show()

            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }

        private fun stopRecording() {
            try {
                mediaRecorder?.apply {
                    stop()
                    release()
                }
                mediaRecorder = null

                camera?.lock()
                camera?.release()
                camera = null

                Toast.makeText(this, "Video saved at: $outputFile", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this, "Stop failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }



    private fun checkPermissions(): Boolean {
        val camera = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
        val audio = ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
        val storage = ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
        return camera == PackageManager.PERMISSION_GRANTED &&
                audio == PackageManager.PERMISSION_GRANTED &&
                storage == PackageManager.PERMISSION_GRANTED
    }

    override fun surfaceCreated(holder: SurfaceHolder) {}
    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {}
    override fun surfaceDestroyed(holder: SurfaceHolder) {}
    //camera

    private fun loadDeviceStatus() {
        val api = RetrofitClient.getInstance(this)
        api.getDeviceStatus().enqueue(object : Callback<DeviceStatus> {
            override fun onResponse(call: Call<DeviceStatus>, response: Response<DeviceStatus>) {
                if (response.isSuccessful) {
                    val status = response.body()
                    status?.let { updateDeviceUI(it) }
                }
            }

            override fun onFailure(call: Call<DeviceStatus>, t: Throwable) {
                Toast.makeText(this@HomeActivity, "Failed: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun loadTemStatus() {
        val api = RetrofitClient.getInstance(this)
        api.getTemStatus().enqueue(object : Callback<TemStatus> {
            override fun onResponse(call: Call<TemStatus>, response: Response<TemStatus>) {
                if (response.isSuccessful) {
                    val tem = response.body()
                    tem?.let {
                        tempProgress.progress = it.temperature.toInt()
                        tempText.text = "${it.temperature}°C"

                        humidityProgress.progress = it.humidity.toInt()
                        tvHumidityPercent.text = "${it.humidity}%"

                        val prefs = getSharedPreferences("app_settings", Context.MODE_PRIVATE)
                        val language = prefs.getString("language", "swahili") ?: "swahili"

                        if (it.online) {
                            if(language.equals("swahili")){
                                onlineTxt.text = "Kipo\nHEWANI"
                            }
                            else{
                                onlineTxt.text = "Device\nONLINE"
                            }

                            onlineSbl.setImageResource(R.drawable.cell_tower_24px)
                            kivuli.visibility = View.GONE
                        } else {
                            if(language.equals("swahili")){
                                onlineTxt.text = "Hakipo\nHEWANI"
                            }
                            else{
                                onlineTxt.text = "Device\nOFFLINE"
                            }

                            onlineSbl.setImageResource(R.drawable.signal_disconnected_24px)
                            kivuli.visibility = View.VISIBLE
                        }
                    }
                }
            }

            override fun onFailure(call: Call<TemStatus>, t: Throwable) {
                Toast.makeText(this@HomeActivity, "Failed: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateDeviceUI(status: DeviceStatus) {
        imgLightStatus.setImageResource(if (status.lightOn) R.drawable.lightbulb_24px else R.drawable.light_off_24px)
        imgFanStatus.setImageResource(if (status.fanOn) R.drawable.fnn else R.drawable.fff)
        doorLayout.setBackgroundResource(if (status.doorStatus) R.drawable.dpn else R.drawable.dcs)
    }

    private fun startVoiceRecognition() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            Toast.makeText(this, "Speech not available", Toast.LENGTH_SHORT).show()
            return
        }

        val prefs = getSharedPreferences("app_settings", Context.MODE_PRIVATE)
        val language = prefs.getString("language", "swahili") ?: "swahili"

        val langCode = when (language) {
            "english" -> "en-US"
            "swahili" -> "sw-TZ"
            else -> "sw-TZ"
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        )
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, langCode)

        intent.putExtra(
            RecognizerIntent.EXTRA_PROMPT,
            if (langCode == "sw-TZ") "Sema amri yako..." else "Say your command..."
        )

        startActivityForResult(intent, VOICE_REQUEST_CODE)
    }



    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == VOICE_REQUEST_CODE && resultCode == RESULT_OK) {
            val results = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val command = results?.get(0)?.lowercase(Locale.getDefault()) ?: ""
            handleVoiceCommand(command)
        }
    }

    private fun handleVoiceCommand(command: String) {
        val api = RetrofitClient.getInstance(this)
        val prefs = getSharedPreferences("app_settings", Context.MODE_PRIVATE)
        val language = prefs.getString("language", "swahili") ?: "swahili"

        when (language) {
            // ==== SWAHILI ====
            "swahili" -> when {
                command.contains("washa taa") || command.contains("taa washa") -> {
                    api.setLight(true).enqueue(simpleCallback("Taa imewashwa")); taa = 1
                }
                command.contains("zima taa") || command.contains("taa zima") -> {
                    api.setLight(false).enqueue(simpleCallback("Taa imezimwa")); taa = 0
                }
                command.contains("washa feni") || command.contains("feni washa") -> {
                    api.setFan(true).enqueue(simpleCallback("Feni imewashwa")); fan = 1
                }
                command.contains("zima feni") || command.contains("feni zima") -> {
                    api.setFan(false).enqueue(simpleCallback("Feni imezimwa")); fan = 0
                }
                command.contains("fungua mlango") || command.contains("mlango funguka") -> {
                    api.setDoor(true).enqueue(simpleCallback("Mlango umefunguliwa")); door = 1
                }
                command.contains("funga mlango") || command.contains("mlango funga") -> {
                    api.setDoor(false).enqueue(simpleCallback("Mlango umefungwa")); door = 0
                }
                command.equals("taa") -> {
                    if (taa == 0) { api.setLight(true).enqueue(simpleCallback("Taa imewashwa")); taa = 1 }
                    else { api.setLight(false).enqueue(simpleCallback("Taa imezimwa")); taa = 0 }
                }
                command.equals("feni") -> {
                    if (fan == 0) { api.setFan(true).enqueue(simpleCallback("Feni imewashwa")); fan = 1 }
                    else { api.setFan(false).enqueue(simpleCallback("Feni imezimwa")); fan = 0 }
                }
                command.equals("mlango") -> {
                    if (door == 0) { api.setDoor(true).enqueue(simpleCallback("Mlango umefunguliwa")); door = 1 }
                    else { api.setDoor(false).enqueue(simpleCallback("Mlango umefungwa")); door = 0 }
                }
                command.equals("zima vyote") || command.equals("vyote zima") -> {
                    api.setAll(false).enqueue(simpleCallback("Vyote vimezimwa")); taa = 0; fan = 0; door = 0
                }
                command.equals("washa vyote") || command.equals("vyote washa") -> {
                    api.setAll(true).enqueue(simpleCallback("Vyote vimewashwa")); taa = 1; fan = 1; door = 1
                }
                else -> Toast.makeText(this, "Amri haijatambuliwa", Toast.LENGTH_SHORT).show()
            }

            // ==== ENGLISH ====
            "english" -> when {
                command.contains("turn on light") || command.contains("light on") -> {
                    api.setLight(true).enqueue(simpleCallback("Light turned on")); taa = 1
                }
                command.contains("turn off light") || command.contains("light off") -> {
                    api.setLight(false).enqueue(simpleCallback("Light turned off")); taa = 0
                }
                command.contains("turn on fan") || command.contains("fan on") -> {
                    api.setFan(true).enqueue(simpleCallback("Fan turned on")); fan = 1
                }
                command.contains("turn off fan") || command.contains("fan off") -> {
                    api.setFan(false).enqueue(simpleCallback("Fan turned off")); fan = 0
                }
                command.contains("open door") -> {
                    api.setDoor(true).enqueue(simpleCallback("Door opened")); door = 1
                }
                command.contains("close door") -> {
                    api.setDoor(false).enqueue(simpleCallback("Door closed")); door = 0
                }
                command.equals("light") -> {
                    if (taa == 0) { api.setLight(true).enqueue(simpleCallback("Light turned on")); taa = 1 }
                    else { api.setLight(false).enqueue(simpleCallback("Light turned off")); taa = 0 }
                }
                command.equals("fan") -> {
                    if (fan == 0) { api.setFan(true).enqueue(simpleCallback("Fan turned on")); fan = 1 }
                    else { api.setFan(false).enqueue(simpleCallback("Fan turned off")); fan = 0 }
                }
                command.equals("door") -> {
                    if (door == 0) { api.setDoor(true).enqueue(simpleCallback("Door opened")); door = 1 }
                    else { api.setDoor(false).enqueue(simpleCallback("Door closed")); door = 0 }
                }
                command.equals("turn off all") || command.equals("switch off all") -> {
                    api.setAll(false).enqueue(simpleCallback("All devices turned off")); taa = 0; fan = 0; door = 0
                }
                command.equals("turn on all") || command.equals("switch on all") -> {
                    api.setAll(true).enqueue(simpleCallback("All devices turned on")); taa = 1; fan = 1; door = 1
                }
                else -> Toast.makeText(this, "Command not recognized", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun <T> simpleCallback(message: String): Callback<T> {
        return object : Callback<T> {
            override fun onResponse(call: Call<T>, response: Response<T>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@HomeActivity, message, Toast.LENGTH_SHORT).show()
                }
            }
            override fun onFailure(call: Call<T>, t: Throwable) {
                Toast.makeText(this@HomeActivity, "Fail: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupIpChanger() {
        val prefs = getSharedPreferences("app_settings", Context.MODE_PRIVATE)
        Thread {
            var domain: String? = null
            while (domain.isNullOrEmpty()) {
                try {
                    val url = URL("https://api.thingspeak.com/channels/2653317/feeds.json?api_key=YHEJKMD4TPE7L5DL&results=1")
                    val connection = url.openConnection() as HttpURLConnection
                    connection.requestMethod = "GET"
                    connection.connectTimeout = 5000
                    connection.readTimeout = 5000
                    val inputStream = connection.inputStream
                    val response = inputStream.bufferedReader().use { it.readText() }
                    val jsonObject = JSONObject(response)
                    val feeds = jsonObject.getJSONArray("feeds")
                    if (feeds.length() > 0) {
                        val latestFeed = feeds.getJSONObject(0)
                        domain = latestFeed.getString("field1")
                    }
                    connection.disconnect()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                if (domain.isNullOrEmpty()) Thread.sleep(3000)
            }
            prefs.edit().putString("backend_ip", domain).apply()
            resetRetrofit()
            runOnUiThread {
                Toast.makeText(this, "Domain saved: $domain", Toast.LENGTH_SHORT).show()
            }
        }.start()
    }

    private fun resetRetrofit() {
        try {
            val field = RetrofitClient::class.java.getDeclaredField("retrofit")
            field.isAccessible = true
            field.set(null, null)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private var reloadJob: Job? = null
    override fun onResume() {
        super.onResume()
        reloadJob = CoroutineScope(Dispatchers.Main).launch {
            while (isActive) {
                loadDeviceStatus()
                loadTemStatus()
                delay(3000)
            }
        }
    }
    override fun onPause() {
        super.onPause()
        reloadJob?.cancel()
    }
}
