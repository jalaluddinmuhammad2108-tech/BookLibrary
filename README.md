# BookLibrary

## Nama Proyek
**BookLibrary – Aplikasi Manajemen Perpustakaan Berbasis Android**

## Deskripsi
BookLibrary merupakan aplikasi perpustakaan berbasis Android yang dirancang untuk memudahkan mahasiswa dalam mencari dan meminjam buku, serta membantu petugas dalam mengelola koleksi buku, kategori, anggota, dan aktivitas peminjaman.

Aplikasi ini dikembangkan menggunakan Kotlin dan Jetpack Compose dengan arsitektur MVVM serta Room Database sebagai penyimpanan data lokal.

## Fitur Aplikasi

### Mahasiswa
- Registrasi akun anggota perpustakaan.
- Login dan logout.
- Melihat dan mencari koleksi buku.
- Memfilter buku berdasarkan kategori.
- Melihat detail informasi buku.
- Mengajukan peminjaman buku.
- Melihat riwayat peminjaman.
- Melihat status keanggotaan dan informasi profil.

### Petugas
- Login sebagai petugas.
- Melihat dashboard petugas.
- Mengelola data buku (tambah, ubah, dan hapus).
- Mengelola kategori buku.
- Memverifikasi pendaftaran anggota.
- Mengaktifkan dan menonaktifkan anggota.
- Mengelola permintaan peminjaman (menyetujui atau menolak).
- Memproses pengembalian buku.
- Mengelola batas waktu peminjaman dan denda keterlambatan.

## Teknologi yang Digunakan
- **Bahasa pemrograman:** Kotlin
- **UI Framework:** Jetpack Compose
- **Desain UI:** Material 3
- **Arsitektur:** MVVM (Model-View-ViewModel)
- **Database:** Room Database
- **Navigasi:** Navigation Compose
- **IDE:** Android Studio
- **Version Control:** Git dan GitHub

## Cara Menjalankan

### Melalui Android Studio
1. Clone repository:
   ```bash
   git clone https://github.com/jalaluddinmuhammad2108-tech/BookLibrary.git
   ```
2. Buka Android Studio.
3. Pilih **Open** dan arahkan ke folder proyek BookLibrary.
4. Tunggu proses Gradle Sync hingga selesai.
5. Hubungkan perangkat Android atau jalankan emulator.
6. Klik tombol **Run** untuk menjalankan aplikasi.

### Instalasi APK
1. Unduh file APK yang disediakan.
2. Pindahkan APK ke perangkat Android.
3. Buka file APK dan izinkan instalasi dari sumber yang diperlukan.
4. Selesaikan instalasi, kemudian jalankan BookLibrary.
5. Gunakan salah satu akun demo untuk login.

## Akun Demo Login

Gunakan akun berikut untuk mencoba aplikasi BookLibrary.

### 1. Akun Mahasiswa

| Keterangan | Informasi     |
|---|---------------|
| Role | Mahasiswa     |
| NIM / Username | `[mahasiswa]` |
| Password | `[123456]`    |

### 2. Akun Petugas

| Keterangan | Informasi    |
|---|--------------|
| Role | Petugas      |
| Username | `[Petugas]`  |
| Password | `[admin123]` |

**Catatan:** Akun di atas merupakan akun demonstrasi. Jika ingin membuat akun baru, bisa membuat di halaman login dan beralih ke register.


## Repository

[BookLibrary – GitHub](https://github.com/jalaluddinmuhammad2108-tech/BookLibrary)
