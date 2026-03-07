package com.hairdensity.tracker.data.local.db.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // 1. Create sessions table
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS sessions (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                profile_id INTEGER NOT NULL,
                timestamp INTEGER NOT NULL,
                notes TEXT,
                FOREIGN KEY (profile_id) REFERENCES user_profile(id) ON DELETE CASCADE
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS index_sessions_profile_id ON sessions(profile_id)")

        // 2. Create skin_measurements table
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS skin_measurements (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                profile_id INTEGER NOT NULL,
                photo_path TEXT NOT NULL,
                skin_type TEXT,
                condition_score REAL NOT NULL DEFAULT 0.0,
                confidence TEXT NOT NULL DEFAULT 'LOW',
                timestamp INTEGER NOT NULL,
                notes TEXT,
                FOREIGN KEY (profile_id) REFERENCES user_profile(id) ON DELETE CASCADE
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS index_skin_measurements_profile_id ON skin_measurements(profile_id)")

        // 3. Recreate user_profile to remove singleton constraint and add isActive
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS user_profile_new (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                gender TEXT NOT NULL,
                age INTEGER NOT NULL,
                treatment_start_date INTEGER NOT NULL,
                treatment_type TEXT,
                hair_color TEXT NOT NULL DEFAULT 'BLACK',
                is_active INTEGER NOT NULL DEFAULT 1,
                name TEXT NOT NULL DEFAULT '',
                created_at INTEGER NOT NULL
            )
        """.trimIndent())
        // Copy existing data — the single profile gets id=1, isActive=true
        db.execSQL("""
            INSERT INTO user_profile_new (id, gender, age, treatment_start_date, treatment_type, hair_color, is_active, name, created_at)
            SELECT id, gender, age, treatment_start_date, treatment_type, hair_color, 1, '', created_at
            FROM user_profile
        """.trimIndent())
        db.execSQL("DROP TABLE user_profile")
        db.execSQL("ALTER TABLE user_profile_new RENAME TO user_profile")

        // 4. Recreate measurements with profileId, sessionId, photoAngle
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS measurements_new (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                profile_id INTEGER NOT NULL DEFAULT 1,
                session_id INTEGER,
                photo_angle TEXT NOT NULL DEFAULT 'CROWN',
                photo_path TEXT NOT NULL,
                density_percentage REAL NOT NULL,
                hair_pixels INTEGER NOT NULL,
                total_pixels INTEGER NOT NULL,
                confidence TEXT NOT NULL,
                timestamp INTEGER NOT NULL,
                notes TEXT,
                is_cloud_analyzed INTEGER NOT NULL DEFAULT 0,
                cloud_analysis_text TEXT,
                FOREIGN KEY (profile_id) REFERENCES user_profile(id) ON DELETE CASCADE,
                FOREIGN KEY (session_id) REFERENCES sessions(id) ON DELETE SET NULL
            )
        """.trimIndent())
        // Copy existing measurements — all belong to profile 1, no session, CROWN angle
        db.execSQL("""
            INSERT INTO measurements_new (id, profile_id, session_id, photo_angle, photo_path, density_percentage, hair_pixels, total_pixels, confidence, timestamp, notes, is_cloud_analyzed, cloud_analysis_text)
            SELECT id, 1, NULL, 'CROWN', photo_path, density_percentage, hair_pixels, total_pixels, confidence, timestamp, notes, is_cloud_analyzed, cloud_analysis_text
            FROM measurements
        """.trimIndent())
        db.execSQL("DROP TABLE measurements")
        db.execSQL("ALTER TABLE measurements_new RENAME TO measurements")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_measurements_profile_id ON measurements(profile_id)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_measurements_session_id ON measurements(session_id)")
    }
}
