package com.example.data

import android.util.Log
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Url
import java.util.concurrent.TimeUnit

interface RoomSyncApi {
    @PUT
    suspend fun saveRoom(
        @Url url: String,
        @Body room: GameRoom
    ): Response<Void>

    @GET
    suspend fun getRoom(
        @Url url: String
    ): GameRoom
}

object RoomSyncClient {
    private const val TAG = "RoomSyncClient"
    private const val BASE_URL = "https://kvdb.io/" // Retrofit needs a valid base URL even if we use @Url

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    private val api: RoomSyncApi = retrofit.create(RoomSyncApi::class.java)

    private fun buildFullUrl(serverUrl: String, roomCode: String): String {
        val cleanBase = serverUrl.trim()
        val formattedBase = if (cleanBase.endsWith("/")) cleanBase else "$cleanBase/"
        return if (cleanBase.contains("kvdb.io")) {
            // e.g., https://kvdb.io/bucket_id/ROOMCODE
            "$formattedBase$roomCode"
        } else {
            // Our custom Node server style: host/room/ROOMCODE
            "${formattedBase}room/$roomCode"
        }
    }

    /**
     * Upload the serialized GameRoom state to the cloud.
     */
    suspend fun uploadRoomState(serverUrl: String, roomCode: String, room: GameRoom): Boolean = withContext(Dispatchers.IO) {
        val cleanCode = roomCode.trim().uppercase()
        if (cleanCode.isEmpty()) return@withContext false
        val requestUrl = buildFullUrl(serverUrl, cleanCode)
        try {
            val response = api.saveRoom(requestUrl, room)
            if (response.isSuccessful) {
                Log.d(TAG, "Room $cleanCode state uploaded successfully to $requestUrl.")
                true
            } else {
                Log.e(TAG, "Failed to upload room state to $requestUrl: Code ${response.code()}")
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during uploadRoomState to $requestUrl", e)
            false
        }
    }

    /**
     * Fetch the GameRoom state from the cloud. Returns null if room not found or fails.
     */
    suspend fun fetchRoomState(serverUrl: String, roomCode: String): GameRoom? = withContext(Dispatchers.IO) {
        val cleanCode = roomCode.trim().uppercase()
        if (cleanCode.isEmpty()) return@withContext null
        val requestUrl = buildFullUrl(serverUrl, cleanCode)
        try {
            val room = api.getRoom(requestUrl)
            Log.d(TAG, "Room $cleanCode state fetched successfully from $requestUrl with ${room.players.size} players.")
            room
        } catch (e: retrofit2.HttpException) {
            if (e.code() == 404) {
                Log.i(TAG, "Room $cleanCode not found in the cloud at $requestUrl.")
            } else {
                Log.e(TAG, "HttpException during fetchRoomState at $requestUrl: ${e.code()}", e)
            }
            null
        } catch (e: Exception) {
            Log.e(TAG, "Exception during fetchRoomState from $requestUrl", e)
            null
        }
    }
}
