package com.mudrik.roboticbin.model

data class WasteData(
    val id:Long,
    val levelMetal:Int,
    val levelNonMetal:Int,
    val typeWaste:String,
    val timestamp:String
)
