package com.example.booklibrary.data.repository

import com.example.booklibrary.model.Book
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class BookRepository {

    private val _books = MutableStateFlow(dummyBooks())
    val books: StateFlow<List<Book>> = _books.asStateFlow()

    fun findById(id: Int): Book? = _books.value.firstOrNull { it.id == id }

    fun decreaseStock(id: Int): Boolean {
        val book = findById(id) ?: return false
        if (book.stock <= 0) return false
        _books.update { list ->
            list.map { if (it.id == id) it.copy(stock = it.stock - 1) else it }
        }
        return true
    }

    private fun dummyBooks(): List<Book> = listOf(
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
        ),
        Book(
            id = 6,
            title = "Bumi Manusia",
            author = "Pramoedya Ananta Toer",
            category = "Novel",
            description = "Kisah Minke, pribumi terpelajar di masa kolonial Hindia Belanda, " +
                    "yang berhadapan dengan ketidakadilan dan menemukan cinta serta jati dirinya.",
            coverColor = 0xFF4E342E,
            stock = 3
        ),
        Book(
            id = 7,
            title = "Sapiens",
            author = "Yuval Noah Harari",
            category = "Sejarah",
            description = "Ringkasan perjalanan umat manusia dari zaman purba hingga era modern " +
                    "dan bagaimana kita membentuk dunia yang kita tinggali.",
            coverColor = 0xFFEF6C00,
            stock = 2
        ),
        Book(
            id = 8,
            title = "Clean Code",
            author = "Robert C. Martin",
            category = "Teknologi",
            description = "Buku tentang cara menulis kode program yang rapi, mudah dibaca, " +
                    "dan mudah dirawat oleh seluruh anggota tim.",
            coverColor = 0xFF37474F,
            stock = 0
        ),
        Book(
            id = 9,
            title = "The Pragmatic Programmer",
            author = "Andrew Hunt dan David Thomas",
            category = "Teknologi",
            description = "Kumpulan kiat praktis untuk menjadi programmer yang lebih efektif, " +
                    "dari cara berpikir hingga kebiasaan kerja sehari-hari.",
            coverColor = 0xFF0277BD,
            stock = 4
        ),
        Book(
            id = 10,
            title = "Rich Dad Poor Dad",
            author = "Robert T. Kiyosaki",
            category = "Bisnis",
            description = "Perbandingan dua cara pandang tentang uang dari dua sosok ayah, " +
                    "yang mengajarkan dasar literasi keuangan dan investasi.",
            coverColor = 0xFFAD1457,
            stock = 1
        )
    )
}