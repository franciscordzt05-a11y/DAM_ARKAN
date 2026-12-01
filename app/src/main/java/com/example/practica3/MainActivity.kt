package com.example.practica3

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.practica3.ui.theme.Practica3Theme
import android.content.Context
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import retrofit2.http.Field
import android.util.Log
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


data class ModeloCategoria(
    val id: Int,
    val nombre: String,
    val juegos: String? = null,
    val fechaRegistro: String? = null,
    val clasificacion: String? = null,
    val idJuego: Int? = null
)

data class ModeloProducto(
    val id: Int,
    val nombre: String,
    val precio: Double,
    val idCategoria: Int,
    val nombreCategoria: String,
    val anioSalida: Int? = null
)

data class ModeloPlataforma(
    val id: Int,
    val nombre: String,
    val fabricante: String?,
    val anioSalida: Int?,
    val juegos: String? = null,
    val generacion: Int? = null,
    val idJuego: Int? = null
)

data class ModeloDesarrolladora(
    val id: Int,
    val nombre: String,
    val pais: String?,
    val fundacion: Int?,
    val juegos: String?,
    val idJuego: Int? = null
)


interface ApiService {
    @POST("iniciarSesion.php")
    @FormUrlEncoded
    suspend fun iniciarSesion(
        @Field("Nombre") nombreUsuario: String,
        @Field("Contrasena") contrasena: String
    ): Response<String>

    //Categorías
    @GET("categorias.php?buscar")
    suspend fun buscarCategorias(): List<ModeloCategoria>

    @POST("categorias.php?registrar")
    @FormUrlEncoded
    suspend fun registrarCategoria(
        @Field("nombre") nombre: String,
        @Field("juego") juego: Int,
        @Field("fecha") fecha: String,
        @Field("clasificacion") clasificacion: String
    ): Response<Unit>

    @POST("categorias.php?modificar")
    @FormUrlEncoded
    suspend fun modificarCategoria(
        @Field("id") id: Int,
        @Field("nombre") nombre: String,
        @Field("juego") juego: Int,
        @Field("fecha") fecha: String,
        @Field("clasificacion") clasificacion: String
    ): Response<Unit>

    @POST("categorias.php?eliminar")
    @FormUrlEncoded
    suspend fun eliminarCategoria(
        @Field("id") id: Int
    ): Response<Unit>

    // Productos (Juegos)
    @GET("productos.php?buscar")
    suspend fun buscarProductos(): List<ModeloProducto>

    @POST("productos.php?registrar")
    @FormUrlEncoded
    suspend fun registrarProducto(
        @Field("nombre") nombre: String,
        @Field("precio") precio: Double,
        @Field("categoria") categoria: Int,
        @Field("anio") anio: Int
    ): Response<Unit>

    @POST("productos.php?modificar")
    @FormUrlEncoded
    suspend fun modificarProducto(
        @Field("id") id: Int,
        @Field("nombre") nombre: String,
        @Field("precio") precio: Double,
        @Field("categoria") categoria: Int,
        @Field("anio") anio: Int
    ): Response<Unit>

    @POST("productos.php?eliminar")
    @FormUrlEncoded
    suspend fun eliminarProducto(
        @Field("id") id: Int
    ): Response<Unit>

    //Plataformas
    @GET("plataformas.php?buscar")
    suspend fun buscarPlataformas(): List<ModeloPlataforma>

    @POST("plataformas.php?registrar")
    @FormUrlEncoded
    suspend fun registrarPlataforma(
        @Field("nombre") nombre: String,
        @Field("fabricante") fabricante: String,
        @Field("anio") anio: Int,
        @Field("juego") juego: Int,
        @Field("generacion") generacion: Int
    ): Response<Unit>

    @POST("plataformas.php?modificar")
    @FormUrlEncoded
    suspend fun modificarPlataforma(
        @Field("id") id: Int,
        @Field("nombre") nombre: String,
        @Field("fabricante") fabricante: String,
        @Field("anio") anio: Int,
        @Field("juego") juego: Int,
        @Field("generacion") generacion: Int
    ): Response<Unit>

    @POST("plataformas.php?eliminar")
    @FormUrlEncoded
    suspend fun eliminarPlataforma(
        @Field("id") id: Int
    ): Response<Unit>

    // Desarrolladoras
    @GET("desarrolladoras.php?buscar")
    suspend fun buscarDesarrolladoras(): List<ModeloDesarrolladora>

    @POST("desarrolladoras.php?registrar")
    @FormUrlEncoded
    suspend fun registrarDesarrolladora(
        @Field("nombre") nombre: String,
        @Field("pais") pais: String,
        @Field("fundacion") fundacion: Int,
        @Field("juego") juego: Int
    ): Response<Unit>

    @POST("desarrolladoras.php?modificar")
    @FormUrlEncoded
    suspend fun modificarDesarrolladora(
        @Field("id") id: Int,
        @Field("nombre") nombre: String,
        @Field("pais") pais: String,
        @Field("fundacion") fundacion: Int,
        @Field("juego") juego: Int
    ): Response<Unit>

    @POST("desarrolladoras.php?eliminar")
    @FormUrlEncoded
    suspend fun eliminarDesarrolladora(
        @Field("id") id: Int
    ): Response<Unit>
}

val retrofit = Retrofit.Builder()
    .baseUrl(
        "https://turned-nashville-require-investigation.trycloudflare.com/AW/api/"
    )
    .addConverterFactory(
        ScalarsConverterFactory.create()
    )
    .addConverterFactory(
        GsonConverterFactory.create()
    )
    .build()

val api = retrofit.create(ApiService::class.java)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Practica3Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppContent(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}


class Preferencias(context: Context) {


    private val preferences = context.getSharedPreferences("app", Context.MODE_PRIVATE)


    fun guardar(prop: String, value: String) {
        preferences.edit()
            .putString(prop, value)
            .apply()
    }


    fun obtener(prop: String, def: String): String? {
        return preferences.getString(prop, def)
    }


    fun remover(prop: String) {
        preferences.edit()
            .remove(prop)
            .apply()
    }
}

// UTILIDADES

val OPCIONES_CLASIFICACION = listOf("Todos", "7+", "12+", "16+", "18+")

fun fechaHoy(): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

fun fechaValida(texto: String): Boolean =
    Regex("""\d{4}-\d{2}-\d{2}""").matches(texto)

@Composable
fun AppContent(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val preferencias = Preferencias(context)

    var destination = "VistaInicioSesion"
    if (preferencias.obtener("id", "") != "") {
        destination = "VistaMenu"
    }

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = destination
    ) {
        composable("VistaMenu") {
            VistaMenu(navController, modifier)
        }

        composable("VistaInicioSesion") {
            VistaInicioSesion(navController, modifier)
        }

        composable("Categorias") {
            VistaCategorias(navController, modifier)
        }

        composable("Juegos") {
            VistaJuegos(navController, modifier)
        }

        composable("Plataformas") {
            VistaPlataformas(navController, modifier)
        }

        composable("Desarrolladoras") {
            VistaDesarrolladoras(navController, modifier)
        }

        composable("Selecciones") {
            VistaFormulario(
                navController,
                modifier,
                "Selecciones Nacionales",
                listOf("Nombre", "Confederación", "Ranking FIFA")
            )
        }
    }
}

@Composable
fun VistaMenu(
    navController: NavHostController,
    modifier: Modifier
) {
    val context = LocalContext.current
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.fondo_menu),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        FondoAnimadoContenido()
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Videojuegos",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            )

            val opciones = listOf(
                "Categorías" to "Categorias",
                "Juegos" to "Juegos",
                "Plataformas" to "Plataformas",
                "Desarrolladoras" to "Desarrolladoras"
            )

            opciones.forEach { (texto, ruta) ->
                Button(
                    onClick = {
                        navController.navigate(ruta)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Black,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = texto,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val preferencias = Preferencias(context)
                    preferencias.remover("id") // Borra el ID guardado al cerrar sesión

                    navController.navigate("VistaInicioSesion") {
                        popUpTo("VistaMenu") {
                            inclusive = true
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.DarkGray,
                    contentColor = Color.White
                )
            ) {
                Text("Cerrar sesión")
            }
        }
    }
}

@Composable
fun BotonesRegistro(onEditar: () -> Unit, onEliminar: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = onEditar,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFF9A825),
                contentColor = Color.Black
            )
        ) { Text("Editar") }

        Button(
            onClick = onEliminar,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFC62828),
                contentColor = Color.White
            )
        ) { Text("Eliminar") }
    }
}

// COMBOBOX REUTILIZABLES

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComboCategoria(
    categoriaSeleccionada: ModeloCategoria?,
    onCategoriaSeleccionada: (ModeloCategoria) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val categorias = remember { mutableStateListOf<ModeloCategoria>() }
    var expandido by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        try {
            categorias.clear()
            categorias.addAll(api.buscarCategorias())
            if (categoriaSeleccionada == null) {
                categorias.firstOrNull()?.let { onCategoriaSeleccionada(it) }
            }
        } catch (e: Exception) {
            Log.e("API", "Error al cargar categorías: ${e.message}")
            Toast.makeText(
                context,
                "No se pudieron cargar las categorías: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(text = "Categoría:", fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        ExposedDropdownMenuBox(
            expanded = expandido,
            onExpandedChange = { expandido = !expandido }
        ) {
            TextField(
                value = categoriaSeleccionada?.nombre ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Selecciona una categoría") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = expandido,
                onDismissRequest = { expandido = false }
            ) {
                if (categorias.isEmpty()) {
                    DropdownMenuItem(
                        text = { Text("No hay categorías registradas") },
                        onClick = {},
                        enabled = false
                    )
                }
                categorias.forEach { categoria ->
                    DropdownMenuItem(
                        text = { Text(categoria.nombre) },
                        onClick = {
                            onCategoriaSeleccionada(categoria)
                            expandido = false
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComboPlataforma(
    plataformaSeleccionada: ModeloPlataforma?,
    onPlataformaSeleccionada: (ModeloPlataforma) -> Unit,
    modifier: Modifier = Modifier
) {
    val plataformas = remember { mutableStateListOf<ModeloPlataforma>() }
    var expandido by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        try {
            plataformas.clear()
            plataformas.addAll(api.buscarPlataformas())
            if (plataformaSeleccionada == null) {
                plataformas.firstOrNull()?.let { onPlataformaSeleccionada(it) }
            }
        } catch (e: Exception) {
            Log.e("API", "Error al cargar plataformas: ${e.message}")
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(text = "Plataforma:", fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        ExposedDropdownMenuBox(
            expanded = expandido,
            onExpandedChange = { expandido = !expandido }
        ) {
            TextField(
                value = plataformaSeleccionada?.nombre ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Selecciona una plataforma") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = expandido,
                onDismissRequest = { expandido = false }
            ) {
                plataformas.forEach { plataforma ->
                    DropdownMenuItem(
                        text = { Text(plataforma.nombre) },
                        onClick = {
                            onPlataformaSeleccionada(plataforma)
                            expandido = false
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComboJuego(
    juegoSeleccionado: ModeloProducto?,
    onJuegoSeleccionado: (ModeloProducto?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val juegos = remember { mutableStateListOf<ModeloProducto>() }
    var expandido by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    suspend fun cargar() {
        try {
            val actuales = api.buscarProductos()
            juegos.clear()
            juegos.addAll(actuales)
        } catch (e: Exception) {
            Log.e("API", "Error al cargar juegos: ${e.message}")
            Toast.makeText(
                context,
                "No se pudieron cargar los juegos: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    LaunchedEffect(Unit) { cargar() }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(text = "Juego:", fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        ExposedDropdownMenuBox(
            expanded = expandido,
            onExpandedChange = {
                expandido = !expandido
                if (expandido) scope.launch { cargar() } // refresca al abrir
            }
        ) {
            TextField(
                value = juegoSeleccionado?.nombre ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Selecciona un juego") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = expandido,
                onDismissRequest = { expandido = false }
            ) {
                DropdownMenuItem(
                    text = { Text("(Ninguno)") },
                    onClick = {
                        onJuegoSeleccionado(null)
                        expandido = false
                    }
                )
                if (juegos.isEmpty()) {
                    DropdownMenuItem(
                        text = { Text("No hay juegos registrados") },
                        onClick = {},
                        enabled = false
                    )
                }
                juegos.forEach { juego ->
                    DropdownMenuItem(
                        text = { Text(juego.nombre) },
                        onClick = {
                            onJuegoSeleccionado(juego)
                            expandido = false
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComboFijo(
    titulo: String,
    opciones: List<String>,
    seleccion: String,
    onSeleccion: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expandido by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(text = "$titulo:", fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        ExposedDropdownMenuBox(
            expanded = expandido,
            onExpandedChange = { expandido = !expandido }
        ) {
            TextField(
                value = seleccion,
                onValueChange = {},
                readOnly = true,
                label = { Text("Selecciona $titulo") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = expandido,
                onDismissRequest = { expandido = false }
            ) {
                opciones.forEach { opcion ->
                    DropdownMenuItem(
                        text = { Text(opcion) },
                        onClick = {
                            onSeleccion(opcion)
                            expandido = false
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VistaFormulario(
    navController: NavHostController,
    modifier: Modifier,
    titulo: String,
    campos: List<String>
) {
    val context = LocalContext.current

    var valores by remember(titulo) {
        mutableStateOf(List(campos.size) { "" })
    }

    val registros = remember(titulo) {
        mutableStateListOf<List<String>>()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Top
    ) {

        Button(
            onClick = {
                navController.navigate("VistaMenu") {
                    popUpTo("VistaMenu") {
                        inclusive = false
                    }
                    launchSingleTop = true
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = Color.Blue
            )
        ) {
            Text("← Menú")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = titulo,
            fontSize = 25.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        campos.forEachIndexed { index, campo ->
            Text(
                text = "$campo:",
                fontWeight = FontWeight.Bold
            )

            TextField(
                value = valores[index],
                onValueChange = { nuevoValor ->
                    val listaModificable = valores.toMutableList()
                    listaModificable[index] = nuevoValor
                    valores = listaModificable
                },
                placeholder = {
                    Text("Ingresa $campo")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))
        }
        Button(
            onClick = {
                if (valores.any { it.isBlank() }) {
                    Toast.makeText(
                        context,
                        "Completa todos los campos",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    val nuevoRegistro = valores.toMutableList()

                    registros.add(nuevoRegistro)

                    valores = List(campos.size) { "" }

                    Toast.makeText(
                        context,
                        "Registro agregado correctamente",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },

            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1565C0),
                contentColor = Color.White
            )
        ) {
            Text("Guardar")
        }

        HorizontalDivider()

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Lista de $titulo",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (registros.isEmpty()) {
            Text("Todavía no hay registros agregados.")
        } else {
            registros.forEachIndexed { index, registro ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .background(
                            if (index % 2 == 0)
                                Color(0xFFF0F0F0)
                            else
                                Color(0xFFE3EAF2)
                        )
                        .padding(12.dp)
                ) {
                    Text(
                        text = "Registro ${index + 1}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    campos.forEachIndexed { campoIndex, campo ->
                        Text("$campo: ${registro[campoIndex]}")
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            registros.removeAt(index)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFC62828),
                            contentColor = Color.White
                        )
                    ) {
                        Text("Eliminar")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Total de registros: ${registros.size}",
            fontWeight     = FontWeight.Bold
        )
    }
}

// CATEGORÍAS

@Composable
fun VistaCategorias(navController: NavHostController, modifier: Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    val categorias = remember { mutableStateListOf<ModeloCategoria>() }
    var nombre by remember { mutableStateOf("") }
    var juegoSeleccionado by remember { mutableStateOf<ModeloProducto?>(null) }
    var fechaRegistro by remember { mutableStateOf(fechaHoy()) }
    var clasificacion by remember { mutableStateOf("") }
    var idEditando by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) {
        try {
            categorias.clear()
            categorias.addAll(api.buscarCategorias())
        } catch (e: Exception) {
            Log.e("API", "Error al buscar categorías: ${e.message}")
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(24.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Top
    ) {
        Button(
            onClick = {
                navController.navigate("VistaMenu") {
                    popUpTo("VistaMenu") { inclusive = false }
                    launchSingleTop = true
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = Color.Blue
            )
        ) { Text("← Menú") }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Categorías",
            fontSize = 25.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))

        Text(text = "Nombre:", fontWeight = FontWeight.Bold)
        TextField(
            value = nombre,
            onValueChange = { nombre = it },
            placeholder = { Text("Ingresa Nombre") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(12.dp))

        ComboJuego(
            juegoSeleccionado = juegoSeleccionado,
            onJuegoSeleccionado = { juegoSeleccionado = it }
        )
        Spacer(modifier = Modifier.height(12.dp))

        Text(text = "Fecha de registro:", fontWeight = FontWeight.Bold)
        TextField(
            value = fechaRegistro,
            onValueChange = { fechaRegistro = it },
            placeholder = { Text("AAAA-MM-DD") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(12.dp))

        ComboFijo(
            titulo = "Clasificación",
            opciones = OPCIONES_CLASIFICACION,
            seleccion = clasificacion,
            onSeleccion = { clasificacion = it }
        )
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                val idActual = idEditando
                val idJuego = juegoSeleccionado?.id ?: 0

                if (nombre.isBlank() || fechaRegistro.isBlank() || clasificacion.isBlank()) {
                    Toast.makeText(context, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                } else if (!fechaValida(fechaRegistro.trim())) {
                    Toast.makeText(context, "La fecha debe tener formato AAAA-MM-DD", Toast.LENGTH_SHORT).show()
                } else {
                    scope.launch {
                        try {
                            val respuesta = if (idActual == null) {
                                api.registrarCategoria(nombre.trim(), idJuego, fechaRegistro.trim(), clasificacion)
                            } else {
                                api.modificarCategoria(idActual, nombre.trim(), idJuego, fechaRegistro.trim(), clasificacion)
                            }

                            if (respuesta.isSuccessful) {
                                Toast.makeText(
                                    context,
                                    if (idActual == null) "Categoría registrada con éxito" else "Categoría modificada con éxito",
                                    Toast.LENGTH_SHORT
                                ).show()
                                nombre = ""
                                juegoSeleccionado = null
                                fechaRegistro = fechaHoy()
                                clasificacion = ""
                                idEditando = null
                                categorias.clear()
                                categorias.addAll(api.buscarCategorias())
                            } else {
                                Toast.makeText(context, "El servidor rechazó la operación (${respuesta.code()})", Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            Log.e("API", "Error al guardar categoría: ${e.message}")
                            Toast.makeText(context, "Error de conexión con el servidor", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1565C0),
                contentColor = Color.White
            )
        ) { Text(if (idEditando == null) "Guardar" else "Actualizar") }

        if (idEditando != null) {
            Button(
                onClick = {
                    idEditando = null
                    nombre = ""
                    juegoSeleccionado = null
                    fechaRegistro = fechaHoy()
                    clasificacion = ""
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.DarkGray,
                    contentColor = Color.White
                )
            ) { Text("Cancelar edición") }
        }

        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Lista de Categorías", fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))

        if (categorias.isEmpty()) {
            Text("Todavía no hay registros agregados.")
        } else {
            categorias.forEachIndexed { index, categoria ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .background(if (index % 2 == 0) Color(0xFFF0F0F0) else Color(0xFFE3EAF2))
                        .padding(12.dp)
                ) {
                    Text("Registro ${index + 1}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Nombre: ${categoria.nombre}")
                    Text("Juegos: ${categoria.juegos ?: "—"}")
                    Text("Fecha de registro: ${categoria.fechaRegistro ?: "—"}")
                    Text("Clasificación: ${categoria.clasificacion ?: "—"}")
                    Spacer(modifier = Modifier.height(8.dp))

                    BotonesRegistro(
                        onEditar = {
                            nombre = categoria.nombre
                            juegoSeleccionado = categoria.idJuego?.let {
                                ModeloProducto(it, categoria.juegos ?: "", 0.0, 0, "")
                            }
                            fechaRegistro = categoria.fechaRegistro ?: fechaHoy()
                            clasificacion = categoria.clasificacion ?: ""
                            idEditando = categoria.id
                            scope.launch { scrollState.animateScrollTo(0) }
                        },
                        onEliminar = {
                            scope.launch {
                                try {
                                    val respuesta = api.eliminarCategoria(categoria.id)
                                    if (respuesta.isSuccessful) {
                                        Toast.makeText(context, "Categoría eliminada con éxito", Toast.LENGTH_SHORT).show()
                                        if (idEditando == categoria.id) {
                                            idEditando = null
                                            nombre = ""
                                            juegoSeleccionado = null
                                            fechaRegistro = fechaHoy()
                                            clasificacion = ""
                                        }
                                        categorias.remove(categoria)
                                    } else {
                                        Toast.makeText(context, "No se pudo eliminar (¿está en uso?)", Toast.LENGTH_SHORT).show()
                                    }
                                } catch (e: Exception) {
                                    Log.e("API", "Error al eliminar categoría: ${e.message}")
                                }
                            }
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Total de registros: ${categorias.size}", fontWeight = FontWeight.Bold)
    }
}

//  JUEGOS
@Composable
fun VistaJuegos(navController: NavHostController, modifier: Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    val productos = remember { mutableStateListOf<ModeloProducto>() }

    var nombre by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var anio by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf<ModeloCategoria?>(null) }
    var reinicioCombo by remember { mutableStateOf(0) }
    var idEditando by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) {
        try {
            productos.clear()
            productos.addAll(api.buscarProductos())
        } catch (e: Exception) {
            Log.e("API", "Error al cargar juegos: ${e.message}")
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(24.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Top
    ) {
        Button(
            onClick = {
                navController.navigate("VistaMenu") {
                    popUpTo("VistaMenu") { inclusive = false }
                    launchSingleTop = true
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = Color.Blue
            )
        ) { Text("← Menú") }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Juegos",
            fontSize = 25.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))

        Text(text = "Nombre:", fontWeight = FontWeight.Bold)
        TextField(
            value = nombre,
            onValueChange = { nombre = it },
            placeholder = { Text("Ingresa Nombre") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(12.dp))

        Text(text = "Precio:", fontWeight = FontWeight.Bold)
        TextField(
            value = precio,
            onValueChange = { precio = it },
            placeholder = { Text("Ingresa Precio") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(12.dp))

        Text(text = "Año de salida:", fontWeight = FontWeight.Bold)
        TextField(
            value = anio,
            onValueChange = { anio = it },
            placeholder = { Text("Ingresa Año de salida") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(12.dp))

        key(reinicioCombo) {
            ComboCategoria(
                categoriaSeleccionada = categoria,
                onCategoriaSeleccionada = { categoria = it }
            )
        }
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                val precioNumero = precio.trim().toDoubleOrNull()
                val anioNumero = anio.trim().toIntOrNull()
                val categoriaElegida = categoria
                val idActual = idEditando

                if (nombre.isBlank() || precio.isBlank() || anio.isBlank() || categoriaElegida == null) {
                    Toast.makeText(context, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                } else if (precioNumero == null || anioNumero == null) {
                    Toast.makeText(context, "Precio y año deben ser números", Toast.LENGTH_SHORT).show()
                } else {
                    scope.launch {
                        try {
                            val respuesta = if (idActual == null) {
                                api.registrarProducto(nombre.trim(), precioNumero, categoriaElegida.id, anioNumero)
                            } else {
                                api.modificarProducto(idActual, nombre.trim(), precioNumero, categoriaElegida.id, anioNumero)
                            }

                            if (respuesta.isSuccessful) {
                                Toast.makeText(
                                    context,
                                    if (idActual == null) "Juego registrado con éxito" else "Juego modificado con éxito",
                                    Toast.LENGTH_SHORT
                                ).show()
                                nombre = ""
                                precio = ""
                                categoria = null
                                reinicioCombo++
                                anio = ""
                                idEditando = null
                                productos.clear()
                                productos.addAll(api.buscarProductos())
                            } else {
                                Toast.makeText(context, "El servidor rechazó la operación (${respuesta.code()})", Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            Log.e("API", "Error al guardar juego: ${e.message}")
                            Toast.makeText(context, "Error de conexión con el servidor", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1565C0),
                contentColor = Color.White
            )
        ) { Text(if (idEditando == null) "Guardar" else "Actualizar") }

        if (idEditando != null) {
            Button(
                onClick = {
                    idEditando = null
                    nombre = ""
                    precio = ""
                    anio = ""
                    categoria = null
                    reinicioCombo++
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.DarkGray,
                    contentColor = Color.White
                )
            ) { Text("Cancelar edición") }
        }

        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Lista de Juegos", fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))

        if (productos.isEmpty()) {
            Text("Todavía no hay registros agregados.")
        } else {
            productos.forEachIndexed { index, producto ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .background(if (index % 2 == 0) Color(0xFFF0F0F0) else Color(0xFFE3EAF2))
                        .padding(12.dp)
                ) {
                    Text("Registro ${index + 1}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Nombre: ${producto.nombre}")
                    Text("Precio: ${producto.precio}")
                    Text("Año de salida: ${producto.anioSalida ?: "—"}")
                    Text("Categoría: ${producto.nombreCategoria}")
                    Spacer(modifier = Modifier.height(8.dp))

                    BotonesRegistro(
                        onEditar = {
                            nombre = producto.nombre
                            precio = producto.precio.toString()
                            anio = producto.anioSalida?.toString() ?: ""
                            categoria = ModeloCategoria(producto.idCategoria, producto.nombreCategoria)
                            idEditando = producto.id
                            scope.launch { scrollState.animateScrollTo(0) }
                        },
                        onEliminar = {
                            scope.launch {
                                try {
                                    val respuesta = api.eliminarProducto(producto.id)
                                    if (respuesta.isSuccessful) {
                                        Toast.makeText(context, "Juego eliminado con éxito", Toast.LENGTH_SHORT).show()
                                        if (idEditando == producto.id) {
                                            idEditando = null
                                            nombre = ""
                                            precio = ""
                                            anio = ""
                                            categoria = null
                                            reinicioCombo++
                                        }
                                        productos.remove(producto)
                                    } else {
                                        Toast.makeText(context, "No se pudo eliminar", Toast.LENGTH_SHORT).show()
                                    }
                                } catch (e: Exception) {
                                    Log.e("API", "Error al eliminar juego: ${e.message}")
                                }
                            }
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Total de registros: ${productos.size}", fontWeight = FontWeight.Bold)
    }
}

//  PLATAFORMAS
@Composable
fun VistaPlataformas(navController: NavHostController, modifier: Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    val plataformas = remember { mutableStateListOf<ModeloPlataforma>() }
    var nombre by remember { mutableStateOf("") }
    var fabricante by remember { mutableStateOf("") }
    var anio by remember { mutableStateOf("") }
    var generacion by remember { mutableStateOf("") }
    var juegoSeleccionado by remember { mutableStateOf<ModeloProducto?>(null) }
    var idEditando by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) {
        try {
            plataformas.clear()
            plataformas.addAll(api.buscarPlataformas())
        } catch (e: Exception) {
            Log.e("API", "Error al buscar plataformas: ${e.message}")
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(24.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Top
    ) {
        Button(
            onClick = {
                navController.navigate("VistaMenu") {
                    popUpTo("VistaMenu") { inclusive = false }
                    launchSingleTop = true
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = Color.Blue
            )
        ) { Text("← Menú") }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Plataformas",
            fontSize = 25.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))

        Text(text = "Nombre:", fontWeight = FontWeight.Bold)
        TextField(
            value = nombre,
            onValueChange = { nombre = it },
            placeholder = { Text("Ingresa Nombre") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(12.dp))

        Text(text = "Fabricante:", fontWeight = FontWeight.Bold)
        TextField(
            value = fabricante,
            onValueChange = { fabricante = it },
            placeholder = { Text("Ingresa Fabricante") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(12.dp))

        Text(text = "Año de salida:", fontWeight = FontWeight.Bold)
        TextField(
            value = anio,
            onValueChange = { anio = it },
            placeholder = { Text("Ingresa Año de salida") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(12.dp))

        Text(text = "Generación:", fontWeight = FontWeight.Bold)
        TextField(
            value = generacion,
            onValueChange = { generacion = it },
            placeholder = { Text("Ingresa Generación (ej. 8)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(12.dp))

        ComboJuego(
            juegoSeleccionado = juegoSeleccionado,
            onJuegoSeleccionado = { juegoSeleccionado = it }
        )
        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                val anioNumero = anio.trim().toIntOrNull()
                val generacionNumero = generacion.trim().toIntOrNull()
                val idActual = idEditando
                val idJuego = juegoSeleccionado?.id ?: 0

                if (nombre.isBlank() || fabricante.isBlank() || anio.isBlank() || generacion.isBlank()) {
                    Toast.makeText(context, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                } else if (anioNumero == null || generacionNumero == null) {
                    Toast.makeText(context, "Año y generación deben ser números", Toast.LENGTH_SHORT).show()
                } else {
                    scope.launch {
                        try {
                            val respuesta = if (idActual == null) {
                                api.registrarPlataforma(nombre.trim(), fabricante.trim(), anioNumero, idJuego, generacionNumero)
                            } else {
                                api.modificarPlataforma(idActual, nombre.trim(), fabricante.trim(), anioNumero, idJuego, generacionNumero)
                            }

                            if (respuesta.isSuccessful) {
                                Toast.makeText(
                                    context,
                                    if (idActual == null) "Plataforma registrada con éxito" else "Plataforma modificada con éxito",
                                    Toast.LENGTH_SHORT
                                ).show()
                                nombre = ""
                                fabricante = ""
                                anio = ""
                                generacion = ""
                                juegoSeleccionado = null
                                idEditando = null
                                plataformas.clear()
                                plataformas.addAll(api.buscarPlataformas())
                            } else {
                                Toast.makeText(context, "El servidor rechazó la operación (${respuesta.code()})", Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            Log.e("API", "Error al guardar plataforma: ${e.message}")
                            Toast.makeText(context, "Error de conexión con el servidor", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1565C0),
                contentColor = Color.White
            )
        ) { Text(if (idEditando == null) "Guardar" else "Actualizar") }

        if (idEditando != null) {
            Button(
                onClick = {
                    idEditando = null
                    nombre = ""
                    fabricante = ""
                    anio = ""
                    generacion = ""
                    juegoSeleccionado = null
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.DarkGray,
                    contentColor = Color.White
                )
            ) { Text("Cancelar edición") }
        }

        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Lista de Plataformas", fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))

        if (plataformas.isEmpty()) {
            Text("Todavía no hay registros agregados.")
        } else {
            plataformas.forEachIndexed { index, plataforma ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .background(if (index % 2 == 0) Color(0xFFF0F0F0) else Color(0xFFE3EAF2))
                        .padding(12.dp)
                ) {
                    Text("Registro ${index + 1}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Nombre: ${plataforma.nombre}")
                    Text("Fabricante: ${plataforma.fabricante ?: "—"}")
                    Text("Año de salida: ${plataforma.anioSalida ?: "—"}")
                    Text("Generación: ${plataforma.generacion ?: "—"}")
                    Text("Juegos: ${plataforma.juegos ?: "—"}")
                    Spacer(modifier = Modifier.height(8.dp))

                    BotonesRegistro(
                        onEditar = {
                            nombre = plataforma.nombre
                            fabricante = plataforma.fabricante ?: ""
                            anio = plataforma.anioSalida?.toString() ?: ""
                            generacion = plataforma.generacion?.toString() ?: ""
                            juegoSeleccionado = plataforma.idJuego?.let {
                                ModeloProducto(it, plataforma.juegos ?: "", 0.0, 0, "")
                            }
                            idEditando = plataforma.id
                            scope.launch { scrollState.animateScrollTo(0) }
                        },
                        onEliminar = {
                            scope.launch {
                                try {
                                    val respuesta = api.eliminarPlataforma(plataforma.id)
                                    if (respuesta.isSuccessful) {
                                        Toast.makeText(context, "Plataforma eliminada con éxito", Toast.LENGTH_SHORT).show()
                                        if (idEditando == plataforma.id) {
                                            idEditando = null
                                            nombre = ""
                                            fabricante = ""
                                            anio = ""
                                            generacion = ""
                                            juegoSeleccionado = null
                                        }
                                        plataformas.remove(plataforma)
                                    } else {
                                        Toast.makeText(context, "No se pudo eliminar (¿está en uso?)", Toast.LENGTH_SHORT).show()
                                    }
                                } catch (e: Exception) {
                                    Log.e("API", "Error al eliminar plataforma: ${e.message}")
                                }
                            }
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Total de registros: ${plataformas.size}", fontWeight = FontWeight.Bold)
    }
}

//  DESARROLLADORAS
@Composable
fun VistaDesarrolladoras(navController: NavHostController, modifier: Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    val desarrolladoras = remember { mutableStateListOf<ModeloDesarrolladora>() }

    var nombre by remember { mutableStateOf("") }
    var pais by remember { mutableStateOf("") }
    var fundacion by remember { mutableStateOf("") }
    var juegoSeleccionado by remember { mutableStateOf<ModeloProducto?>(null) }
    var idEditando by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) {
        try {
            desarrolladoras.clear()
            desarrolladoras.addAll(api.buscarDesarrolladoras())
        } catch (e: Exception) {
            Log.e("API", "Error al cargar desarrolladoras: ${e.message}")
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(24.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Top
    ) {
        Button(
            onClick = {
                navController.navigate("VistaMenu") {
                    popUpTo("VistaMenu") { inclusive = false }
                    launchSingleTop = true
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = Color.Blue
            )
        ) { Text("← Menú") }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Desarrolladoras",
            fontSize = 25.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))

        Text(text = "Nombre:", fontWeight = FontWeight.Bold)
        TextField(
            value = nombre,
            onValueChange = { nombre = it },
            placeholder = { Text("Ingresa Nombre") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(12.dp))

        Text(text = "País:", fontWeight = FontWeight.Bold)
        TextField(
            value = pais,
            onValueChange = { pais = it },
            placeholder = { Text("Ingresa País") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(12.dp))

        Text(text = "Fundación:", fontWeight = FontWeight.Bold)
        TextField(
            value = fundacion,
            onValueChange = { fundacion = it },
            placeholder = { Text("Ingresa Año de fundación") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(12.dp))

        ComboJuego(
            juegoSeleccionado = juegoSeleccionado,
            onJuegoSeleccionado = { juegoSeleccionado = it }
        )
        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                val fundacionNumero = fundacion.trim().toIntOrNull()
                val idActual = idEditando
                val idJuego = juegoSeleccionado?.id ?: 0

                if (nombre.isBlank() || pais.isBlank() || fundacion.isBlank()) {
                    Toast.makeText(context, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                } else if (fundacionNumero == null) {
                    Toast.makeText(context, "La fundación debe ser un número", Toast.LENGTH_SHORT).show()
                } else {
                    scope.launch {
                        try {
                            val respuesta = if (idActual == null) {
                                api.registrarDesarrolladora(nombre.trim(), pais.trim(), fundacionNumero, idJuego)
                            } else {
                                api.modificarDesarrolladora(idActual, nombre.trim(), pais.trim(), fundacionNumero, idJuego)
                            }

                            if (respuesta.isSuccessful) {
                                Toast.makeText(
                                    context,
                                    if (idActual == null) "Desarrolladora registrada con éxito" else "Desarrolladora modificada con éxito",
                                    Toast.LENGTH_SHORT
                                ).show()
                                nombre = ""
                                pais = ""
                                fundacion = ""
                                juegoSeleccionado = null
                                idEditando = null
                                desarrolladoras.clear()
                                desarrolladoras.addAll(api.buscarDesarrolladoras())
                            } else {
                                Toast.makeText(context, "El servidor rechazó la operación (${respuesta.code()})", Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            Log.e("API", "Error al guardar desarrolladora: ${e.message}")
                            Toast.makeText(context, "Error de conexión con el servidor", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1565C0),
                contentColor = Color.White
            )
        ) { Text(if (idEditando == null) "Guardar" else "Actualizar") }

        if (idEditando != null) {
            Button(
                onClick = {
                    idEditando = null
                    nombre = ""
                    pais = ""
                    fundacion = ""
                    juegoSeleccionado = null
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.DarkGray,
                    contentColor = Color.White
                )
            ) { Text("Cancelar edición") }
        }

        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Lista de Desarrolladoras", fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))

        if (desarrolladoras.isEmpty()) {
            Text("Todavía no hay registros agregados.")
        } else {
            desarrolladoras.forEachIndexed { index, desarrolladora ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .background(if (index % 2 == 0) Color(0xFFF0F0F0) else Color(0xFFE3EAF2))
                        .padding(12.dp)
                ) {
                    Text("Registro ${index + 1}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Nombre: ${desarrolladora.nombre}")
                    Text("País: ${desarrolladora.pais ?: "—"}")
                    Text("Fundación: ${desarrolladora.fundacion ?: "—"}")
                    Text("Juegos: ${desarrolladora.juegos ?: "—"}")
                    Spacer(modifier = Modifier.height(8.dp))

                    BotonesRegistro(
                        onEditar = {
                            nombre = desarrolladora.nombre
                            pais = desarrolladora.pais ?: ""
                            fundacion = desarrolladora.fundacion?.toString() ?: ""
                            juegoSeleccionado = desarrolladora.idJuego?.let {
                                ModeloProducto(it, desarrolladora.juegos ?: "", 0.0, 0, "")
                            }
                            idEditando = desarrolladora.id
                            scope.launch { scrollState.animateScrollTo(0) }
                        },
                        onEliminar = {
                            scope.launch {
                                try {
                                    val respuesta = api.eliminarDesarrolladora(desarrolladora.id)
                                    if (respuesta.isSuccessful) {
                                        Toast.makeText(context, "Desarrolladora eliminada con éxito", Toast.LENGTH_SHORT).show()
                                        if (idEditando == desarrolladora.id) {
                                            idEditando = null
                                            nombre = ""
                                            pais = ""
                                            fundacion = ""
                                            juegoSeleccionado = null
                                        }
                                        desarrolladoras.remove(desarrolladora)
                                    } else {
                                        Toast.makeText(context, "No se pudo eliminar", Toast.LENGTH_SHORT).show()
                                    }
                                } catch (e: Exception) {
                                    Log.e("API", "Error al eliminar desarrolladora: ${e.message}")
                                }
                            }
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Total de registros: ${desarrolladoras.size}", fontWeight = FontWeight.Bold)
    }
}

@Composable
fun VistaInicioSesion(navController: NavHostController, modifier: Modifier) {
    Image(
        painter = painterResource(R.drawable.fondito2),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize()
    )
    val context = LocalContext.current

    var usuario: String by remember { mutableStateOf("") }
    var contrasena: String by remember { mutableStateOf("") }
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Center
    ) {

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Inicio de Sesión",
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Usuario:")
        TextField(
            value = usuario,
            onValueChange = { usuario = it },
            placeholder = { Text("Ingresa tu usuario") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Contraseña:")
        TextField(
            value = contrasena,
            onValueChange = { contrasena = it },
            placeholder = { Text("Ingresa tu contraseña") },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation()
        )
        Spacer(modifier = Modifier.height(24.dp))
        val scope = rememberCoroutineScope()

        Button(
            onClick = {
                scope.launch {
                    try {
                        val respuesta = api.iniciarSesion(usuario, contrasena)
                        val id: String = respuesta.body().toString().trim()

                        if (id.toDoubleOrNull() != null) {
                            val preferencias = Preferencias(context)
                            preferencias.guardar("id", id)

                            navController.navigate("VistaMenu") {
                                popUpTo("VistaInicioSesion") { inclusive = true }
                            }
                        } else {
                            Toast.makeText(context, "Usuario y/o contraseña incorrecto(s).", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Log.e("API", "Error al iniciar sesión: ${e.message}")
                        Toast.makeText(context, "Error de conexión con el servidor", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Iniciar sesión")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AppContentPreview() {
    Practica3Theme {
        AppContent()
    }
}