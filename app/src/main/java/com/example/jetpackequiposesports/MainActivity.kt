package com.example.jetpackequiposesports

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.example.jetpackequiposesports.ui.theme.JetpackEquiposEsportsTheme

data class Jugador(
    val id: Int,
    val nombre: String,
    val nickname: String,
    val rol: String
)

sealed interface DestinoEsports {
    data object Plantilla : DestinoEsports
    data object AltaJugador : DestinoEsports
}

class EquipoViewModel : ViewModel() {
    val nombreEquipo: String = "TEAM TITANS"

    val jugadores = mutableStateListOf(
        Jugador(1, "Alex Pérez", "AlexPro", "Atacante"),
        Jugador(2, "Sergio Gómez", "ShadowX", "Defensor"),
        Jugador(3, "Marta Gil", "MartaGG", "Soporte"),
        Jugador(4, "David Ruiz", "Destroyer", "Atacante"),
        Jugador(5, "Lucía Sanz", "SniperQueen", "Tirador")
    )

    private var siguienteId: Int = 6

    fun agregarJugador(nombre: String, nickname: String, rol: String) {
        jugadores.add(
            Jugador(
                id = siguienteId++,
                nombre = nombre.trim(),
                nickname = nickname.trim(),
                rol = rol.trim()
            )
        )
    }

    fun eliminarJugador(jugador: Jugador) {
        jugadores.removeAll { it.id == jugador.id }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            JetpackEquiposEsportsTheme {
                val equipoViewModel: EquipoViewModel = viewModel()
                val backStack = remember {
                    mutableStateListOf<Any>(DestinoEsports.Plantilla)
                }

                val volverAPlantilla: () -> Unit = {
                    if (backStack.size > 1 && backStack.last() == DestinoEsports.AltaJugador) {
                        backStack.removeAt(backStack.lastIndex)
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NavDisplay(
                        backStack = backStack,
                        onBack = {
                            if (backStack.size > 1) {
                                backStack.removeAt(backStack.lastIndex)
                            }
                        },
                        entryProvider = entryProvider {
                            entry<DestinoEsports.Plantilla> {
                                PantallaPlantillaEquipo(
                                    nombreEquipo = equipoViewModel.nombreEquipo,
                                    jugadores = equipoViewModel.jugadores,
                                    onIrAAlta = {
                                        if (backStack.lastOrNull() != DestinoEsports.AltaJugador) {
                                            backStack.add(DestinoEsports.AltaJugador)
                                        }
                                    },
                                    onEliminarJugador = { jugador ->
                                        equipoViewModel.eliminarJugador(jugador)
                                    }
                                )
                            }

                            entry<DestinoEsports.AltaJugador> {
                                PantallaAltaJugador(
                                    onGuardarJugador = { nombre, nickname, rol ->
                                        equipoViewModel.agregarJugador(nombre, nickname, rol)
                                        volverAPlantilla()
                                    },
                                    onCancelarOComenzarAtras = {
                                        volverAPlantilla()
                                    }
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun PantallaPlantillaEquipo(
    nombreEquipo: String,
    jugadores: List<Jugador>,
    onIrAAlta: () -> Unit,
    onEliminarJugador: (Jugador) -> Unit
) {
    var jugadorPendienteEliminar by remember { mutableStateOf<Jugador?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        Text(
            text = nombreEquipo,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Integrantes en plantilla: ${jugadores.size}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onIrAAlta,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Añadir jugador")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (jugadores.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "No hay jugadores en la plantilla.",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Pulsa «Añadir jugador» para crear el primer jugador del equipo.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = jugadores,
                    key = { jugador -> jugador.id }
                ) { jugador ->
                    TarjetaJugadorPlantilla(
                        jugador = jugador,
                        onSolicitarEliminar = { jugadorPendienteEliminar = jugador }
                    )
                }
            }
        }
    }

    jugadorPendienteEliminar?.let { jugador ->
        AlertDialog(
            onDismissRequest = { jugadorPendienteEliminar = null },
            title = { Text("Confirmar eliminación") },
            text = { Text("¿Estás seguro de que deseas eliminar a ${jugador.nickname}?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEliminarJugador(jugador)
                        jugadorPendienteEliminar = null
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { jugadorPendienteEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun TarjetaJugadorPlantilla(
    jugador: Jugador,
    onSolicitarEliminar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = jugador.nickname,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Nombre: ${jugador.nombre}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Rol: ${jugador.rol}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            IconButton(onClick = onSolicitarEliminar) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Eliminar ${jugador.nickname}",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun PantallaAltaJugador(
    onGuardarJugador: (nombre: String, nickname: String, rol: String) -> Unit,
    onCancelarOComenzarAtras: () -> Unit
) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var nickname by rememberSaveable { mutableStateOf("") }
    var rol by rememberSaveable { mutableStateOf("") }

    var errorNombre by rememberSaveable { mutableStateOf<String?>(null) }
    var errorNickname by rememberSaveable { mutableStateOf<String?>(null) }
    var errorRol by rememberSaveable { mutableStateOf<String?>(null) }

    val descartarYVolver: () -> Unit = {
        nombre = ""
        nickname = ""
        rol = ""
        errorNombre = null
        errorNickname = null
        errorRol = null
        onCancelarOComenzarAtras()
    }

    BackHandler(onBack = descartarYVolver)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        Text(
            text = "Alta de jugador",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = nombre,
            onValueChange = {
                nombre = it
                errorNombre = null
            },
            label = { Text("Nombre") },
            isError = errorNombre != null,
            supportingText = {
                errorNombre?.let { Text(it) }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = nickname,
            onValueChange = {
                nickname = it
                errorNickname = null
            },
            label = { Text("Nickname") },
            isError = errorNickname != null,
            supportingText = {
                errorNickname?.let { Text(it) }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = rol,
            onValueChange = {
                rol = it
                errorRol = null
            },
            label = { Text("Rol") },
            isError = errorRol != null,
            supportingText = {
                errorRol?.let { Text(it) }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                val nombreValido = nombre.isNotBlank()
                val nicknameValido = nickname.isNotBlank()
                val rolValido = rol.isNotBlank()

                errorNombre = if (nombreValido) null else "Corrige el campo Nombre: no puede estar vacío."
                errorNickname = if (nicknameValido) null else "Corrige el campo Nickname: no puede estar vacío."
                errorRol = if (rolValido) null else "Corrige el campo Rol: no puede estar vacío."

                if (nombreValido && nicknameValido && rolValido) {
                    onGuardarJugador(nombre, nickname, rol)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar")
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = descartarYVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancelar")
        }
    }
}