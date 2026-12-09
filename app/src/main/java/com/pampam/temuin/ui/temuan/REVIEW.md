# Review fitur Temuan — 10 Desember 2026

Acuan: master f2c3314, CLAUDE.md dan PRD.

- Payload insert tidak mengirim id, user_id, status, created_at; semua memakai default database.
- Screen → ViewModel → Repository → client singleton. Foto memakai helper fondasi bacaFotoSebagaiJpeg,
  termasuk koreksi orientasi EXIF via Coil.
- Grid 2 kolom, form Photo Picker, detail dan callback klaim tersedia.
- Komponen bersama TemuinTopBar, StatusBadge, BarangCard (termasuk tanggal) dipakai; tidak ada komponen lokal.
- Preview memakai TemuInTheme.
- Signature persis mengikuti CLAUDE.md:
    DaftarTemuanScreen(onTambah, onBukaDetail, muatUlang, onSelesaiMuatUlang, viewModel)
    FormTemuanScreen(onKembali, onTersimpan, viewModel)
    DetailTemuanScreen(temuanId, onKembali, onKlaim, viewModel)
- ViewModel parameter terakhir dengan defaultTemuanViewModel(); instance terpisah per destination.
- Daftar dimuat pada init. Refresh: muatUlang → muatDaftar(force=true) → onSelesaiMuatUlang.
  Refresh yang datang saat select awal berjalan diantrikan lewat refreshMenunggu.
- Error daftar dan form terpisah. Simpan ganda ditolak lewat guard saving/saved.
- selesaiSimpan() mengonsumsi status sukses sebelum onTersimpan(), agar status tidak tertinggal jika layar masuk kembali ke composition.
  Rekomposisi biasa dengan key tetap tidak menjalankan ulang LaunchedEffect.
- Detail kosong (state.detail null, tidak loading, tidak error) menampilkan pesan tidak tersedia dan tombol coba lagi.
- consumeWindowInsets dipakai di semua layar agar padding edge-to-edge benar.
- Semua state data ada di ViewModel. Rotasi belum diuji pada navigasi terintegrasi.

NavGraph belum diubah; petunjuk ada di TEMUAN-INTEGRATION.md.

Upload Storage dan insert bukan satu transaksi: foto yatim/hasil simpan ambigu setelah timeout masih mungkin.
Tidak ada retry otomatis. Validasi server klaim tetap fitur Dzikri.
Belum ada pengujian backend dari aplikasi, screenshot laporan, sketsa item atau demo.

Hasil build review kedua (10 Desember 2026): assembleDebug --no-daemon --console=plain berhasil dalam 21 detik,
38 task (4 executed, 34 up-to-date). JDK memakai JBR Android Studio. Tidak ada error/warning Kotlin.
Ini belum membuktikan alur runtime atau backend.
