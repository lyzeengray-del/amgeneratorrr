package com.example.data.model

enum class VerificationStatus(
    val label: String,
    val defaultMessage: String
) {
    BELUM_DIPROSES(
        label = "Belum Diproses",
        defaultMessage = "Masukkan alamat Gmail untuk memulai proses verifikasi akun."
    ),
    MENUNGGU_VERIFIKASI(
        label = "Menunggu Verifikasi",
        defaultMessage = "Menyiapkan sesi autentikasi resmi dan validasi permintaan..."
    ),
    MEMVERIFIKASI_AKUN(
        label = "Memverifikasi Akun",
        defaultMessage = "Menghubungi layanan backend untuk memeriksa akun dan status keanggotaan..."
    ),
    BERHASIL_DIVERIFIKASI(
        label = "Berhasil Diverifikasi",
        defaultMessage = "Kepemilikan akun Google terverifikasi secara resmi."
    ),
    GAGAL_VERIFIKASI(
        label = "Gagal Diverifikasi",
        defaultMessage = "Verifikasi gagal diproses. Periksa kembali Gmail atau sesi akun Google Anda."
    );

    companion object {
        fun fromRaw(raw: String?): VerificationStatus =
            entries.firstOrNull { it.name == raw } ?: BELUM_DIPROSES
    }
}
