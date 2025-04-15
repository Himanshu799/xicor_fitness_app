package com.example.xicor_fitness_app.data.db.converters

import androidx.room.TypeConverter
import com.example.xicor_fitness_app.data.db.entities.Appointment
import com.google.gson.*
import com.google.gson.reflect.TypeToken
import java.lang.reflect.Type
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class Converters {

    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val timeFormatter = DateTimeFormatter.ISO_LOCAL_TIME

    private val gson: Gson = GsonBuilder()
        .registerTypeAdapter(LocalDate::class.java, object : JsonDeserializer<LocalDate> {
            override fun deserialize(json: JsonElement, typeOfT: Type, context: JsonDeserializationContext): LocalDate {
                return LocalDate.parse(json.asString, dateFormatter)
            }
        })
        .registerTypeAdapter(LocalDate::class.java, object : JsonSerializer<LocalDate> {
            override fun serialize(src: LocalDate, typeOfSrc: Type, context: JsonSerializationContext): JsonElement {
                return JsonPrimitive(dateFormatter.format(src))
            }
        })
        .registerTypeAdapter(LocalTime::class.java, object : JsonDeserializer<LocalTime> {
            override fun deserialize(json: JsonElement, typeOfT: Type, context: JsonDeserializationContext): LocalTime {
                return LocalTime.parse(json.asString, timeFormatter)
            }
        })
        .registerTypeAdapter(LocalTime::class.java, object : JsonSerializer<LocalTime> {
            override fun serialize(src: LocalTime, typeOfSrc: Type, context: JsonSerializationContext): JsonElement {
                return JsonPrimitive(timeFormatter.format(src))
            }
        })
        .create()

    @TypeConverter
    fun fromAppointmentList(value: List<Appointment>): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toAppointmentList(value: String): List<Appointment> {
        val type = object : TypeToken<List<Appointment>>() {}.type
        return gson.fromJson(value, type)
    }

    @TypeConverter
    fun fromStringList(list: List<String>): String = gson.toJson(list)

    @TypeConverter
    fun toStringList(data: String): List<String> {
        val type = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(data, type)
    }

    @TypeConverter
    fun fromLocalDate(date: LocalDate): String = date.format(dateFormatter)

    @TypeConverter
    fun toLocalDate(dateString: String): LocalDate = LocalDate.parse(dateString, dateFormatter)

    @TypeConverter
    fun fromLocalTime(time: LocalTime): String = time.format(timeFormatter)

    @TypeConverter
    fun toLocalTime(timeString: String): LocalTime = LocalTime.parse(timeString, timeFormatter)
}
