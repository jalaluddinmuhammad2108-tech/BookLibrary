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
import com.example.booklibrary.data.entity.BookEntity
import com.example.booklibrary.data.entity.BorrowingEntity
import com.example.booklibrary.data.entity.CategoryEntity

@Database(
    entities = [BookEntity::class, BorrowingEntity::class, CategoryEntity::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun bookDao(): BookDao
    abstract fun borrowingDao(): BorrowingDao
    abstract fun categoryDao(): CategoryDao

    companion object {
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

        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "booklibrary.db"
            )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .build()
    }
}