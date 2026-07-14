package com.example.agendacontactos.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agendacontactos.data.model.Contacto
import com.example.agendacontactos.data.repository.ContactoRepository
import com.example.agendacontactos.data.repository.ResultadoApi
import kotlinx.coroutines.launch

/**
 * Estado de la pantalla principal (lista de contactos).
 */
data class ContactosUiState(
    val contactos: List<Contacto> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null
)

/**
 * Estado del formulario de alta/edición.
 */
data class FormularioUiState(
    val nombre: String = "",
    val telefono: String = "",
    val email: String = "",
    val direccion: String = "",
    val errorNombre: String? = null,
    val errorTelefono: String? = null,
    val errorEmail: String? = null,
    val enviando: Boolean = false,
    val error: String? = null,
    val exito: Boolean = false
)

class ContactoViewModel(
    private val repository: ContactoRepository = ContactoRepository()
) : ViewModel() {

    var uiState by mutableStateOf(ContactosUiState())
        private set

    var formState by mutableStateOf(FormularioUiState())
        private set

    // Id del contacto que se está editando (null = alta de un nuevo contacto)
    private var idEnEdicion: Int? = null

    var contactoAEliminar by mutableStateOf<Contacto?>(null)
        private set

    init {
        cargarContactos()
    }

    fun cargarContactos() {
        viewModelScope.launch {
            uiState = uiState.copy(cargando = true, error = null)
            when (val resultado = repository.obtenerContactos()) {
                is ResultadoApi.Exito -> {
                    uiState = uiState.copy(cargando = false, contactos = resultado.datos)
                }
                is ResultadoApi.Error -> {
                    uiState = uiState.copy(cargando = false, error = resultado.mensaje)
                }
            }
        }
    }

    // ----- Manejo del formulario -----

    fun cargarContactoParaEditar(contacto: Contacto) {
        idEnEdicion = contacto.id
        formState = FormularioUiState(
            nombre = contacto.nombre,
            telefono = contacto.telefono,
            email = contacto.email,
            direccion = contacto.direccion
        )
    }

    fun iniciarNuevoContacto() {
        idEnEdicion = null
        formState = FormularioUiState()
    }

    fun onNombreChange(valor: String) {
        formState = formState.copy(nombre = valor, errorNombre = null)
    }

    fun onTelefonoChange(valor: String) {
        formState = formState.copy(telefono = valor, errorTelefono = null)
    }

    fun onEmailChange(valor: String) {
        formState = formState.copy(email = valor, errorEmail = null)
    }

    fun onDireccionChange(valor: String) {
        formState = formState.copy(direccion = valor)
    }

    /**
     * Valida los campos del formulario. Devuelve true si todo es válido.
     */
    private fun validarFormulario(): Boolean {
        var valido = true
        var errorNombre: String? = null
        var errorTelefono: String? = null
        var errorEmail: String? = null

        if (formState.nombre.isBlank()) {
            errorNombre = "El nombre es obligatorio."
            valido = false
        } else if (formState.nombre.trim().length < 3) {
            errorNombre = "El nombre debe tener al menos 3 caracteres."
            valido = false
        }

        if (formState.telefono.isBlank()) {
            errorTelefono = "El teléfono es obligatorio."
            valido = false
        } else if (!formState.telefono.matches(Regex("^[0-9]{7,15}$"))) {
            errorTelefono = "Ingresa un teléfono numérico válido (7-15 dígitos)."
            valido = false
        }

        if (formState.email.isBlank()) {
            errorEmail = "El correo es obligatorio."
            valido = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(formState.email).matches()) {
            errorEmail = "Ingresa un correo electrónico válido."
            valido = false
        }

        formState = formState.copy(
            errorNombre = errorNombre,
            errorTelefono = errorTelefono,
            errorEmail = errorEmail
        )
        return valido
    }

    fun guardarContacto() {
        if (!validarFormulario()) return

        val contacto = Contacto(
            id = idEnEdicion,
            nombre = formState.nombre.trim(),
            telefono = formState.telefono.trim(),
            email = formState.email.trim(),
            direccion = formState.direccion.trim()
        )

        viewModelScope.launch {
            formState = formState.copy(enviando = true, error = null)

            val resultado = if (idEnEdicion == null) {
                repository.crearContacto(contacto)
            } else {
                repository.actualizarContacto(idEnEdicion!!, contacto)
            }

            when (resultado) {
                is ResultadoApi.Exito -> {
                    formState = formState.copy(enviando = false, exito = true)
                    cargarContactos()
                }
                is ResultadoApi.Error -> {
                    formState = formState.copy(enviando = false, error = resultado.mensaje)
                }
            }
        }
    }

    fun resetearExito() {
        formState = formState.copy(exito = false)
    }

    // ----- Eliminación -----

    fun solicitarEliminacion(contacto: Contacto) {
        contactoAEliminar = contacto
    }

    fun cancelarEliminacion() {
        contactoAEliminar = null
    }

    fun confirmarEliminacion() {
        val contacto = contactoAEliminar ?: return
        val id = contacto.id ?: return

        viewModelScope.launch {
            uiState = uiState.copy(cargando = true)
            when (val resultado = repository.eliminarContacto(id)) {
                is ResultadoApi.Exito -> {
                    contactoAEliminar = null
                    cargarContactos()
                }
                is ResultadoApi.Error -> {
                    contactoAEliminar = null
                    uiState = uiState.copy(cargando = false, error = resultado.mensaje)
                }
            }
        }
    }
}
