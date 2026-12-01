# ifs25007-p6-pbo2026-springboot-cashflow

Aplikasi **Cashflow** (catatan keuangan) — Spring Boot 4 + Vaadin 25 + JDBC (PostgreSQL) + integrasi AI (OpenAI-compatible).

## Fitur
- Registrasi, login (`/login`), logout, profil (nama, password, foto), peran `ADMIN` / `USER`
- Transaksi pemasukan/pengeluaran: tambah, hapus, cari, filter tipe, urutkan, unggah bukti, pratinjau gambar
- Ringkasan: total transaksi, pemasukan, pengeluaran, saldo + halaman `/laporan`
- **Generate AI**: ubah catatan teks bebas menjadi transaksi (pratinjau lalu simpan)
- Admin: `/users` dan `/user-transactions?userId=` (hanya baca)

## Arsitektur (clean architecture)
`domain` (entity, port, exception) → `usecase` → `adapter` (JDBC, AI HTTP, presenter, storage) → `framework` (Vaadin view, auth) → `config`.
Coverage Jacoco 100% untuk semua kode kecuali `framework/view`, `framework/auth` (dan bootstrap `App`).

## Menjalankan lokal
```bash
cp .env.example .env      # sesuaikan DB_* dan OPENAI_*
createdb pbo2026_cashflow
./mvnw spring-boot:run
```
Login awal: `ROOT_USERNAME` / `ROOT_PASSWORD` (default `admin` / `admin`).

## Build & test
```bash
./mvnw -B clean verify -Pproduction   # test + jacoco:check (100%)
```

## CI/CD
`Jenkinsfile` dan `sonar-project.properties` sudah di-render untuk `ifs25007` dan **tidak boleh diubah**
(dicek SHA256, termasuk EOL LF dan tanpa newline di akhir file — lihat `.gitattributes`).
