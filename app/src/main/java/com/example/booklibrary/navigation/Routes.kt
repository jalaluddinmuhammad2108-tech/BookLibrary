package com.example.booklibrary.navigation

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val STUDENT_HOME = "student_home"
    const val STAFF_HOME = "staff_home"
    const val CATALOG = "catalog"
    const val BORROWING = "borrowing"
    const val HISTORY = "history"
    const val PROFILE = "profile"
    const val MANAGE_BOOKS = "manage_books"
    const val MANAGE_CATEGORIES = "manage_categories"
    const val VERIFY_MEMBERS = "verify_members"

    const val BOOK_ID_ARG = "bookId"
    const val BOOK_DETAIL = "book_detail/{$BOOK_ID_ARG}"

    fun bookDetail(bookId: Int) = "book_detail/$bookId"
}