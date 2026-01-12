package com.example.myapplication.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ParticipantDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParticipant(participant: Participant)

    @Query("SELECT * FROM participants WHERE userId = :userId")
    suspend fun getParticipantById(userId: Int): Participant?

    @Query("SELECT * FROM participants WHERE userId = :userId")
    fun getParticipantByIdFlow(userId: Int): kotlinx.coroutines.flow.Flow<Participant?>

    @Query("SELECT EXISTS(SELECT 1 FROM participants WHERE userId = :userId)")
    suspend fun participantExists(userId: Int): Boolean
}
