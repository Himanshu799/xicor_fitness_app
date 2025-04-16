package com.example.xicor_fitness_app.data.db.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.xicor_fitness_app.data.db.entities.Appointment
import com.example.xicor_fitness_app.data.db.entities.Client
import kotlinx.coroutines.flow.Flow

@Dao
interface ClientDao {
    @Query("SELECT * FROM clients")
    fun getAllClients(): Flow<List<Client>>

    @Query("SELECT * FROM clients WHERE id = :clientId")
    fun getClientById(clientId: Int): LiveData<Client>

    @Update
    suspend fun updateClient(client: Client)


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClient(client: Client)

    @Delete
    suspend fun deleteClient(client: Client)
}