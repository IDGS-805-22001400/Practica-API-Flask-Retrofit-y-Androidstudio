package com.example.agendacontactos.data.remote

import com.example.agendacontactos.data.model.Contacto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    @GET("contactos")
    suspend fun obtenerContactos(): Response<List<Contacto>>

    @GET("contactos/{id}")
    suspend fun obtenerContacto(@Path("id") id: Int): Response<Contacto>

    @POST("contactos")
    suspend fun crearContacto(@Body contacto: Contacto): Response<Contacto>

    @PUT("contactos/{id}")
    suspend fun actualizarContacto(
        @Path("id") id: Int,
        @Body contacto: Contacto
    ): Response<Contacto>

    @DELETE("contactos/{id}")
    suspend fun eliminarContacto(@Path("id") id: Int): Response<Unit>
}
