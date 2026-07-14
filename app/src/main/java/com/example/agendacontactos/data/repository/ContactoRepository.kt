package com.example.agendacontactos.data.repository

import com.example.agendacontactos.data.model.Contacto
import com.example.agendacontactos.data.remote.RetrofitClient
import com.google.gson.JsonSyntaxException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * Resultado genérico para exponer a la UI: éxito o un tipo específico de error.
 */
sealed class ResultadoApi<out T> {
    data class Exito<T>(val datos: T) : ResultadoApi<T>()
    data class Error(val mensaje: String) : ResultadoApi<Nothing>()
}

/**
 * Repositorio encargado de comunicarse con la API Flask a través de Retrofit.
 * Centraliza el manejo de errores (sin conexión, servidor caído, error del servidor,
 * error al convertir JSON) para que la UI solo tenga que mostrar el mensaje.
 */
class ContactoRepository {

    private val api = RetrofitClient.apiService

    suspend fun obtenerContactos(): ResultadoApi<List<Contacto>> = ejecutar {
        api.obtenerContactos()
    }

    suspend fun crearContacto(contacto: Contacto): ResultadoApi<Contacto> = ejecutar {
        api.crearContacto(contacto)
    }

    suspend fun actualizarContacto(id: Int, contacto: Contacto): ResultadoApi<Contacto> = ejecutar {
        api.actualizarContacto(id, contacto)
    }

    suspend fun eliminarContacto(id: Int): ResultadoApi<Unit> = ejecutar {
        api.eliminarContacto(id)
    }

    /**
     * Envuelve cualquier llamada Retrofit, ejecutándola en Dispatchers.IO
     * y traduciendo las excepciones/códigos de error a mensajes claros para el usuario.
     */
    private suspend fun <T> ejecutar(
        llamada: suspend () -> retrofit2.Response<T>
    ): ResultadoApi<T> = withContext(Dispatchers.IO) {
        try {
            val respuesta = llamada()
            if (respuesta.isSuccessful) {
                val cuerpo = respuesta.body()
                if (cuerpo != null) {
                    ResultadoApi.Exito(cuerpo)
                } else {
                    @Suppress("UNCHECKED_CAST")
                    ResultadoApi.Exito(Unit as T)
                }
            } else {
                val codigo = respuesta.code()
                val mensaje = when (codigo) {
                    in 500..599 -> "Error interno del servidor ($codigo)."
                    404 -> "Recurso no encontrado (404)."
                    400 -> "Datos inválidos enviados al servidor (400)."
                    else -> "Error del servidor: código $codigo."
                }
                ResultadoApi.Error(mensaje)
            }
        } catch (e: UnknownHostException) {
            ResultadoApi.Error("No existe conexión a Internet. Verifica tu red.")
        } catch (e: SocketTimeoutException) {
            ResultadoApi.Error("El servidor Flask no responde. Intenta nuevamente.")
        } catch (e: JsonSyntaxException) {
            ResultadoApi.Error("Error al convertir los datos JSON recibidos.")
        } catch (e: IOException) {
            ResultadoApi.Error("No fue posible conectar con el servidor Flask.")
        } catch (e: Exception) {
            ResultadoApi.Error("Ocurrió un error inesperado: ${e.localizedMessage}")
        }
    }
}
