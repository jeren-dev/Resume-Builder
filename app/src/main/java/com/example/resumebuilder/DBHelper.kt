package com.example.resumebuilder

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Data Class to hold individual resume records cleanly for your Composables
data class ResumeModel(
    val id: Int,
    val userId: Int,
    val template: String,
    val photo: String,
    val name: String,
    val email: String,
    val phone: String,
    val location: String,
    val objective: String,
    val education: String,
    val skills: String,
    val experience: String,
    val projects: String,
    val certificates: String,
    val achievements: String,
    val languages: String,
    val hobbies: String,
    val createdDate: String
)

class DBHelper(context: Context) : SQLiteOpenHelper(context, "ResumeBuilder.db", null, 3) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                email TEXT UNIQUE NOT NULL,
                password TEXT NOT NULL
            )
            """
        )

        db.execSQL(
            """
            CREATE TABLE session (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER,
                name TEXT,
                email TEXT
            )
            """
        )

        db.execSQL(
            """
            CREATE TABLE resumes (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER,
                template TEXT,
                photo TEXT,
                name TEXT,
                email TEXT,
                phone TEXT,
                location TEXT,
                objective TEXT,
                education TEXT,
                skills TEXT,
                experience TEXT,
                projects TEXT,
                certificates TEXT,
                achievements TEXT,
                languages TEXT,
                hobbies TEXT,
                created_date TEXT
            )
            """
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS users")
        db.execSQL("DROP TABLE IF EXISTS session")
        db.execSQL("DROP TABLE IF EXISTS resumes")
        onCreate(db)
    }

    fun checkLogin(): Boolean {
        val cursor = readableDatabase.rawQuery("SELECT 1 FROM session LIMIT 1", null)
        val hasSession = cursor.moveToFirst()
        cursor.close()
        return hasSession
    }

    fun getUserName(): String {
        val cursor = readableDatabase.rawQuery("SELECT name FROM session LIMIT 1", null)
        var name = "Guest"
        if (cursor.moveToFirst()) {
            name = cursor.getString(0) ?: "Guest"
        }
        cursor.close()
        return name
    }

    fun getUserId(): Int {
        val cursor = readableDatabase.rawQuery("SELECT user_id FROM session LIMIT 1", null)
        var id = 0
        if (cursor.moveToFirst()) {
            id = cursor.getInt(0)
        }
        cursor.close()
        return id
    }

    fun logout() {
        writableDatabase.use { db ->
            db.delete("session", null, null)
        }
    }

    fun saveResume(
        template: String,
        photo: String,
        name: String,
        email: String,
        phone: String,
        location: String,
        objective: String,
        education: String,
        skills: String,
        experience: String,
        projects: String,
        certificates: String,
        achievements: String,
        languages: String,
        hobbies: String
    ) {
        val cv = ContentValues().apply {
            put("user_id", getUserId())
            put("template", template)
            put("photo", photo)
            put("name", name)
            put("email", email)
            put("phone", phone)
            put("location", location)
            put("objective", objective)
            put("education", education)
            put("skills", skills)
            put("experience", experience)
            put("projects", projects)
            put("certificates", certificates)
            put("achievements", achievements)
            put("languages", languages)
            put("hobbies", hobbies)
            put("created_date", SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault()).format(Date()))
        }

        writableDatabase.use { db ->
            db.insert("resumes", null, cv)
        }
    }

    // --- FETCH ALL SAVED RESUMES FOR THE LOGGED-IN USER ---
    fun getUserResumes(): List<ResumeModel> {
        val list = mutableListOf<ResumeModel>()
        val userId = getUserId()

        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM resumes WHERE user_id = ? ORDER BY id DESC", arrayOf(userId.toString()))

        if (cursor.moveToFirst()) {
            do {
                val resume = ResumeModel(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    userId = cursor.getInt(cursor.getColumnIndexOrThrow("user_id")),
                    template = cursor.getString(cursor.getColumnIndexOrThrow("template")) ?: "",
                    photo = cursor.getString(cursor.getColumnIndexOrThrow("photo")) ?: "",
                    name = cursor.getString(cursor.getColumnIndexOrThrow("name")) ?: "",
                    email = cursor.getString(cursor.getColumnIndexOrThrow("email")) ?: "",
                    phone = cursor.getString(cursor.getColumnIndexOrThrow("phone")) ?: "",
                    location = cursor.getString(cursor.getColumnIndexOrThrow("location")) ?: "",
                    objective = cursor.getString(cursor.getColumnIndexOrThrow("objective")) ?: "",
                    education = cursor.getString(cursor.getColumnIndexOrThrow("education")) ?: "",
                    skills = cursor.getString(cursor.getColumnIndexOrThrow("skills")) ?: "",
                    experience = cursor.getString(cursor.getColumnIndexOrThrow("experience")) ?: "",
                    projects = cursor.getString(cursor.getColumnIndexOrThrow("projects")) ?: "",
                    certificates = cursor.getString(cursor.getColumnIndexOrThrow("certificates")) ?: "",
                    achievements = cursor.getString(cursor.getColumnIndexOrThrow("achievements")) ?: "",
                    languages = cursor.getString(cursor.getColumnIndexOrThrow("languages")) ?: "",
                    hobbies = cursor.getString(cursor.getColumnIndexOrThrow("hobbies")) ?: "",
                    createdDate = cursor.getString(cursor.getColumnIndexOrThrow("created_date")) ?: ""
                )
                list.add(resume)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    // --- DELETE A SPECIFIC RESUME RECORD ---
    fun deleteResume(resumeId: Int): Boolean {
        val db = writableDatabase
        val result = db.delete("resumes", "id = ?", arrayOf(resumeId.toString()))
        return result > 0
    }
}