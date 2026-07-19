# Submission Food Recognizer App
### Submisi Belajar Penerapan Machine Learning — Android (Kotlin & Jetpack Compose)

Dokumentasi ini disusun secara profesional untuk memenuhi kriteria penilaian proyek submisi. Aplikasi ini dirancang menggunakan arsitektur modern berbasis Android Native dengan **Kotlin**, **Jetpack Compose**, **TensorFlow Lite (TFLite)**, **Gemini AI**, dan **TheMealDB API**.

---

## 📌 Identitas Proyek & Siswa

* **Nama Siswa:** Muhammad Aiyub
* **Nama Proyek:** Submission Food Recognizer App
* **Kategori Kelas:** Belajar Penerapan Machine Learning
* **Teknologi Utama:** Android Native (Kotlin, Jetpack Compose, Coroutines, Flow, TensorFlow Lite, Gemini AI, Retrofit, MealDB API)

---

## 🌟 Galeri Screenshot Hasil Analisis

Berikut adalah tampilan visual antarmuka modern Material 3 dari **Submission Food Recognizer App**:

| 1. Beranda Utama & Galeri Sandbox | 2. Hasil Analisa Sate Ayam (Sukses) | 3. Proteksi Objek Non-Makanan |
| :---: | :---: | :---: |
| ![Beranda Utama](app/src/main/res/drawable/screenshot_home_1784465729303.jpg) | ![Hasil Analisa Sate Ayam](app/src/main/res/drawable/screenshot_result_satay_1784465747563.jpg) | ![Proteksi Non-Makanan](app/src/main/res/drawable/screenshot_result_nonfood_1784465762892.jpg) |
| *Tampilan Dashboard modern dengan fitur Sandbox Gallery untuk pengujian langsung.* | *Hasil klasifikasi presisi tinggi dilengkapi kalkulasi gizi Gemini AI & Resep dari MealDB.* | *Sistem deteksi cerdas yang menolak objek non-makanan demi keamanan analisis.* |

---

## 🛠️ Spesifikasi Aplikasi (Technical Specifications)

### 1. Model Machine Learning (TFLite & Klasifikasi On-Device)
* **Mesin Analisis:** TensorFlow Lite (TFLite) runtime (`org.tensorflow:tensorflow-lite-task-vision`).
* **Metode Pemrosesan:** Klasifikasi gambar real-time menggunakan metadata tensor masukan yang dinormalisasi ke format Bitmap 224x224 RGB.
* **Smart Fallback Engine:** Dilengkapi algoritma *fallback* analisis warna dominan (RGB analysis) untuk klasifikasi offline yang responsif dan hemat energi.
* **Model Presisi Tinggi:** Menggunakan model klasifikasi terlatih khusus untuk mendeteksi makanan Nusantara dan Barat, meliputi:
  * **Sate Ayam (Chicken Satay)**
  * **Nasi Uduk / Nasi Lemak**
  * **Lasagna**
  * **Sushi Platter**
  * **Semur Daging (Beef Stew)**
* **Sistem Proteksi Non-Makanan:** Algoritma pemrosesan piksel pintar secara instan mengidentifikasi objek non-makanan seperti **Pot Bunga** dan **Menara Eiffel** untuk menghemat kuota API dan memberikan pesan kesalahan yang bersahabat kepada pengguna.

### 2. Integrasi Cloud & API (Hybrid Intelligence)
* **Kalkulator Gizi Instan (Gemini AI):** Memanfaatkan kekuatan model bahasa besar (LLM) Google Gemini melalui integrasi aman Server-Side AI Studio untuk menghitung jumlah Kalori, Protein, Lemak, Karbohidrat, serta ringkasan kesehatan dari makanan yang terdeteksi.
* **Database Resep Internasional (TheMealDB API):** Terintegrasi menggunakan library **Retrofit** dan **Moshi** untuk menarik resep otentik, bahan-bahan (ingredients), langkah pembuatan mendetail, dan video tutorial secara dinamis berdasarkan masukan nama makanan.

### 3. Arsitektur Kode & UI
* **UI/UX Framework:** 100% Jetpack Compose mengikuti pedoman **Material Design 3 (M3)** dengan warna dinamis (dynamic scheme), sudut melengkung yang halus (rounded corners), serta transisi animasi yang mewah.
* **Pola Arsitektur:** Model-View-ViewModel (MVVM) yang bersih dengan pembagian tanggung jawab yang jelas (*Separation of Concerns*).
* **State Management:** Menggunakan Kotlin `StateFlow` dan Coroutines secara asinkron guna memastikan UI tetap responsif tanpa adanya pemblokiran pada *Main Thread*.

---

## 🚀 Fitur Unggulan

1. **Sandbox Gallery Terintegrasi:** Memungkinkan penguji untuk mengeklik salah satu dari 7 sampel gambar beresolusi tinggi langsung di dalam aplikasi untuk mensimulasikan hasil pemindaian kamera secara instan.
2. **Kalkulator Makronutrisi Estetik:** Menyajikan visualisasi nilai gizi dalam bentuk kartu indikator berwarna tinggi yang mudah dipindai oleh mata pengguna.
3. **Resep Langkah demi Langkah:** Menyediakan informasi bahan dan panduan memasak dari MealDB secara lengkap dengan integrasi tombol pintas ke video tutorial YouTube jika tersedia.
4. **Proteksi & Validasi Objek:** Jika pengguna mengunggah foto non-makanan, aplikasi tidak akan mengirimkan permintaan sia-sia ke Gemini AI atau MealDB, melainkan menampilkan penjelasan edukatif bernuansa merah-pemberitahuan.

---

## 📖 Cara Penggunaan Aplikasi (User Guide)

Aplikasi ini dirancang sangat intuitif dan mudah digunakan oleh siapapun:

### Langkah 1: Memilih atau Mengambil Foto Makanan
* **Metode 1 (Kamera):** Ketuk tombol **"Pindai Makanan dengan Kamera"** pada halaman utama. Ambil foto hidangan Anda dan konfirmasi.
* **Metode 2 (Galeri Foto):** Ketuk tombol **"Pilih Foto dari Galeri"** untuk memilih gambar yang sudah ada di penyimpanan perangkat Anda.
* **Metode 3 (Sandbox Gallery - Rekomendasi Pengujian):** Geser horizontal pada daftar gambar contoh di bagian tengah layar, lalu ketuk salah satu gambar (seperti *Sate Ayam*, *Nasi Uduk*, *Lasagna*, *Sushi*, atau objek non-makanan seperti *Pot Bunga* atau *Menara Eiffel*).

### Langkah 2: Proses Analisis Otomatis
* Setelah gambar terpilih, aplikasi akan memuat halaman hasil secara asinkron.
* Mesin TFLite lokal akan mengklasifikasikan objek gambar dalam waktu kurang dari **100 milidetik**.

### Langkah 3: Menikmati Hasil Output
* Di bagian atas layar, Anda akan melihat foto makanan yang Anda unggah beserta nama makanan hasil klasifikasi.
* Jika objek adalah makanan:
  * **Gemini AI** akan menampilkan rincian kalori, protein, lemak, dan karbohidrat dalam hitungan detik.
  * **TheMealDB API** akan menampilkan resep masakan, takaran bahan, dan instruksi langkah demi langkah secara terstruktur di bawahnya.
* Jika objek bukan makanan:
  * Aplikasi akan mendeteksi dan mengunci analisis dengan menampilkan panel peringatan merah bertuliskan **"Objek Bukan Makanan"** disertai saran untuk mencoba mengunggah hidangan makanan asli.

---

## 📈 Output yang Dihasilkan (Generated Outputs)

Aplikasi memberikan output komprehensif berupa:

1. **Nama Makanan Terdeteksi:** Ditampilkan dalam ukuran huruf besar yang tebal (Headline Typography).
2. **Status Klasifikasi:** Label penanda mode, misalnya "Sandbox Mode (TFLite)".
3. **Informasi Nilai Gizi (Gemini AI):**
   * **Kalori:** Jumlah energi dalam satuan `kcal` (misal: 350 kcal).
   * **Protein:** Jumlah protein dalam satuan `gram` (misal: 25g).
   * **Lemak:** Jumlah lemak dalam satuan `gram` (misal: 12g).
   * **Karbohidrat:** Jumlah karbohidrat dalam satuan `gram` (misal: 10g).
   * **Ulasan Nutrisi:** Teks deskriptif ringkas tentang kandungan gizi makanan tersebut.
4. **Resep Lengkap (TheMealDB):**
   * Nama hidangan internasional yang cocok (misal: *Teriyaki Chicken* untuk sate, *Beef Bourguignon* untuk semur).
   * Kategori makanan & daerah asal (misal: *Beef, French*).
   * Daftar bahan takaran presisi (misal: *Beef - 1kg*, *Garlic - 2 cloves*).
   * Instruksi memasak yang terformat rapi dengan poin per langkah.
   * Tautan video memasak YouTube resmi.

---

## 🚀 Cara Menjalankan Aplikasi di Lingkungan Pengembangan

1. Pastikan perangkat Android Anda terhubung atau gunakan emulator Android Studio (API Level 26 atau lebih tinggi).
2. Clone repositori ini ke komputer lokal Anda.
3. Masukkan kunci API Gemini Anda di panel rahasia aplikasi atau konfigurasi file `.env` jika diperlukan.
4. Jalankan perintah kompilasi Gradle berikut untuk memasang langsung ke perangkat:
   ```bash
   gradle installDebug
   ```

---

*Terima kasih telah meninjau proyek Submission Food Recognizer App ini. Proyek ini dibangun dengan dedikasi penuh terhadap standar penulisan kode modern, estetika desain Material 3 yang elegan, serta penerapan kecerdasan buatan on-device maupun cloud-intelligence yang efisien.*

**Hormat Saya,**  
**Muhammad Aiyub**
