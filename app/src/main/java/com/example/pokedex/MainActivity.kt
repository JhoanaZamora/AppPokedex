package com.example.pokedex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.pokedex.ui.theme.PokedexTheme
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val repositorio = PokemonRepository(applicationContext)

        setContent {
            PokedexTheme {
                PantallaPokedex(repositorio)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPokedex(repositorio: PokemonRepository) {

    var pokemones by remember {
        mutableStateOf(repositorio.obtenerCache())
    }

    var busqueda by remember { mutableStateOf("") }
    var tipoSeleccionado by remember { mutableStateOf("Todos") }
    var expandido by remember { mutableStateOf(false) }
    var cargando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }

    var seleccionado by remember {
        mutableStateOf<Pokemon?>(null)
    }

    val scope = rememberCoroutineScope()

    suspend fun actualizar() {

        if (cargando) return

        cargando = true
        mensaje = ""

        try {

            pokemones = repositorio.descargarPokemon()
            mensaje = "Datos actualizados"

        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {

            mensaje = if (pokemones.isNotEmpty())
                "Sin conexión. Mostrando datos guardados."
            else
                "No se pudieron cargar los Pokémon."

        } finally {
            cargando = false
        }
    }

    LaunchedEffect(Unit) {
        if (pokemones.isEmpty() || !repositorio.cacheVigente()) {
            actualizar()
        }
    }

    val tipos = listOf("Todos") +
            pokemones.flatMap { it.tipos }
                .distinct()
                .sorted()

    val filtrados = pokemones.filter { pokemon ->

        val coincideNombre = pokemon.nombre.contains(
            busqueda.trim(),
            ignoreCase = true
        )

        val coincideTipo =
            tipoSeleccionado == "Todos" ||
                    pokemon.tipos.contains(tipoSeleccionado)

        coincideNombre && coincideTipo
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "PokéDex",
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    TextButton(
                        enabled = !cargando,
                        onClick = {
                            scope.launch { actualizar() }
                        }
                    ) {
                        Text("Actualizar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor =
                        MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {

            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                label = { Text("Buscar Pokémon") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp)
            )

            Spacer(Modifier.height(12.dp))

            Box {

                OutlinedButton(
                    onClick = { expandido = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Tipo: $tipoSeleccionado ▼")
                }

                DropdownMenu(
                    expanded = expandido,
                    onDismissRequest = { expandido = false }
                ) {

                    tipos.forEach { tipo ->

                        DropdownMenuItem(
                            text = { Text(tipo) },
                            onClick = {
                                tipoSeleccionado = tipo
                                expandido = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                "${filtrados.size} Pokémon encontrados",
                style = MaterialTheme.typography.bodySmall
            )

            if (cargando) {

                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )

                Text("Cargando Pokémon...")
            }

            if (mensaje.isNotEmpty()) {
                Text(
                    mensaje,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            }

            Spacer(Modifier.height(8.dp))

            if (filtrados.isEmpty() && !cargando) {
                Text("No se encontraron Pokémon")
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                items(
                    items = filtrados,
                    key = { it.id }
                ) { pokemon ->

                    TarjetaPokemon(pokemon) {
                        seleccionado = pokemon
                    }
                }
            }

            Text(
                "Datos e imágenes: PokéAPI · Uso educativo",
                fontSize = 10.sp
            )
        }
    }

    // Abrir la ventana de información del Pokémon

    seleccionado?.let { pokemon ->

        DetallePokemon(pokemon) {
            seleccionado = null
        }
    }
}


// TARJETAS DE LA PANTALLA PRINCIPAL

@Composable
fun TarjetaPokemon(
    pokemon: Pokemon,
    onClick: () -> Unit
) {

    ElevatedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor =
                MaterialTheme.colorScheme.secondaryContainer
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                "#${pokemon.id.toString().padStart(3, '0')}",
                fontSize = 12.sp
            )

            AsyncImage(
                model = pokemon.imagen,
                contentDescription = pokemon.nombre,
                modifier = Modifier.size(110.dp),
                contentScale = ContentScale.Fit
            )

            Text(
                pokemon.nombre,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                pokemon.tipos.joinToString(" / "),
                fontSize = 12.sp
            )
        }
    }
}


// VENTANA DE INFORMACIÓN DEL POKÉMON

@Composable
fun DetallePokemon(
    pokemon: Pokemon,
    cerrar: () -> Unit
) {

    AlertDialog(

        onDismissRequest = cerrar,

        title = {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween,
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    pokemon.nombre,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    "#${pokemon.id.toString().padStart(3, '0')}",
                    fontSize = 14.sp
                )
            }
        },

        text = {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 500.dp)
                    .verticalScroll(rememberScrollState()),

                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                // Imagen del Pokémon

                AsyncImage(
                    model = pokemon.imagen,
                    contentDescription = pokemon.nombre,
                    modifier = Modifier.size(150.dp),
                    contentScale = ContentScale.Fit
                )

                Spacer(Modifier.height(8.dp))

                // Tipos del Pokémon

                Row(
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    pokemon.tipos.forEach { tipo ->

                        Surface(
                            color = ColorTipo(tipo),
                            shape = RoundedCornerShape(20.dp)
                        ) {

                            Text(
                                tipo,
                                color = Color.Black,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(
                                    horizontal = 12.dp,
                                    vertical = 6.dp
                                )
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Tarjetas de altura y peso

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(
                            containerColor =
                                MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),

                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {

                            Text(
                                "Altura",
                                fontSize = 12.sp
                            )

                            Text(
                                "${pokemon.altura} m",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(
                            containerColor =
                                MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),

                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {

                            Text(
                                "Peso",
                                fontSize = 12.sp
                            )

                            Text(
                                "${pokemon.peso} kg",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Habilidades

                Text(
                    "Habilidades",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    pokemon.habilidades.joinToString(" / "),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    fontSize = 13.sp
                )

                HorizontalDivider()

                Spacer(Modifier.height(12.dp))

                // Estadísticas base

                Text(
                    "Estadísticas base",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(8.dp))

                BarraEstadistica(
                    "Salud (HP)",
                    pokemon.hp,
                    Color(0xFF58A66A)
                )

                BarraEstadistica(
                    "Ataque",
                    pokemon.ataque,
                    Color(0xFFDB8550)
                )

                BarraEstadistica(
                    "Defensa",
                    pokemon.defensa,
                    Color(0xFFD2AA38)
                )

                BarraEstadistica(
                    "At. especial",
                    pokemon.ataqueEspecial,
                    Color(0xFF688DC7)
                )

                BarraEstadistica(
                    "Def. especial",
                    pokemon.defensaEspecial,
                    Color(0xFF8D75BE)
                )

                BarraEstadistica(
                    "Velocidad",
                    pokemon.velocidad,
                    Color(0xFFCB7497)
                )
            }
        },

        confirmButton = {

            TextButton(onClick = cerrar) {
                Text("Cerrar")
            }
        }
    )
}


// BARRAS DE ESTADÍSTICAS

@Composable
fun BarraEstadistica(
    nombre: String,
    valor: Int,
    color: Color
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),

        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            nombre,
            fontSize = 11.sp,
            modifier = Modifier.width(85.dp)
        )

        LinearProgressIndicator(
            progress = {
                (valor / 150f).coerceIn(0f, 1f)
            },

            modifier = Modifier
                .weight(1f)
                .height(8.dp),

            color = color,

            trackColor =
                MaterialTheme.colorScheme.surfaceVariant
        )

        Text(
            valor.toString(),
            fontSize = 12.sp,
            textAlign = TextAlign.End,
            modifier = Modifier.width(30.dp)
        )
    }
}


// COLORES SEGÚN EL TIPO DE POKÉMON

fun ColorTipo(tipo: String): Color {

    return when (tipo) {

        "Planta" -> Color(0xFFB5DFA5)
        "Fuego" -> Color(0xFFFFB49A)
        "Agua" -> Color(0xFFA8CCFF)
        "Eléctrico" -> Color(0xFFFFE48A)
        "Veneno" -> Color(0xFFD9B5ED)
        "Volador" -> Color(0xFFCFCAF5)
        "Normal" -> Color(0xFFD9D9C9)
        "Bicho" -> Color(0xFFD4E39B)
        "Tierra" -> Color(0xFFE6CA9C)
        "Hada" -> Color(0xFFFFC6DD)
        "Lucha" -> Color(0xFFE9A5A5)
        "Psíquico" -> Color(0xFFF5AAC4)
        "Roca" -> Color(0xFFD8C58F)
        "Fantasma" -> Color(0xFFBBA9DB)
        "Hielo" -> Color(0xFFB2E5E8)
        "Dragón" -> Color(0xFFC0B1F4)
        "Siniestro" -> Color(0xFFBDB0A6)
        "Acero" -> Color(0xFFC9CDD8)

        else -> Color(0xFFE0E0E0)
    }
}
