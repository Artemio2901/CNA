package com.example.cna.domain

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {
    private val gson = Gson()
    
    @TypeConverter
    fun fromString(value: String): List<String> {
        return value.split(",").map { it.trim() }
    }

    @TypeConverter
    fun fromList(list: List<String>): String {
        return list.joinToString(",")
    }
    
    @TypeConverter
    fun fromAlarmList(alarms: List<Alarm>): String {
        return gson.toJson(alarms)
    }
    
    @TypeConverter
    fun toAlarmList(alarmsString: String): List<Alarm> {
        if (alarmsString.isEmpty()) return emptyList()
        val type = object : TypeToken<List<Alarm>>() {}.type
        return gson.fromJson(alarmsString, type)
    }
}
