package de.nikki.mymealapp.data

import androidx.room.TypeConverter
import java.time.LocalDate

class Converters {
    // LocalDate -> Text, z.B. "2026-10-26"
    @TypeConverter
    fun fromLocalDate(date: LocalDate?): String? = date?.toString()

    // Text -> LocalDate
    @TypeConverter
    fun toLocalDate(value: String?): LocalDate? = value?.let { LocalDate.parse(it) }
}