package com.plantpal.app.calendar

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import com.plantpal.app.data.local.entity.Plant
import java.util.*

class CalendarService(private val context: Context) {

    companion object {
        private const val CALENDAR_DISPLAY_NAME = "PlantPal"
        private const val CALENDAR_ACCOUNT_NAME = "plantpal@local"
        private const val CALENDAR_ACCOUNT_TYPE = "LOCAL"
    }

    fun hasCalendarPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.WRITE_CALENDAR
        ) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.READ_CALENDAR
                ) == PackageManager.PERMISSION_GRANTED
    }

    private fun getOrCreatePlantPalCalendar(): Long? {
        if (!hasCalendarPermission()) {
            return null
        }

        val projection = arrayOf(
            CalendarContract.Calendars._ID,
            CalendarContract.Calendars.ACCOUNT_NAME
        )

        val selection = "${CalendarContract.Calendars.ACCOUNT_NAME} = ?"
        val selectionArgs = arrayOf(CALENDAR_ACCOUNT_NAME)

        context.contentResolver.query(
            CalendarContract.Calendars.CONTENT_URI,
            projection,
            selection,
            selectionArgs,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idIndex = cursor.getColumnIndex(CalendarContract.Calendars._ID)
                return cursor.getLong(idIndex)
            }
        }

        // Calendar doesn't exist, create it
        return createPlantPalCalendar()
    }

    private fun createPlantPalCalendar(): Long? {
        if (!hasCalendarPermission()) {
            return null
        }

        val values = ContentValues().apply {
            put(CalendarContract.Calendars.ACCOUNT_NAME, CALENDAR_ACCOUNT_NAME)
            put(CalendarContract.Calendars.ACCOUNT_TYPE, CALENDAR_ACCOUNT_TYPE)
            put(CalendarContract.Calendars.NAME, CALENDAR_DISPLAY_NAME)
            put(CalendarContract.Calendars.CALENDAR_DISPLAY_NAME, CALENDAR_DISPLAY_NAME)
            put(CalendarContract.Calendars.CALENDAR_COLOR, 0xFF4CAF50.toInt()) // Green color
            put(CalendarContract.Calendars.CALENDAR_ACCESS_LEVEL, CalendarContract.Calendars.CAL_ACCESS_OWNER)
            put(CalendarContract.Calendars.OWNER_ACCOUNT, CALENDAR_ACCOUNT_NAME)
            put(CalendarContract.Calendars.VISIBLE, 1)
            put(CalendarContract.Calendars.SYNC_EVENTS, 1)
        }

        val uri = context.contentResolver.insert(
            CalendarContract.Calendars.CONTENT_URI.buildUpon()
                .appendQueryParameter(CalendarContract.CALLER_IS_SYNCADAPTER, "true")
                .appendQueryParameter(CalendarContract.Calendars.ACCOUNT_NAME, CALENDAR_ACCOUNT_NAME)
                .appendQueryParameter(CalendarContract.Calendars.ACCOUNT_TYPE, CALENDAR_ACCOUNT_TYPE)
                .build(),
            values
        )

        return uri?.lastPathSegment?.toLongOrNull()
    }

    fun createWateringEvent(
        plant: Plant,
        eventTimeMillis: Long,
        reminderMinutesBefore: Int = 0
    ): Long? {
        val calendarId = getOrCreatePlantPalCalendar() ?: return null

        val calendar = Calendar.getInstance().apply {
            timeInMillis = eventTimeMillis
            set(Calendar.HOUR_OF_DAY, 9) // Default to 9 AM
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }

        val values = ContentValues().apply {
            put(CalendarContract.Events.DTSTART, calendar.timeInMillis)
            put(CalendarContract.Events.DTEND, calendar.timeInMillis + (30 * 60 * 1000)) // 30 min duration
            put(CalendarContract.Events.TITLE, "Water ${plant.name}")
            put(CalendarContract.Events.DESCRIPTION,
                buildString {
                    append("Time to water your plant: ${plant.name}")
                    plant.species?.let { append("\nSpecies: $it") }
                    append("\n\nCheck soil moisture before watering.")
                }
            )
            put(CalendarContract.Events.CALENDAR_ID, calendarId)
            put(CalendarContract.Events.EVENT_TIMEZONE, TimeZone.getDefault().id)
            put(CalendarContract.Events.HAS_ALARM, if (reminderMinutesBefore > 0) 1 else 0)
        }

        val uri = context.contentResolver.insert(CalendarContract.Events.CONTENT_URI, values)
        val eventId = uri?.lastPathSegment?.toLongOrNull()

        // Add reminder if specified
        if (eventId != null && reminderMinutesBefore > 0) {
            addReminderToEvent(eventId, reminderMinutesBefore)
        }

        return eventId
    }

    private fun addReminderToEvent(eventId: Long, minutesBefore: Int) {
        val reminderValues = ContentValues().apply {
            put(CalendarContract.Reminders.EVENT_ID, eventId)
            put(CalendarContract.Reminders.MINUTES, minutesBefore)
            put(CalendarContract.Reminders.METHOD, CalendarContract.Reminders.METHOD_ALERT)
        }

        context.contentResolver.insert(CalendarContract.Reminders.CONTENT_URI, reminderValues)
    }

    fun updateWateringEvent(eventId: Long, newTimeMillis: Long): Boolean {
        if (!hasCalendarPermission()) {
            return false
        }

        val calendar = Calendar.getInstance().apply {
            timeInMillis = newTimeMillis
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }

        val values = ContentValues().apply {
            put(CalendarContract.Events.DTSTART, calendar.timeInMillis)
            put(CalendarContract.Events.DTEND, calendar.timeInMillis + (30 * 60 * 1000))
        }

        val uri = ContentValues.CONTENT_URI
        val selection = "${CalendarContract.Events._ID} = ?"
        val selectionArgs = arrayOf(eventId.toString())

        val rowsUpdated = context.contentResolver.update(
            CalendarContract.Events.CONTENT_URI,
            values,
            selection,
            selectionArgs
        )

        return rowsUpdated > 0
    }

    fun deleteWateringEvent(eventId: Long): Boolean {
        if (!hasCalendarPermission()) {
            return false
        }

        val uri = CalendarContract.Events.CONTENT_URI
        val selection = "${CalendarContract.Events._ID} = ?"
        val selectionArgs = arrayOf(eventId.toString())

        val rowsDeleted = context.contentResolver.delete(uri, selection, selectionArgs)
        return rowsDeleted > 0
    }

    fun calculateNextWateringDate(
        lastWateredMillis: Long?,
        wateringFrequencyDays: Int?,
        currentSeason: Season = getCurrentSeason(),
        summerAdjustment: Float? = null,
        winterAdjustment: Float? = null
    ): Long {
        val baseFrequency = wateringFrequencyDays ?: 7 // Default to weekly
        val adjustedFrequency = when (currentSeason) {
            Season.SUMMER -> (baseFrequency * (summerAdjustment ?: 1.0f)).toInt()
            Season.WINTER -> (baseFrequency * (winterAdjustment ?: 1.0f)).toInt()
            else -> baseFrequency
        }

        val baseTime = lastWateredMillis ?: System.currentTimeMillis()
        return baseTime + (adjustedFrequency * 24 * 60 * 60 * 1000L)
    }

    private fun getCurrentSeason(): Season {
        val month = Calendar.getInstance().get(Calendar.MONTH)
        return when (month) {
            Calendar.DECEMBER, Calendar.JANUARY, Calendar.FEBRUARY -> Season.WINTER
            Calendar.MARCH, Calendar.APRIL, Calendar.MAY -> Season.SPRING
            Calendar.JUNE, Calendar.JULY, Calendar.AUGUST -> Season.SUMMER
            else -> Season.FALL
        }
    }

    enum class Season {
        SPRING, SUMMER, FALL, WINTER
    }
}
