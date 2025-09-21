package com.mudrik.svhc.model

data class DeviceStatus(
    val id: Long,
    val lightOn: Boolean,
    val fanOn: Boolean,
    val doorStatus: Boolean
)
data class TemStatus(
    val id: Long,
    val temperature: Double,
    val humidity: Double,
    val lastUpdate: String,
    val online: Boolean
)
