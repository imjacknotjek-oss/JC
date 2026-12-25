# JC Wallet

**Dompet digital multi-pengguna — tahap prototipe**

- Application ID: `com.jackmiller.jcwallet`
- Version: `1.0.2`
- Creator: Avai d Erlangga

## Arah produk

JC Assistant dialihkan menjadi JC Wallet. Sasaran produk adalah aplikasi Android dengan akun pengguna, dompet, QR pembayaran, transfer antar-pengguna, dan riwayat transaksi.

## Batas tahap awal

Versi awal hanya boleh menggunakan saldo simulasi/sandbox. Saldo lokal di aplikasi bukan uang sungguhan dan tidak boleh dianggap sebagai bukti pembayaran. Saldo produksi harus berasal dari backend tepercaya dan catatan ledger server yang tidak dapat diubah oleh klien.

Fitur QRIS eksternal, penerimaan dana sungguhan, penyimpanan saldo uang elektronik, pencairan, dan transfer dana sungguhan hanya dapat diaktifkan melalui kerja sama dengan penyelenggara jasa pembayaran yang berizin serta setelah persyaratan hukum, verifikasi pengguna/merchant, keamanan, dan operasional dipenuhi. Aplikasi tidak akan menyediakan cara untuk melewati KYC atau menyamarkan identitas.

## Prinsip keamanan

- Jangan menyimpan saldo otoritatif atau rahasia pembayaran di APK.
- Semua mutasi saldo dilakukan di backend melalui transaksi atomik dan ledger debit/kredit.
- Transfer wajib memeriksa autentikasi, PIN/otorisasi, saldo, batas transaksi, idempotensi, dan deteksi penyalahgunaan.
- Pembayaran QRIS hanya dianggap berhasil setelah status diverifikasi dari server penyedia melalui callback/webhook yang tervalidasi, bukan dari screenshot atau teks notifikasi pengguna.
- Simpan data minimum dan jelaskan pemrosesan data kepada pengguna.

## Tahapan pengembangan

1. Mengganti identitas dan antarmuka aplikasi menjadi dompet digital.
2. Membangun prototipe akun, ringkasan saldo simulasi, QR internal, transfer simulasi, dan riwayat.
3. Menyiapkan backend autentikasi dan ledger untuk lingkungan uji.
4. Integrasi sandbox penyedia pembayaran berizin.
5. Audit keamanan, pemenuhan kepatuhan, dan uji end-to-end sebelum transaksi uang sungguhan.

## Regulasi dan QRIS

Bank Indonesia menjelaskan bahwa merchant QRIS mendaftar melalui PJP QRIS yang terdaftar, melengkapi data usaha/dokumen yang diminta, lalu menunggu verifikasi dan penerbitan Merchant ID serta QRIS. Penyelenggara jasa pembayaran juga memerlukan izin BI. Lihat [informasi QRIS Bank Indonesia](https://www.bi.go.id/id/fungsi-utama/sistem-pembayaran/ritel/kanal-layanan/QRIS/default.aspx) dan [perizinan sistem pembayaran](https://www.bi.go.id/id/fungsi-utama/sistem-pembayaran/perizinan/default.aspx).

## Pemeriksaan versi prototipe\n\n- Komponen UI dibuat tanpa memasang ulang child view ke parent yang sama.\n- Identitas dompet demo disimpan agar tetap konsisten pada perangkat.\n- Backup Android dinonaktifkan untuk mengurangi penyalinan data demo secara otomatis.\n- Saldo dan transaksi tetap lokal dan hanya untuk simulasi.\n\n## Build

Build Android dikelola melalui GitHub Actions. APK prototipe tidak boleh dipasarkan sebagai layanan dompet digital atau QRIS aktif.
