# TikrarTime ⏱️📖

**TikrarTime** adalah aplikasi utilitas Android sederhana yang dirancang sebagai teman setia para penghafal Al-Quran (Hufaz). Aplikasi ini menyediakan *Floating Timer* (Stopwatch & Countdown) yang berjalan di atas aplikasi lain (Overlay), memungkinkan pengguna untuk melakukan *Ziyadah* (menambah hafalan) atau *Murajaah* (mengulang hafalan) sambil tetap membuka aplikasi Quran Digital atau PDF di perangkat yang sama.

## ✨ Fitur Utama

* **Floating Overlay Timer**
    * Timer melayang yang dapat dipindah-pindah.
    * Fitur "Magnet" (Snap-to-edge) agar bola menempel rapi di sisi layar.
    * Mode *minimized* agar tidak menutupi teks ayat.
* **Mode Timer Ganda**
    * **Stopwatch:** Menghitung durasi hafalan tanpa batas waktu.
    * **Countdown:** Hitung mundur dengan alarm suara dan visual (berkedip) saat waktu habis.
* **Manajemen Riwayat**
    * Menyimpan log aktivitas hafalan secara lokal.
    * **Edit & Hapus:** Tekan tahan (*long press*) pada item riwayat untuk mengubah catatan atau menghapus sesi.
* **Gamifikasi Sederhana**
    * Sistem XP (Poin) berdasarkan durasi dan jumlah pengulangan.
    * *Daily Streak* untuk menjaga konsistensi harian.
* **Share Card**
    * Bagikan pencapaian statistik ke media sosial dalam format gambar yang rapi.

## 🛠️ Teknologi

Aplikasi ini dibangun menggunakan teknologi Android modern:

* **Bahasa:** Kotlin
* **UI Toolkit:** Jetpack Compose
* **Arsitektur:** MVVM (Model-View-ViewModel)
* **Background Process:** Android Foreground Service
* **Local Data:** SharedPreferences (dengan manajemen CSV sederhana)

## 📥 Instalasi

1.  Buka tab [Releases](../../releases) di repository ini.
2.  Unduh file `.apk` versi terbaru (misalnya `TikrarTime-v1.0.0.apk`).
3.  Install di perangkat Android Anda.
4.  **Penting:** Saat pertama kali dibuka, berikan izin **"Display Over Other Apps"** (Tampilkan di atas aplikasi lain) agar fitur overlay dapat berfungsi.
## 📄 Lisensi

Proyek ini dilisensikan di bawah [MIT License](LICENSE).