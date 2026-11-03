package ca.gbc.comp3074.group88.kitchensync.data

import androidx.room.TypeConverter
import ca.gbc.comp3074.group88.kitchensync.models.MealType
import ca.gbc.comp3074.group88.kitchensync.models.StatusType
import java.time.LocalDate

class Converters {
    @TypeConverter
    fun fromLocalDate(value: LocalDate?): String? {
        return value?.toString()
    }

    @TypeConverter
    fun toLocalDate(value: String?): LocalDate? {
        return value?.let { LocalDate.parse(it) }
    }

    @TypeConverter
    fun fromMealType(value: MealType?): String? {
        return value?.name
    }

    @TypeConverter
    fun toMealType(value: String?): MealType? {
        return value?.let { MealType.valueOf(it) }
    }

    @TypeConverter
    fun fromStatusType(value: StatusType?): String? {
        return value?.name
    }

    @TypeConverter
    fun toStatusType(value: String?): StatusType? {
        return value?.let { StatusType.valueOf(it) }
    }
}