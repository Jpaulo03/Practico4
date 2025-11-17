package com.example.practico4.remote

import com.google.android.gms.maps.model.LatLng

class DestinationRepository {

    private val API_KEY = "AIzaSyDEzznF65s3lf9OPoPaDffNb7bscpKMm5U"

    suspend fun getDestination (origin: LatLng, destination: LatLng): Result<String> {
        return try {
            val res = MapRetrofitInstance.api.getDirection(
                origin = "${origin.latitude},${origin.longitude}",
                destination =  "${destination.latitude},${destination.longitude}",
                key = API_KEY
            )

            if (res.isSuccessful){
                val line = res.body()?.routes?.first()?.overview_polyline?.points ?: ""
                Result.success(line)
            } else {
                Result.failure(Exception("Error en la respuesta de Directions: ${res.code()}"))
            }

        }catch (e: Exception){
            Result.failure(e)
        }
    }
}