package com.example.agendacontactos.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.agendacontactos.data.model.Contacto
import com.example.agendacontactos.ui.screens.FormularioContactoScreen
import com.example.agendacontactos.ui.screens.ListaContactosScreen
import com.example.agendacontactos.ui.viewmodel.ContactoViewModel

sealed class Rutas(val ruta: String) {
    data object Lista : Rutas("lista")
    data object Alta : Rutas("alta")
    data object Edicion : Rutas("edicion")
}

@Composable
fun AgendaNavGraph(
    navController: NavHostController = rememberNavController(),
    viewModel: ContactoViewModel = viewModel()
) {
    NavHost(navController = navController, startDestination = Rutas.Lista.ruta) {

        composable(Rutas.Lista.ruta) {
            ListaContactosScreen(
                viewModel = viewModel,
                onAgregar = {
                    viewModel.iniciarNuevoContacto()
                    navController.navigate(Rutas.Alta.ruta)
                },
                onEditar = { contacto: Contacto ->
                    viewModel.cargarContactoParaEditar(contacto)
                    navController.navigate(Rutas.Edicion.ruta)
                }
            )
        }

        composable(Rutas.Alta.ruta) {
            FormularioContactoScreen(
                viewModel = viewModel,
                esEdicion = false,
                onGuardadoExitoso = { navController.popBackStack() },
                onCancelar = { navController.popBackStack() }
            )
        }

        composable(Rutas.Edicion.ruta) {
            FormularioContactoScreen(
                viewModel = viewModel,
                esEdicion = true,
                onGuardadoExitoso = { navController.popBackStack() },
                onCancelar = { navController.popBackStack() }
            )
        }
    }
}
