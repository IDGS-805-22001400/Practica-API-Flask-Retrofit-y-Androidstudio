package com.example.agendacontactos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.agendacontactos.ui.navigation.AgendaNavGraph
import com.example.agendacontactos.ui.theme.AgendaContactosTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AgendaContactosApp()
        }
    }
}

@Composable
fun AgendaContactosApp() {
    AgendaContactosTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            AgendaNavGraph()
        }
    }
}
