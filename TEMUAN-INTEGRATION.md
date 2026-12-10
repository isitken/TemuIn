# Integrasi Temuan — fondasi f2c3314

Branch lokal feature/temuan mengikuti master f2c3314. File NavGraph dan fondasi tidak diedit oleh Rafi.

Signature layar kini persis mengikuti CLAUDE.md:
- DaftarTemuanScreen(onTambah, onBukaDetail, muatUlang, onSelesaiMuatUlang)
- FormTemuanScreen(onKembali, onTersimpan)
- DetailTemuanScreen(temuanId, onKembali, onKlaim)

ViewModel menjadi parameter terakhir dengan default factory yang memakai SupabaseProvider.client dan application context.
Owner mengikuti destination Navigation Compose. Form dan daftar memakai instance berbeda. Panduan lama satu owner parent bersama sudah tidak berlaku.

Nazril cukup mengganti tiga placeholder Temuan memakai komentar kode yang sudah ada di NavGraph, lalu import ketiga layar dari com.pampam.temuin.ui.temuan.
NavGraph menangkap temuanId untuk callback onKlaim tanpa parameter menuju form Dzikri.

Daftar dimuat pada init ViewModel. Refresh: muatUlang → muatDaftar(force = true) → onSelesaiMuatUlang.
Jika select awal masih berjalan, refresh diantrikan sekali. Form memanggil onTersimpan setelah insert sukses;
NavGraph mengatur savedStateHandle dan kembali. State form tidak dibagikan langsung ke daftar.

Komponen ui/components dipakai: TemuinTopBar(title), StatusBadge, BarangCard termasuk tanggal.
TemuanComponents lokal dihapus. Foto memakai bacaFotoSebagaiJpeg dari fondasi, termasuk dukungan orientasi foto Coil.

Belum diuji login/posting/rotasi dari aplikasi utama. Placeholder tetap aktif sampai Nazril menggantinya.
Tidak ada perubahan database maupun push remote.
