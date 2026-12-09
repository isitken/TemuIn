# TemuIn – Lost & Found Kampus

Aplikasi Android untuk final project mata kuliah Pemrograman Aplikasi Mobile (deadline 13 Desember 2026).
Pengguna melaporkan barang hilang, memposting barang temuan beserta foto, mengklaim barang, dan memberi petunjuk.
Semua pengguna punya peran yang sama, tidak ada admin.

Jawab dan jelaskan dalam Bahasa Indonesia. Setelah menulis kode, jelaskan singkat apa yang dibuat,
karena setiap anggota harus menjelaskan ViewModel, LazyList, dan kode Supabase-nya di laporan.

## Requirement dosen (wajib dipenuhi setiap fitur)

- Kotlin + Jetpack Compose + ViewModel
- Setiap fitur terhubung ke satu tabel Supabase dengan Create (insert) dan Read (select). Update/Delete opsional.
- Data hasil select ditampilkan sebagai list: LazyColumn, LazyRow, atau LazyVerticalGrid
- Logika data dan state ada di ViewModel, bukan di Composable
- Data di list tidak hilang saat layar diputar (state disimpan di ViewModel)
- Kelompok: Login + Register, upload gambar ke Supabase Storage dan menampilkannya lagi

## Tech stack (sudah terpasang, jangan diganti versinya)

- Kotlin 2.4.0, Compose, Material 3, minSdk 26
- supabase-kt BOM 3.9.0, package import `io.github.jan.supabase.*` (modul auth-kt, postgrest-kt, storage-kt)
- Ktor client Android 3.6.0
- Navigation Compose 2.9.0, lifecycle-viewmodel-compose 2.9.0
- Coil 3 (`coil3.compose.AsyncImage`) untuk menampilkan foto dari URL Storage
- kotlinx.serialization untuk data class tabel (`@Serializable`, `@SerialName` untuk kolom snake_case)
- Client Supabase tunggal: `com.pampam.temuin.data.SupabaseProvider.client`
- URL dan key Supabase ada di `local.properties` dan dibaca lewat `BuildConfig`. Jangan pernah menulis key di kode.

## Struktur package (`com.pampam.temuin`)

```
data/
  SupabaseProvider.kt     // client Supabase (Nazril)
  model/                  // data class per tabel
  repository/             // satu repository per fitur
ui/
  auth/                   // Login, Register (Nazril)
  home/                   // Beranda + bottom navigation (Nazril)
  hilang/                 // Barang hilang (Dafa)
  temuan/                 // Barang temuan (Rafi)
  klaim/                  // Klaim (Dzikri)
  petunjuk/               // Petunjuk (Nazril)
  profil/                 // Profil + foto profil (Nazril)
  components/             // TemuinTopBar, StatusBadge, BarangCard
  theme/
navigation/
  NavGraph.kt             // semua route (hanya Nazril yang mengedit)
```

## Skema database Supabase

Semua tabel punya `id` (bigint, otomatis) dan `created_at` (otomatis), kecuali `profiles`.
`user_id` otomatis terisi `auth.uid()` saat insert dari aplikasi, jadi tidak perlu dikirim.

| Tabel | Kolom | Relasi |
| --- | --- | --- |
| profiles | id (uuid = id user Auth), nama, foto_url | - |
| laporan_hilang | user_id, nama_barang, deskripsi, lokasi_terakhir, tanggal_hilang (date), foto_url, status (`hilang`/`ketemu`) | user_id → profiles |
| barang_temuan | user_id, nama_barang, deskripsi, lokasi_ditemukan, tanggal_ditemukan (date), foto_url, status (`tersedia`/`diklaim`) | user_id → profiles |
| klaim | temuan_id, user_id, ciri_ciri, kontak, status (`menunggu`/`diterima`/`ditolak`) | temuan_id → barang_temuan |
| petunjuk | laporan_id, user_id, isi | laporan_id → laporan_hilang |

RLS aktif: user login boleh membaca semua baris, tapi hanya boleh insert/update/delete baris miliknya sendiri.
Foto disimpan di bucket publik `foto`, folder `hilang/`, `temuan/`, `profil/`, nama file acak (UUID) + `.jpg`.
Untuk memilih foto pakai Photo Picker (`ActivityResultContracts.PickVisualMedia`), tanpa izin storage.

## Pembagian fitur

| Anggota | Fitur | Tabel | List |
| --- | --- | --- | --- |
| Nazril | Fondasi (auth, navigasi, profil) + Petunjuk | profiles, petunjuk | LazyColumn |
| Dafa | Lapor Barang Hilang + foto | laporan_hilang | LazyColumn |
| Rafi | Barang Temuan + foto | barang_temuan | LazyVerticalGrid |
| Dzikri | Klaim Barang (dibuka dari Detail temuan, membawa temuan_id) | klaim | LazyColumn |

## Route dan nama layar

Semua route ada di `navigation/Routes.kt` dan didaftarkan di `NavGraph.kt`. Layar yang belum dibuat memakai `PlaceholderScreen`.
Nama Composable dan parameternya harus persis seperti tabel ini, supaya Nazril tinggal mengganti placeholder di `NavGraph.kt`.

| Route | Parameter route | Composable | Package | Pembuat |
| --- | --- | --- | --- | --- |
| `login` | - | `LoginScreen` | `ui/auth` | Nazril |
| `register` | - | `RegisterScreen` | `ui/auth` | Nazril |
| `home` | - | `HomeScreen` | `ui/home` | Nazril |
| `profil` (tab) | - | `ProfilScreen` | `ui/profil` | Nazril |
| `hilang` (tab) | - | `DaftarHilangScreen(onTambah: () -> Unit, onBukaDetail: (Long) -> Unit, muatUlang: Boolean, onSelesaiMuatUlang: () -> Unit)` | `ui/hilang` | Dafa |
| `form_hilang` | - | `FormHilangScreen(onKembali: () -> Unit, onTersimpan: () -> Unit)` | `ui/hilang` | Dafa |
| `detail_hilang/{laporanId}` | `laporanId: Long` | `DetailHilangScreen(laporanId: Long, onKembali: () -> Unit)` | `ui/hilang` | Dafa |
| `temuan` (tab) | - | `DaftarTemuanScreen(onTambah: () -> Unit, onBukaDetail: (Long) -> Unit, muatUlang: Boolean, onSelesaiMuatUlang: () -> Unit)` | `ui/temuan` | Rafi |
| `form_temuan` | - | `FormTemuanScreen(onKembali: () -> Unit, onTersimpan: () -> Unit)` | `ui/temuan` | Rafi |
| `detail_temuan/{temuanId}` | `temuanId: Long` | `DetailTemuanScreen(temuanId: Long, onKembali: () -> Unit, onKlaim: () -> Unit)` | `ui/temuan` | Rafi |
| `klaim_saya` (tab) | - | `KlaimSayaScreen(muatUlang: Boolean, onSelesaiMuatUlang: () -> Unit)` | `ui/klaim` | Dzikri |
| `form_klaim/{temuanId}` | `temuanId: Long` | `FormKlaimScreen(temuanId: Long, onKembali: () -> Unit, onTersimpan: () -> Unit)` | `ui/klaim` | Dzikri |

- Layar tidak menerima `NavController`. Pindah layar lewat parameter fungsi (`onTambah`, `onBukaDetail`, `onKembali`, `onTersimpan`, `onKlaim`).
- ViewModel ditulis sebagai parameter terakhir dengan nilai default, contoh `viewModel: KlaimViewModel = viewModel()`.
- Setiap layar, termasuk layar tab, memakai `Scaffold` sendiri dengan `TemuinTopBar`. Bottom navigation sudah disediakan `HomeScreen`.

### Petunjuk di Detail hilang

Petunjuk tidak punya route. Dafa memanggil `PetunjukSection` dari `ui/petunjuk` (buatan Nazril) di `DetailHilangScreen`.
Komponen ini mengurus ViewModel dan datanya sendiri, dan **sudah berisi `LazyColumn`**. Detail laporan (foto, nama, lokasi, dll.)
ditulis di dalam blok `{ }` supaya ikut ter-scroll bersama daftar petunjuk:

```kotlin
Scaffold(topBar = { TemuinTopBar(title = "Detail", onBack = onKembali) }) { innerPadding ->
    PetunjukSection(
        laporanId = laporanId,
        modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // isi detail laporan: foto, nama barang, lokasi, tanggal, status
        }
    }
}
```

- **Jangan** letakkan `PetunjukSection` di dalam `Column(Modifier.verticalScroll(...))` atau `LazyColumn`, karena aplikasi akan crash.
- Isi blok `{ }` juga tidak boleh memakai `verticalScroll` atau `LazyColumn`.
- Padding 16.dp sudah diberikan `PetunjukSection`, jadi isi blok tidak perlu diberi padding lagi.

## Pola muat ulang list setelah simpan

List hanya dimuat sekali di `init`, dan form memakai instance ViewModel yang berbeda dari layar daftar.
Karena itu form harus memberi tahu layar daftar lewat `savedStateHandle`. Semua fitur wajib memakai pola ini:

form berhasil simpan → `onTersimpan()` → `NavGraph` menyimpan penanda di `savedStateHandle` dan kembali →
layar daftar menerima `muatUlang = true` → ViewModel memuat ulang → `onSelesaiMuatUlang()` menghapus penanda.

Bagian `NavGraph` dan `savedStateHandle` (`navigation/MuatUlang.kt`) diurus Nazril. Anggota lain cukup menulis tiga hal ini
(contoh barang hilang, sesuaikan namanya):

**1. ViewModel:** fungsi muat data dibuat publik, dan ada status `tersimpan` yang bernilai `true` hanya setelah insert berhasil.

```kotlin
data class LaporanHilangUiState(
    val daftar: List<LaporanHilang> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val tersimpan: Boolean = false
)

// di dalam LaporanHilangViewModel
init { muatLaporan() }

fun muatLaporan() { /* select dari Supabase, lalu perbarui uiState */ }

fun simpan(laporan: LaporanHilang) {
    if (_uiState.value.isLoading) return
    _uiState.update { it.copy(isLoading = true, errorMessage = null) }
    viewModelScope.launch {
        try {
            repository.insert(laporan)
            _uiState.update { it.copy(isLoading = false, tersimpan = true) }
        } catch (e: Exception) {
            _uiState.update { it.copy(isLoading = false, errorMessage = "Gagal menyimpan laporan") }
        }
    }
}
```

**2. Layar form:** panggil `onTersimpan` setelah berhasil. Jangan panggil `onKembali` lagi, karena `onTersimpan` sudah kembali.

```kotlin
LaunchedEffect(uiState.tersimpan) {
    if (uiState.tersimpan) onTersimpan()
}
```

**3. Layar daftar:** muat ulang saat `muatUlang` bernilai `true`.

```kotlin
LaunchedEffect(muatUlang) {
    if (muatUlang) {
        viewModel.muatLaporan()
        onSelesaiMuatUlang()
    }
}
```

## Aturan kode

- Alur: Screen (Composable) → ViewModel → Repository → Supabase. Composable tidak memanggil Supabase langsung.
- ViewModel menyimpan state di `MutableStateFlow` privat dan membukanya sebagai `StateFlow` (`uiState`)
  berisi data list, status loading, dan pesan error. UI membaca dengan `collectAsState()`.
- Panggilan Supabase di `viewModelScope.launch`, dibungkus `try/catch`, error ditampilkan ke user.
- Muat data sekali di ViewModel (misalnya di `init`), jangan diambil ulang setiap rotasi layar.
- Satu ViewModel per fitur, contoh `LaporanHilangViewModel`, `BarangTemuanViewModel`, `KlaimViewModel`, `PetunjukViewModel`.
- Hanya buat atau ubah file di folder fitur sendiri, ditambah model dan repository miliknya.
- Jangan ubah `build.gradle.kts`, `libs.versions.toml`, `NavGraph.kt`, `SupabaseProvider.kt`, atau file tema
  tanpa persetujuan Nazril. Kalau butuh route atau dependency baru, sebutkan saja apa yang perlu ditambahkan.

## Aturan tampilan

- Warna dan font hanya dari `MaterialTheme.colorScheme` dan `MaterialTheme.typography`, jangan hardcode.
- Padding layar 16.dp, jarak antar item list 12.dp, sudut kartu 12.dp.
- Input form `OutlinedTextField`, tombol simpan `Button` lebar penuh di bawah form,
  tombol tambah data `FloatingActionButton`.
- Loading: `CircularProgressIndicator` di tengah. List kosong: tampilkan teks, misalnya "Belum ada laporan".
- Pakai komponen bersama di `ui/components`: `TemuinTopBar`, `StatusBadge`, `BarangCard`.
- Sertakan `@Preview` untuk item view di list (dibutuhkan untuk laporan).

## Git

- Branch utama `master`. Branch per anggota: `feature/fondasi` (Nazril), `feature/hilang` (Dafa),
  `feature/temuan` (Rafi), `feature/klaim` (Dzikri). Merge ke `master` lewat Pull Request.
- Jangan commit `local.properties`.
