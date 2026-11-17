package com.example.booklibrary.data.repository

import com.example.booklibrary.model.Book

object SampleBooks {

    val all: List<Book> = listOf(
        Book(
            id = 1,
            title = "Laskar Pelangi",
            author = "Andrea Hirata",
            category = "Novel",
            description = "Kisah sepuluh anak dari keluarga sederhana di Belitung yang bersekolah " +
                    "di SD Muhammadiyah dengan segala keterbatasan, namun penuh semangat dan mimpi.",
            coverColor = 0xFFE65100,
            stock = 5
        ),
        Book(
            id = 2,
            title = "Bumi",
            author = "Tere Liye",
            category = "Fantasi",
            description = "Raib, gadis biasa yang ternyata bisa menghilang, menemukan bahwa ada " +
                    "dunia paralel dengan petualangan dan rahasia yang menunggunya.",
            coverColor = 0xFF1565C0,
            stock = 3
        ),
        Book(
            id = 3,
            title = "Negeri 5 Menara",
            author = "Ahmad Fuadi",
            category = "Novel",
            description = "Perjalanan enam santri di Pondok Madani yang belajar arti kerja keras " +
                    "dan keyakinan lewat mantra \"man jadda wajada\".",
            coverColor = 0xFF2E7D32,
            stock = 0
        ),
        Book(
            id = 4,
            title = "Atomic Habits",
            author = "James Clear",
            category = "Pengembangan Diri",
            description = "Panduan praktis membangun kebiasaan baik dan menghilangkan kebiasaan " +
                    "buruk lewat perubahan kecil yang konsisten.",
            coverColor = 0xFF6A1B9A,
            stock = 4
        ),
        Book(
            id = 5,
            title = "Filosofi Teras",
            author = "Henry Manampiring",
            category = "Filsafat",
            description = "Pengantar filsafat Stoa untuk kehidupan modern, membantu mengelola " +
                    "emosi dan fokus pada hal yang bisa kita kendalikan.",
            coverColor = 0xFF00695C,
            stock = 2
        )
    )
    fun findById(id: Int): Book? = all.firstOrNull { it.id == id }
}