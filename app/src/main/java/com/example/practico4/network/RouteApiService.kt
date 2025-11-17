package com.example.practico4.network

import com.example.practico4.model.LocationPoint
import com.example.practico4.model.Route
import retrofit2.Response
import retrofit2.http.*

interface RouteApiService {

    @GET("routes/{username}")
    suspend fun getRoutesByUser(@Path("username") username: String): Response<List<Route>>

    @POST("routes")
    suspend fun insertRoute(@Body route: Route): Response<Route>

    @DELETE("routes/{id}")
    suspend fun deleteRoute(@Path("id") id: Int): Response<Unit>

    @GET("routes/{route_id}/locations")
    suspend fun getLocationsByRoute(@Path("route_id") routeId: Int): Response<List<LocationPoint>>

    @POST("locations")
    suspend fun insertLocation(@Body location: LocationPoint): Response<LocationPoint>

    @DELETE("locations/{id}")
    suspend fun deleteLocation(@Path("id") id: Int): Response<Unit>
}