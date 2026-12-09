package com.example.booklibrary.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.booklibrary.model.Book

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val author: String,
    val category: String,
    val description: String,
    val coverColor: Long,
    val stock: Int,
    val coverPath: String? = null,
    val publisher: String? = null,
    val publishYear: Int? = null,
    val pages: Int? = null,
    val isbn: String? = null
) {
    fun toModel() = Book(
        id = id,
        title = title,
        author = author,
        category = category,
        description = description,
        coverColor = coverColor,
        stock = stock,
        coverPath = coverPath,
        publisher = publisher,
        publishYear = publishYear,
        pages = pages,
        isbn = isbn
    )
}