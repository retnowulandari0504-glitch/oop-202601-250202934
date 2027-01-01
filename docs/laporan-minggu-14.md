# Laporan Singkat Minggu 14: Integrasi Individu

## Tujuan dan ruang lingkup
Menyambungkan API, service, DAO, dan PostgreSQL, menambah endpoint peminjaman, dan menjalankan sistem dengan Docker Compose.

## Desain
Lapisan: controller, service, repository, DAO. Diagram ada di docs/uml/class.md dan docs/uml/sequence.md.

## Hasil
Tes minggu 1-14 lulus di komputer lokal. Commit: 7d90415.

## Keputusan dan asumsi
Lihat docs/asumsi.md (A-01 sampai A-07).

## Kendala dan solusi
1. Docker Desktop belum berjalan sehingga database tidak bisa dihubungi. Solusi: menyalakan Docker sampai Engine running.
2. Image Docker gagal diunduh karena DNS (no such host). Solusi: mengganti DNS menjadi 8.8.8.8 dan 1.1.1.1.
3. Build gagal karena api/Dockerfile belum ada. Solusi: membuat file tersebut di folder api.

## Yang belum dipenuhi
Persetujuan berbeda menurut jenis aset (FR-4) dan laporan per periode belum dibuat.

## Refleksi
(isi sendiri)
