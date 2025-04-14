package com.example.xicor_fitness_app.data.db.converters

import androidx.room.TypeConverter
import com.example.xicor_fitness_app.data.db.entities.Appointment
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.time.LocalDate
import java.time.LocalTime

class Converters {

    @TypeConverter
    fun fromAppointmentList(value: List<Appointment>): String {
        return Gson().toJson(value)
    }

    @TypeConverter
    fun toAppointmentList(value: String): List<Appointment> {
        val type = object : TypeToken<List<Appointment>>() {}.type
        return Gson().fromJson(value, type)
    }

    @TypeConverter
    fun fromStringList(list: List<String>): String = Gson().toJson(list)

    @TypeConverter
    fun toStringList(data: String): List<String> {
        val type = object : TypeToken<List<String>>() {}.type
        return Gson().fromJson(data, type)
    }

    @TypeConverter
    fun fromLocalDate(date: LocalDate): String = date.toString()

    @TypeConverter
    fun toLocalDate(dateString: String): LocalDate = LocalDate.parse(dateString)

    @TypeConverter
    fun fromLocalTime(time: LocalTime): String = time.toString()

    @TypeConverter
    fun toLocalTime(timeString: String): LocalTime = LocalTime.parse(timeString)
}
