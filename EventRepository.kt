package com.example.fixmyfit
import android.content.ContentValues
import android.content.Context
import android.database.Cursor

class EventRepository(context: Context) {
    private val db = EventDatabaseHelper(context)
    fun addEvent(event: Event): Long {
        val cv = ContentValues().apply {
            put(EventDatabaseHelper.COL_NAME,     event.name)
            put(EventDatabaseHelper.COL_DATE,     event.date)
            put(EventDatabaseHelper.COL_LOCATION, event.location)
            put(EventDatabaseHelper.COL_PRICE,    event.price)
            put(EventDatabaseHelper.COL_DESCRIPTION, event.description)
            put(EventDatabaseHelper.COL_REGISTERED,  if (event.isRegistered) 1 else 0)
        }
        return db.writableDatabase.insert(EventDatabaseHelper.TABLE_EVENTS, null, cv)
    }

    fun getAllEvents(): List<Event> {
        val events = mutableListOf<Event>()
        val cursor: Cursor = db.readableDatabase.query(
            EventDatabaseHelper.TABLE_EVENTS, null, null, null, null, null,
            "${EventDatabaseHelper.COL_DATE} ASC"
        )
        cursor.use {
            while (it.moveToNext()) {
                events.add(
                    Event(
                        id       =
                            it.getInt(it.getColumnIndexOrThrow(EventDatabaseHelper.COL_ID)),
                        name     =
                            it.getString(it.getColumnIndexOrThrow(EventDatabaseHelper.COL_NAME)),
                        date     =
                            it.getString(it.getColumnIndexOrThrow(EventDatabaseHelper.COL_DATE)),
                        location =
                            it.getString(it.getColumnIndexOrThrow(EventDatabaseHelper.COL_LOCATION)),
                        price    =
                            it.getInt(it.getColumnIndexOrThrow(EventDatabaseHelper.COL_PRICE)),
                        description =
                            it.getString(it.getColumnIndexOrThrow(EventDatabaseHelper.COL_DESCRIPTION)),
                        isRegistered =
                            it.getInt(it.getColumnIndexOrThrow(EventDatabaseHelper.COL_REGISTERED)) == 1
                    )
                )
            }
        }
        return events
    }

    fun getEventById(id: Int): Event? {
        val cursor = db.readableDatabase.query(
            EventDatabaseHelper.TABLE_EVENTS, null,
            "${EventDatabaseHelper.COL_ID} = ?", arrayOf(id.toString()),
            null, null, null
        )
        return cursor.use {
            if (it.moveToFirst()) Event(
                id       =
                    it.getInt(it.getColumnIndexOrThrow(EventDatabaseHelper.COL_ID)),
                name     =
                    it.getString(it.getColumnIndexOrThrow(EventDatabaseHelper.COL_NAME)),
                date     =
                    it.getString(it.getColumnIndexOrThrow(EventDatabaseHelper.COL_DATE)),
                location =

                    it.getString(it.getColumnIndexOrThrow(EventDatabaseHelper.COL_LOCATION)),
                price    =
                    it.getInt(it.getColumnIndexOrThrow(EventDatabaseHelper.COL_PRICE)),
                description =
                    it.getString(it.getColumnIndexOrThrow(EventDatabaseHelper.COL_DESCRIPTION)),
                isRegistered =
                    it.getInt(it.getColumnIndexOrThrow(EventDatabaseHelper.COL_REGISTERED)) == 1
            ) else null
        }
    }

    fun updateEvent(event: Event): Int {
        val cv = ContentValues().apply {
            put(EventDatabaseHelper.COL_NAME,     event.name)
            put(EventDatabaseHelper.COL_DATE,     event.date)
            put(EventDatabaseHelper.COL_LOCATION, event.location)
            put(EventDatabaseHelper.COL_PRICE,    event.price)
            put(EventDatabaseHelper.COL_DESCRIPTION, event.description)
            put(EventDatabaseHelper.COL_REGISTERED,  if (event.isRegistered) 1 else 0)
        }
        return db.writableDatabase.update(
            EventDatabaseHelper.TABLE_EVENTS, cv,
            "${EventDatabaseHelper.COL_ID} = ?", arrayOf(event.id.toString())
        )
    }
    fun deleteEvent(id: Int): Int {
        return db.writableDatabase.delete(
            EventDatabaseHelper.TABLE_EVENTS,
            "${EventDatabaseHelper.COL_ID} = ?",
            arrayOf(id.toString())
        )
    }
    fun setRegistered(id: Int, isRegistered: Boolean): Int {
        val cv = ContentValues().apply {
            put(EventDatabaseHelper.COL_REGISTERED, if (isRegistered) 1 else 0)
        }
        return db.writableDatabase.update(
            EventDatabaseHelper.TABLE_EVENTS, cv,
            "${EventDatabaseHelper.COL_ID} = ?", arrayOf(id.toString())
        )
    }
    fun countRegisteredEvents(): Int {
        val cursor = db.readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM ${EventDatabaseHelper.TABLE_EVENTS} WHERE ${EventDatabaseHelper.COL_REGISTERED} = 1",
        null
        )
        return cursor.use { if (it.moveToFirst()) it.getInt(0) else 0 }
    }
}