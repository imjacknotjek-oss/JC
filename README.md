# JC Wallet

**Dompet digital multi-pengguna — prototipe**

- Application ID: `com.jackmiller.jcwallet`
- Version: `1.0.3`

## Pembaruan UI 1.0.3

- Beranda dirapikan dengan kartu saldo, aksi cepat, dan transaksi terbaru.
- Navigasi bawah: Beranda, QR Saya, Transfer, Aktivitas, dan Profil.
- Pengaturan pilihan warna aksen: oranye, biru, hijau, dan ungu.
- Halaman QR secara jelas menyatakan bahwa pembayaran QR belum aktif.

## Batas prototipe

Saldo lokal, isi saldo demo, dan transfer demo bukan uang sungguhan. Data tersebut tersimpan di perangkat dan tidak boleh dianggap sebagai bukti pembayaran. QR pembayaran/QRIS dan penerimaan dana real-time belum aktif.

Saldo produksi harus berasal dari backend tepercaya dan ledger server yang otoritatif. Jangan menyimpan saldo otoritatif atau rahasia pembayaran di APK.

## Tahapan menuju transaksi sungguhan

1. Selesaikan UI dan alur prototipe.
2. Bangun backend autentikasi, akun, dan ledger untuk lingkungan uji.
3. Buat QR internal yang benar-benar dapat dipindai untuk identitas/transaksi antar pengguna aplikasi.
4. Integrasikan sandbox penyedia pembayaran.
5. Untuk QRIS, top-up, settlement, dan uang masuk real-time: kerja sama dengan PJP/acquirer berizin, verifikasi merchant/pengguna sesuai ketentuan, webhook tervalidasi, audit keamanan, dan uji end-to-end.
6. Aktifkan produksi hanya setelah persyaratan hukum, kepatuhan, keamanan, dan operasional terpenuhi.

Aplikasi tidak akan menyediakan cara untuk melewati KYC atau menyamarkan identitas. Status transaksi harus diverifikasi dari server penyedia melalui callback/webhook yang tervalidasi, bukan dari screenshot atau teks notifikasi pengguna.

## Referensi regulasi

- [Informasi QRIS Bank Indonesia](https://www.bi.go.id/id/fungsi-utama/sistem-pembayaran/ritel/kanal-layanan/QRIS/default.aspx)
- [Perizinan sistem pembayaran Bank Indonesia](https://www.bi.go.id/id/fungsi-utama/sistem-pembayaran/perizinan/default.aspx)

## Build

Build Android dikelola melalui GitHub Actions. APK prototipe tidak boleh dipasarkan sebagai layanan dompet digital atau QRIS aktif.
