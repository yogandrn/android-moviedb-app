# Movie App

Aplikasi film Android native (Kotlin) untuk technical test. Menampilkan daftar film populer dengan infinite scroll, pencarian lokal, detail film lengkap dengan trailer YouTube, dan tetap bisa dipakai saat koneksi internet bermasalah berkat cache lokal.

- **Package:** `id.my.andrianation.movie`
- **minSdk:** 23 | **compileSdk / targetSdk:** 36
- **Bahasa UI:** English (semua teks ada di `strings.xml`)
- **Tema:** dark mode, biru gelap dengan aksen pink keunguan (Material 3)
- **File Apk:** ([app-release.apk](https://github.com/yogandrn/android-moviedb-app/raw/refs/heads/main/app-release.apk))

## Fitur

### Main Screen

- Grid poster film dengan jumlah kolom menyesuaikan lebar layar: `max(2, lebarLayarDp / 160)`.
- **Infinite scroll**: halaman berikutnya dimuat saat tersisa 6 item sebelum akhir daftar. Footer menampilkan indikator loading, atau pesan error dengan tombol Retry jika gagal. Daftar yang sudah tampil tidak hilang.
- **Pencarian lokal**: minimal 3 karakter, debounce 250 ms, tidak membedakan huruf besar/kecil, dan hanya mencari film yang sudah tersimpan di database.
- State lengkap: loading, daftar, kosong ("No movies found"), dan error (tanpa koneksi, internet tak terjangkau, HTTP, umum) dengan tombol Retry.
- Banner "Showing offline data" saat data berasal dari cache.

### Movie Info Screen

- Backdrop, poster (shared element transition dari grid), judul, judul asli (jika berbeda), dan tagline.
- Rating dan jumlah vote, durasi, tanggal rilis, status, badge 18+ untuk film dewasa.
- Chip genre dan overview.
- **Trailer YouTube** diputar langsung di halaman. Jika ada lebih dari satu video, bisa berganti lewat daftar horizontal.
- Detail tambahan: popularity, bahasa, negara, budget, revenue, link homepage dan IMDb, collection, serta production companies.
- **Reviews**: menampilkan 3 review terbaru. Tombol **See all** di samping judul "Reviews" membuka layar baru berisi seluruh review yang diterima. Review panjang bisa dibuka dengan "Read more".

### Layar Reviews

- Daftar review dari satu halaman respons API, diurutkan dari yang terbaru.

## Alur aplikasi

1. Aplikasi dibuka, `MainActivity` memuat halaman 1 film populer.
2. Setiap respons sukses disimpan ke Room.
3. Scroll mendekati akhir daftar, halaman berikutnya dimuat dan ditambahkan ke daftar.
4. Mengetik di kolom search, hasil diambil dari Room, bukan dari API.
5. Tap sebuah film, `DetailActivity` terbuka dengan poster dan judul langsung tampil. Detail lengkap dimuat di belakangnya.
6. Tap **See all** di bagian Reviews, `ReviewsActivity` terbuka.

## Perilaku offline dan cache

| Kondisi                                                    | Yang terjadi                                                                             |
| ---------------------------------------------------------- | ---------------------------------------------------------------------------------------- |
| Tidak ada jaringan sama sekali                             | Error "No network connection" + Retry. Cache **tidak** ditampilkan (sesuai requirement). |
| Request sukses                                             | Data disimpan ke Room lalu ditampilkan.                                                  |
| Terhubung tetapi timeout / host tidak ditemukan, cache ada | Menampilkan cache + banner "Showing offline data".                                       |
| Timeout / host tidak ditemukan, cache kosong               | Error "Can't reach the internet" + Retry.                                                |
| Error HTTP (4xx/5xx)                                       | Error dengan kode HTTP + Retry, tanpa fallback cache.                                    |

Aturan cache:

- Halaman 1 yang sukses **mengganti** seluruh cache daftar (dalam satu transaksi), sehingga cache selalu mencerminkan sesi online terakhir.
- Halaman 2 dan seterusnya ditambahkan ke cache.
- Detail film disimpan sebagai JSON utuh per film, dan hanya film yang pernah dibuka dengan sukses yang punya cache detail.
- Tidak ada masa kedaluwarsa cache.
- Trailer tidak diputar saat data berasal dari cache. Sebagai gantinya muncul teks "Trailer unavailable offline".

## Arsitektur

MVVM dengan pemisahan UI layer dan data layer. Tidak ada domain layer terpisah dan tidak ada use case. Model berada di `data/model`, dan `MovieRepository` berupa class konkret tanpa interface.

```
View (Activity)
  └─ ViewModel ── StateFlow<UiState>
        └─ MovieRepository
              ├─ ApiClient (Retrofit + OkHttp) ──> jaringan
              └─ MovieDao (Room)               ──> cache lokal
```

Keputusan desain:

- **Dependency injection manual.** Tidak ada Hilt/Koin dan tidak ada container. Setiap Activity membuat `MovieRepository` sendiri dan memberikannya ke ViewModel lewat factory (`MainViewModelFactory`, `DetailViewModelFactory`). `MovieDatabase` dibuat sebagai singleton lewat `getInstance()` supaya hanya ada satu instance Room per proses.
- **Pagination manual**, bukan Paging 3. ViewModel menyimpan halaman terakhir dan memuat halaman berikutnya.
- **XML Views + ViewBinding**, bukan Compose.
- **Dua Activity utama + satu Activity review**, tanpa Navigation Component.
- **Deteksi "tidak ada jaringan"** memakai `NET_CAPABILITY_INTERNET`, bukan `VALIDATED`. Jaringan yang tersambung tetapi timeout harus jatuh ke cache, bukan dianggap offline.
- **Font** diatur lewat satu style dasar `TextAppearance.App.Base` di `type.xml`. Untuk mengganti font, ubah satu baris di sana.

## Struktur proyek

```
id.my.andrianation.movie
├─ data/
│   ├─ local/               MovieDatabase, MovieDao, MovieEntity
│   ├─ model/               Movie, MovieDetail
│   ├─ remote/              MovieDto, MovieDetailDto (DTO respons API)
│   ├─ repository/          MovieRepository (class konkret, tanpa interface)
│   └─ retrofit/            ApiConfig (termasuk class error), ApiClient
├─ ui/
│   ├─ common/              GlideExt, ImageUrl, ViewExt
│   ├─ detail/              DetailActivity, DetailUiState, DetailViewModel,
│   │                       DetailViewModelFactory, ReviewAdapter,
│   │                       ReviewsActivity, VideoAdapter
│   └─ main/                MainActivity, MainUiState, MainViewModel,
│                           MainViewModelFactory, MovieAdapter
└─ utils/                   ConnectivityChecker, ErrorMapper, Formatter, Mapper
```

## Dependency

Sumber kebenaran versi adalah `gradle/libs.versions.toml`. Tabel di bawah mengikuti isi file tersebut.

### Build tooling

| Nama                  | Versi  | Fungsi                                                               |
| --------------------- | ------ | -------------------------------------------------------------------- |
| Android Gradle Plugin | 9.0.1  | Build Android. Kotlin sudah built-in, tanpa plugin `kotlin-android`. |
| KSP                   | 2.3.10 | Menjalankan compiler Room.                                           |

### UI

| Nama                | Versi  | Fungsi                                                         |
| ------------------- | ------ | -------------------------------------------------------------- |
| Material Components | 1.13.0 | Tema Material 3, chip, tombol, progress indicator, text field. |
| AppCompat           | 1.7.1  | Basis Activity dan toolbar.                                    |
| ConstraintLayout    | 2.2.1  | Layout kartu film (rasio poster 2:3).                          |
| RecyclerView        | 1.4.0  | Grid film, daftar review, daftar video.                        |
| Activity KTX        | 1.11.0 | `viewModels()` dan `enableEdgeToEdge()`.                       |
| Core KTX            | 1.17.0 | Ekstensi Kotlin untuk view dan URI.                            |

### Arsitektur dan async

| Nama                              | Versi  | Fungsi                                               |
| --------------------------------- | ------ | ---------------------------------------------------- |
| Lifecycle ViewModel + Runtime KTX | 2.9.4  | `ViewModel`, `viewModelScope`, `repeatOnLifecycle`.  |
| Kotlinx Coroutines Android        | 1.10.2 | Coroutines dan Flow (debounce pencarian, StateFlow). |

### Network

| Nama                       | Versi | Fungsi                                                          |
| -------------------------- | ----- | --------------------------------------------------------------- |
| Retrofit                   | 3.0.0 | Klien REST dengan fungsi `suspend`.                             |
| Retrofit Converter Gson    | 3.0.0 | Parsing JSON ke DTO. Gson juga dipakai untuk cache detail.      |
| OkHttp                     | 5.3.1 | HTTP client, timeout 30 detik, header Bearer.                   |
| OkHttp Logging Interceptor | 5.3.1 | Log request hanya di debug, header Authorization disembunyikan. |

### Penyimpanan lokal

| Nama                          | Versi | Fungsi                                      |
| ----------------------------- | ----- | ------------------------------------------- |
| Room (runtime, ktx, compiler) | 2.8.5 | Database cache daftar film dan detail film. |

### Gambar dan media

| Nama                          | Versi  | Fungsi                                                         |
| ----------------------------- | ------ | -------------------------------------------------------------- |
| Glide                         | 5.0.9  | Memuat poster dan backdrop, dengan cross-fade dan placeholder. |
| android-youtube-player (core) | 13.0.0 | Memutar trailer YouTube di dalam halaman detail.               |

### Testing

| Nama                    | Versi  | Fungsi                                           |
| ----------------------- | ------ | ------------------------------------------------ |
| JUnit                   | 4.13.2 | Test runner.                                     |
| Mockito Core            | 5.20.0 | Mock dependency.                                 |
| Mockito Kotlin          | 5.4.0  | DSL Mockito untuk Kotlin.                        |
| Kotlinx Coroutines Test | 1.10.2 | `runTest`, kontrol waktu virtual untuk debounce. |
| Robolectric             | 4.16   | Menjalankan test DAO Room di JVM.                |
| AndroidX Test Core      | 1.7.0  | `ApplicationProvider` untuk test DAO.            |

## Cara menjalankan

**Prasyarat:** Android Studio versi terbaru yang mendukung AGP 9, JDK 17, dan emulator atau perangkat Android 6.0 (API 23) ke atas.

1. Clone repository dan buka di Android Studio.
2. Buka `app/src/main/java/id/my/andrianation/movie/data/remote/retrofit/ApiConfig.kt`, lalu isi dua konstanta:
   ```kotlin
   private const val BASE_URL = "https://api.themoviedb.org/3/" // wajib diakhiri "/"
   private const val AUTH_TOKEN = "TOKEN_ANDA"                  // kosong = header Authorization tidak dikirim
   ```
3. Tunggu Gradle sync selesai, lalu jalankan konfigurasi `app`.

Perintah terminal:

```bash
./gradlew assembleDebug        # build debug
./gradlew testDebugUnitTest    # unit test
./gradlew assembleRelease      # build release
```

## Keterbatasan yang diketahui

- Tanpa jaringan sama sekali, aplikasi menampilkan error dan **tidak** memakai cache (sengaja, sesuai requirement). Cache hanya dipakai saat jaringan ada tetapi internet tidak terjangkau.
- Pencarian hanya mencakup film yang sudah tersimpan di database, yaitu film yang pernah dimuat lewat scroll pada sesi online. Pencocokan huruf besar/kecil di SQLite hanya berlaku untuk karakter ASCII.
- Layar Reviews hanya menampilkan review dari satu halaman respons API, jadi jumlahnya bisa lebih sedikit daripada angka `Reviews (N)` di header. Tidak ada paging review.
- Layar Reviews memuat ulang data detail (cache dipakai saat offline).
- Trailer diputar lewat WebView. Sebagian video melarang embed, sehingga muncul tombol **Open in YouTube** sebagai fallback.

## Author dan lisensi

- **Author:** Yoga Andrian Putra
- **Lisensi:** Apache-2.0 license

Data film berasal dari TMDB. _This product uses the TMDB API but is not endorsed or certified by TMDB._
