package com.example.monnii.repository.remote

/**
 * FirestoreService - DEPRECATED untuk data Income/Expense
 * 
 * Data Income, Expense, ExpenseCategory, ExpenseLabel sekarang HANYA disimpan di Room (lokal).
 * 
 * Firebase Firestore sekarang hanya digunakan untuk:
 * 1. Activity Tracking (log aktivitas) - di ActivityTrackRepository
 * 2. Room collaborative expense (ruangan bersama) - di RoomRepository
 * 
 * Class ini dipertahankan untuk backward compatibility jika dibutuhkan di masa depan.
 */
@Deprecated("Data keuangan sekarang disimpan di Room lokal saja. Gunakan ActivityTrackRepository untuk tracking aktivitas.")
class FirestoreService {
    // Firebase sync untuk Income, Expense, dll sudah dihapus untuk menghemat quota Firebase.
    // Lihat ActivityTrackRepository dan RoomRepository untuk penggunaan Firebase yang aktif.
}
