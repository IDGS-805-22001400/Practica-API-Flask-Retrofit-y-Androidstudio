package com.example.agendacontactos.data.model

import com.google.gson.annotations.SerializedName

data class Contacto(
    @SerializedName("id")
    val id: Int? = null,

    @SerializedName("nombre")
    val nombre: String,

    @SerializedName("telefono")
    val telefono: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("direccion")
    val direccion: String
)
