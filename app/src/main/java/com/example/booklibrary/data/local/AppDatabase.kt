package com.example.booklibrary.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import com.example.booklibrary.data.dao.BookDao
import com.example.booklibrary.data.dao.BorrowingDao
import com.example.booklibrary.data.dao.CategoryDao
import com.example.booklibrary.data.dao.UserDao
import com.example.booklibrary.data.entity.BookEntity
import com.example.booklibrary.data.entity.BorrowingEntity
import com.example.booklibrary.data.entity.CategoryEntity
import com.example.booklibrary.data.entity.UserEntity

@Database(
    entities = [
        BookEntity::class,
        BorrowingEntity::class,
        CategoryEntity::class,
        UserEntity::class
    ],
    version = 6,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun bookDao(): BookDao
    abstract fun borrowingDao(): BorrowingDao
    abstract fun categoryDao(): CategoryDao
    abstract fun userDao(): UserDao

    companion object {

        private const val SEED_DIR = "database"
        private const val SEED_FILE = "booklibrary_seed.db"

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE books ADD COLUMN coverPath TEXT")
            }
        }
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL(
                    "CREATE TABLE IF NOT EXISTS `categories` " +
                            "(`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL)"
                )
                connection.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_categories_name` " +
                            "ON `categories` (`name`)"
                )
                connection.execSQL(
                    "INSERT OR IGNORE INTO categories (name) SELECT DISTINCT category FROM books"
                )
            }
        }
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL(
                    "CREATE TABLE IF NOT EXISTS `users` (" +
                            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`username` TEXT NOT NULL, " +
                            "`fullName` TEXT NOT NULL, " +
                            "`role` TEXT NOT NULL, " +
                            "`status` TEXT NOT NULL, " +
                            "`nim` TEXT, " +
                            "`email` TEXT, " +
                            "`studyProgram` TEXT, " +
                            "`passwordHash` TEXT NOT NULL, " +
                            "`createdAt` INTEGER NOT NULL)"
                )
                connection.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_users_username` ON `users` (`username`)"
                )
                connection.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_users_nim` ON `users` (`nim`)"
                )
                connection.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_users_email` ON `users` (`email`)"
                )
            }
        }
        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE borrowings ADD COLUMN borrowedAt INTEGER")
                connection.execSQL("ALTER TABLE borrowings ADD COLUMN dueAt INTEGER")
                connection.execSQL(
                    "ALTER TABLE borrowings ADD COLUMN lateDays INTEGER NOT NULL DEFAULT 0"
                )
                connection.execSQL(
                    "ALTER TABLE borrowings ADD COLUMN fineAmount INTEGER NOT NULL DEFAULT 0"
                )
                connection.execSQL("ALTER TABLE borrowings ADD COLUMN finePaidAt INTEGER")
                connection.execSQL(
                    "UPDATE borrowings SET borrowedAt = requestedAt, " +
                            "dueAt = requestedAt + 604800000 WHERE status = 'DISETUJUI'"
                )
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE books ADD COLUMN publisher TEXT")
                connection.execSQL("ALTER TABLE books ADD COLUMN publishYear INTEGER")
                connection.execSQL("ALTER TABLE books ADD COLUMN pages INTEGER")
                connection.execSQL("ALTER TABLE books ADD COLUMN isbn TEXT")
            }
        }

        fun create(context: Context): AppDatabase {
            val appContext = context.applicationContext

            val builder = Room.databaseBuilder(
                appContext,
                AppDatabase::class.java,
                "booklibrary.db"
            ).addMigrations(
                MIGRATION_1_2,
                MIGRATION_2_3,
                MIGRATION_3_4,
                MIGRATION_4_5,
                MIGRATION_5_6
            )

            val hasSeed = appContext.assets.list(SEED_DIR)?.contains(SEED_FILE) == true
            if (hasSeed) {
                builder.createFromAsset("$SEED_DIR/$SEED_FILE")
            }

            return builder.build()
        }
    }
}