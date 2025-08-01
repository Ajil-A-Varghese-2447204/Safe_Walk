package com.example.ete_3.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.ete_3.models.Contact
import com.example.ete_3.models.Incident
import com.example.ete_3.models.User

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "ete_3.db"
        private const val DATABASE_VERSION = 2

        // Users table
        private const val TABLE_USERS = "users"
        private const val COLUMN_ID = "id"
        private const val COLUMN_NAME = "name"
        private const val COLUMN_EMAIL = "email"
        private const val COLUMN_PASSWORD = "password"

        // Contacts table
        private const val TABLE_CONTACTS = "contacts"
        private const val COLUMN_CONTACT_ID = "contact_id"
        private const val COLUMN_USER_ID = "user_id"
        private const val COLUMN_CONTACT_NAME = "contact_name"
        private const val COLUMN_CONTACT_PHONE = "contact_phone"
        private const val COLUMN_RELATIONSHIP = "relationship"

        // Incidents table
        private const val TABLE_INCIDENTS = "incidents"
        private const val COLUMN_INCIDENT_ID = "incident_id"
        private const val COLUMN_INCIDENT_TYPE = "type"
        private const val COLUMN_DESCRIPTION = "description"
        private const val COLUMN_TIMESTAMP = "timestamp"
        private const val COLUMN_LOCATION = "location"
    }

    override fun onCreate(db: SQLiteDatabase) {
        // Create users table
        val createUsersTable = """
            CREATE TABLE $TABLE_USERS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_NAME TEXT NOT NULL,
                $COLUMN_EMAIL TEXT UNIQUE NOT NULL,
                $COLUMN_PASSWORD TEXT NOT NULL
            )
        """.trimIndent()

        // Create contacts table
        val createContactsTable = """
            CREATE TABLE $TABLE_CONTACTS (
                $COLUMN_CONTACT_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_USER_ID INTEGER NOT NULL,
                $COLUMN_CONTACT_NAME TEXT NOT NULL,
                $COLUMN_CONTACT_PHONE TEXT NOT NULL,
                $COLUMN_RELATIONSHIP TEXT,
                FOREIGN KEY($COLUMN_USER_ID) REFERENCES $TABLE_USERS($COLUMN_ID)
            )
        """.trimIndent()

        // Create incidents table
        val createIncidentsTable = """
            CREATE TABLE $TABLE_INCIDENTS (
                $COLUMN_INCIDENT_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_USER_ID INTEGER NOT NULL,
                $COLUMN_INCIDENT_TYPE TEXT NOT NULL,
                $COLUMN_DESCRIPTION TEXT,
                $COLUMN_TIMESTAMP TEXT NOT NULL,
                $COLUMN_LOCATION TEXT,
                FOREIGN KEY($COLUMN_USER_ID) REFERENCES $TABLE_USERS($COLUMN_ID)
            )
        """.trimIndent()

        db.execSQL(createUsersTable)
        db.execSQL(createContactsTable)
        db.execSQL(createIncidentsTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_INCIDENTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CONTACTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    fun addUser(user: User): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NAME, user.name)
            put(COLUMN_EMAIL, user.email)
            put(COLUMN_PASSWORD, user.password)
        }
        return db.insert(TABLE_USERS, null, values)
    }

    fun getUser(email: String, password: String): User? {
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            null,
            "$COLUMN_EMAIL = ? AND $COLUMN_PASSWORD = ?",
            arrayOf(email, password),
            null,
            null,
            null
        )

        return if (cursor.moveToFirst()) {
            User(
                id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)),
                email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)),
                password = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD))
            )
        } else {
            null
        }.also {
            cursor.close()
        }
    }

    fun addContact(contact: Contact): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_USER_ID, contact.userId)
            put(COLUMN_CONTACT_NAME, contact.name)
            put(COLUMN_CONTACT_PHONE, contact.phone)
            put(COLUMN_RELATIONSHIP, contact.relationship)
        }
        return db.insert(TABLE_CONTACTS, null, values)
    }

    fun getContacts(userId: Long): List<Contact> {
        val contacts = mutableListOf<Contact>()
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_CONTACTS,
            null,
            "$COLUMN_USER_ID = ?",
            arrayOf(userId.toString()),
            null,
            null,
            "$COLUMN_CONTACT_NAME ASC"
        )

        with(cursor) {
            while (moveToNext()) {
                contacts.add(
                    Contact(
                        id = getLong(getColumnIndexOrThrow(COLUMN_CONTACT_ID)),
                        userId = getLong(getColumnIndexOrThrow(COLUMN_USER_ID)),
                        name = getString(getColumnIndexOrThrow(COLUMN_CONTACT_NAME)),
                        phone = getString(getColumnIndexOrThrow(COLUMN_CONTACT_PHONE)),
                        relationship = getString(getColumnIndexOrThrow(COLUMN_RELATIONSHIP))
                    )
                )
            }
        }
        cursor.close()
        return contacts
    }

    fun addIncident(incident: Incident): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_USER_ID, incident.userId)
            put(COLUMN_INCIDENT_TYPE, incident.type)
            put(COLUMN_DESCRIPTION, incident.description)
            put(COLUMN_TIMESTAMP, incident.timestamp)
            put(COLUMN_LOCATION, incident.location)
        }
        return db.insert(TABLE_INCIDENTS, null, values)
    }

    fun getIncidents(userId: Long): List<Incident> {
        val incidents = mutableListOf<Incident>()
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_INCIDENTS,
            null,
            "$COLUMN_USER_ID = ?",
            arrayOf(userId.toString()),
            null,
            null,
            "$COLUMN_TIMESTAMP DESC"
        )

        with(cursor) {
            while (moveToNext()) {
                incidents.add(
                    Incident(
                        id = getLong(getColumnIndexOrThrow(COLUMN_INCIDENT_ID)),
                        userId = getLong(getColumnIndexOrThrow(COLUMN_USER_ID)),
                        type = getString(getColumnIndexOrThrow(COLUMN_INCIDENT_TYPE)),
                        description = getString(getColumnIndexOrThrow(COLUMN_DESCRIPTION)),
                        timestamp = getString(getColumnIndexOrThrow(COLUMN_TIMESTAMP)),
                        location = getString(getColumnIndexOrThrow(COLUMN_LOCATION))
                    )
                )
            }
        }
        cursor.close()
        return incidents
    }
}
