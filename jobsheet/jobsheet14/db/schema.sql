-- Jobsheet 14 Library schema, SQLite dialect.
-- Rebuild from scratch (destroys the data):
--   rm -f jobsheet/jobsheet14/db/perpus.db
--   sqlite3 jobsheet/jobsheet14/db/perpus.db < jobsheet/jobsheet14/db/schema.sql
--
-- Column names follow the jobsheet, types follow SQLite: there is no VARCHAR,
-- and a DATE is stored as ISO 8601 TEXT so that ORDER BY and date() work.
-- Foreign keys are declared but SQLite only enforces them per connection.

PRAGMA foreign_keys = ON;

CREATE TABLE kategori (
    idkategori INTEGER PRIMARY KEY AUTOINCREMENT,
    nama       TEXT NOT NULL,
    keterangan TEXT
);

CREATE TABLE anggota (
    idanggota INTEGER PRIMARY KEY AUTOINCREMENT,
    nama      TEXT NOT NULL,
    alamat    TEXT,
    telepon   TEXT
);

CREATE TABLE buku (
    idbuku     INTEGER PRIMARY KEY AUTOINCREMENT,
    idkategori INTEGER NOT NULL REFERENCES kategori (idkategori),
    judul      TEXT NOT NULL,
    penerbit   TEXT,
    penulis    TEXT
);

CREATE TABLE peminjaman (
    idpeminjaman  INTEGER PRIMARY KEY AUTOINCREMENT,
    idanggota     INTEGER NOT NULL REFERENCES anggota (idanggota),
    idbuku        INTEGER NOT NULL REFERENCES buku (idbuku),
    tanggalpinjam TEXT NOT NULL,
    tanggalkembali TEXT
);
