package com.example.booklibrary.model

data class Book(
    val id: Int,
    val title: String,
    val author: String,
    val category: String,
    val description: String,
    val coverColor: Long,
    val stock: Int,
    val coverPath: String? = null
) {
    val isAvailable: Boolean get() = stock > 0
}