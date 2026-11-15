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


data class ModeloCategoria(
    val id: Int,
    val nombre: String
)

data class ModeloProducto(
    val id: Int,
    val nombre: String,
    val precio: Double,
    val idCategoria: Int,
    val nombreCategoria: String
)

data class ModeloPlataforma(
    val id: Int,
    val nombre: String,
    val fabricante: String?,
    val anioSalida: Int?
)

data class ModeloDesarrolladora(
    val id: Int,
    val nombre: String,
    val pais: String?,
    val fundacion: Int?
)


interface ApiService {
    @POST("iniciarSesion.php")
    @FormUrlEncoded
    suspend fun iniciarSesion(
        @Field("Nombre") nombreUsuario: String,
        @Field("Contrasena") contrasena: String
    ): Response<String>



        @GET("categorias.php?buscar")
        suspend fun buscarCategorias():
                List<ModeloCategoria>

        @GET("productos.php?buscar")
        suspend fun buscarProductos():
                List<ModeloProducto>

        @POST("productos.php?registrar")
        @FormUrlEncoded
        suspend fun registrarProducto(
            @Field("nombre") nombre: String,
            @Field("precio") precio: Double,
            @Field("categoria") categoria: Int
        ): Response<Unit>

        @POST("productos.php?eliminar")
        @FormUrlEncoded
        suspend fun eliminarProducto(
            @Field("id") id: Int
        ): Response<Unit>
    @POST("categorias.php?registrar")
    @FormUrlEncoded
    suspend fun registrarCategoria(
        @Field("nombre") nombre: String
    ): Response<Unit>

    @POST("categorias.php?eliminar")
    @FormUrlEncoded
    suspend fun eliminarCategoria(
        @Field("id") id: Int
    ): Response<Unit>


    @GET("plataformas.php?buscar")
    suspend fun buscarPlataformas(): List<ModeloPlataforma>

    @POST("plataformas.php?registrar")
    @FormUrlEncoded
    suspend fun registrarPlataforma(
        @Field("nombre") nombre: String,
        @Field("fabricante") fabricante: String,
        @Field("anio") anio: Int
    ): Response<Unit>

    @POST("plataformas.php?eliminar")
    @FormUrlEncoded
    suspend fun eliminarPlataforma(
        @Field("id") id: Int
    ): Response<Unit>

    @GET("desarrolladoras.php?buscar")
    suspend fun buscarDesarrolladoras(): List<ModeloDesarrolladora>

    @POST("desarrolladoras.php?registrar")
    @FormUrlEncoded
    suspend fun registrarDesarrolladora(
        @Field("nombre") nombre: String,
        @Field("pais") pais: String,
        @Field("fundacion") fundacion: Int
    ): Response<Unit>

    @POST("desarrolladoras.php?eliminar")
    @FormUrlEncoded
    suspend fun eliminarDesarrolladora(
        @Field("id") id: Int
    ): Response<Unit>
    }

val retrofit = Retrofit.Builder()
    .baseUrl(
        "https://boxed-rap-diagnostic-univ.trycloudflare.com/AW/ACT4/api/"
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
@Composable
fun AppContent(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val preferencias = Preferencias(context)

    // Evaluamos si ya hay un ID guardado en las preferencias del teléfono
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
@Composable
fun VistaCategorias(navController: NavHostController, modifier: Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val categorias = remember { mutableStateListOf<ModeloCategoria>() }
    var nombre by remember { mutableStateOf("") }

    // Carga la lista desde la BD al abrir la pantalla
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
            .verticalScroll(rememberScrollState())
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

        Button(
            onClick = {
                if (nombre.isBlank()) {
                    Toast.makeText(context, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                } else {
                    scope.launch {
                        try {
                            api.registrarCategoria(nombre.trim())
                            Toast.makeText(context, "Categoría registrada con éxito", Toast.LENGTH_SHORT).show()
                            nombre = ""
                            categorias.clear()
                            categorias.addAll(api.buscarCategorias())
                        } catch (e: Exception) {
                            Log.e("API", "Error al registrar categoría: ${e.message}")
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1565C0),
                contentColor = Color.White
            )
        ) { Text("Guardar") }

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
                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            scope.launch {
                                try {
                                    api.eliminarCategoria(categoria.id)
                                    Toast.makeText(context, "Categoría eliminada con éxito", Toast.LENGTH_SHORT).show()
                                    categorias.removeAt(index)
                                } catch (e: Exception) {
                                    Log.e("API", "Error al eliminar categoría: ${e.message}")
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFC62828),
                            contentColor = Color.White
                        )
                    ) { Text("Eliminar") }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Total de registros: ${categorias.size}", fontWeight = FontWeight.Bold)
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VistaJuegos(navController: NavHostController, modifier: Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val categorias = remember { mutableStateListOf<ModeloCategoria>() }
    val productos = remember { mutableStateListOf<ModeloProducto>() }

    var nombre by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf<ModeloCategoria?>(null) }
    var categoriaExpandida by remember { mutableStateOf(false) }

    // Llena el combo (tabla categorias) y la lista (tabla productos)
    LaunchedEffect(Unit) {
        try {
            categorias.clear()
            categorias.addAll(api.buscarCategorias())
            categoria = categorias.firstOrNull()

            productos.clear()
            productos.addAll(api.buscarProductos())
        } catch (e: Exception) {
            Log.e("API", "Error al cargar juegos: ${e.message}")
        }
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

        Text(text = "Categoría:", fontWeight = FontWeight.Bold)
        ExposedDropdownMenuBox(
            expanded = categoriaExpandida,
            onExpandedChange = { categoriaExpandida = !categoriaExpandida }
        ) {
            TextField(
                value = categoria?.nombre ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Selecciona una opción") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoriaExpandida)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )

            ExposedDropdownMenu(
                expanded = categoriaExpandida,
                onDismissRequest = { categoriaExpandida = false }
            ) {
                categorias.forEach { opcion ->
                    DropdownMenuItem(
                        text = { Text(opcion.nombre) },
                        onClick = {
                            categoria = opcion
                            categoriaExpandida = false
                        }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                val precioNumero = precio.toDoubleOrNull()
                val categoriaElegida = categoria

                if (nombre.isBlank() || precio.isBlank() || categoriaElegida == null) {
                    Toast.makeText(context, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                } else if (precioNumero == null) {
                    Toast.makeText(context, "El precio debe ser un número", Toast.LENGTH_SHORT).show()
                } else {
                    scope.launch {
                        try {
                            api.registrarProducto(nombre.trim(), precioNumero, categoriaElegida.id)
                            Toast.makeText(context, "Juego registrado con éxito", Toast.LENGTH_SHORT).show()
                            nombre = ""
                            precio = ""
                            categoria = categorias.firstOrNull()
                            productos.clear()
                            productos.addAll(api.buscarProductos())
                        } catch (e: Exception) {
                            Log.e("API", "Error al registrar juego: ${e.message}")
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1565C0),
                contentColor = Color.White
            )
        ) { Text("Guardar") }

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
                    Text("Categoría: ${producto.nombreCategoria}")
                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            scope.launch {
                                try {
                                    api.eliminarProducto(producto.id)
                                    Toast.makeText(context, "Juego eliminado con éxito", Toast.LENGTH_SHORT).show()
                                    productos.removeAt(index)
                                } catch (e: Exception) {
                                    Log.e("API", "Error al eliminar juego: ${e.message}")
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFC62828),
                            contentColor = Color.White
                        )
                    ) { Text("Eliminar") }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Total de registros: ${productos.size}", fontWeight = FontWeight.Bold)
    }
}


@Composable
fun VistaPlataformas(navController: NavHostController, modifier: Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val plataformas = remember { mutableStateListOf<ModeloPlataforma>() }
    var nombre by remember { mutableStateOf("") }
    var fabricante by remember { mutableStateOf("") }
    var anio by remember { mutableStateOf("") }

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
            .verticalScroll(rememberScrollState())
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

        Button(
            onClick = {
                val anioNumero = anio.trim().toIntOrNull()

                if (nombre.isBlank() || fabricante.isBlank() || anio.isBlank()) {
                    Toast.makeText(context, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                } else if (anioNumero == null) {
                    Toast.makeText(context, "El año debe ser un número", Toast.LENGTH_SHORT).show()
                } else {
                    scope.launch {
                        try {
                            val respuesta = api.registrarPlataforma(nombre.trim(), fabricante.trim(), anioNumero)
                            if (respuesta.isSuccessful) {
                                Toast.makeText(context, "Plataforma registrada con éxito", Toast.LENGTH_SHORT).show()
                                nombre = ""
                                fabricante = ""
                                anio = ""
                                plataformas.clear()
                                plataformas.addAll(api.buscarPlataformas())
                            } else {
                                Toast.makeText(context, "El servidor rechazó el registro (${respuesta.code()})", Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            Log.e("API", "Error al registrar plataforma: ${e.message}")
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
        ) { Text("Guardar") }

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
                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            scope.launch {
                                try {
                                    val respuesta = api.eliminarPlataforma(plataforma.id)
                                    if (respuesta.isSuccessful) {
                                        Toast.makeText(context, "Plataforma eliminada con éxito", Toast.LENGTH_SHORT).show()
                                        plataformas.removeAt(index)
                                    } else {
                                        Toast.makeText(context, "No se pudo eliminar (¿está en uso?)", Toast.LENGTH_SHORT).show()
                                    }
                                } catch (e: Exception) {
                                    Log.e("API", "Error al eliminar plataforma: ${e.message}")
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFC62828),
                            contentColor = Color.White
                        )
                    ) { Text("Eliminar") }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Total de registros: ${plataformas.size}", fontWeight = FontWeight.Bold)
    }
}


@Composable
fun VistaDesarrolladoras(navController: NavHostController, modifier: Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val desarrolladoras = remember { mutableStateListOf<ModeloDesarrolladora>() }
    var nombre by remember { mutableStateOf("") }
    var pais by remember { mutableStateOf("") }
    var fundacion by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        try {
            desarrolladoras.clear()
            desarrolladoras.addAll(api.buscarDesarrolladoras())
        } catch (e: Exception) {
            Log.e("API", "Error al buscar desarrolladoras: ${e.message}")
        }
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

        Button(
            onClick = {
                val fundacionNumero = fundacion.trim().toIntOrNull()

                if (nombre.isBlank() || pais.isBlank() || fundacion.isBlank()) {
                    Toast.makeText(context, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                } else if (fundacionNumero == null) {
                    Toast.makeText(context, "La fundación debe ser un número", Toast.LENGTH_SHORT).show()
                } else {
                    scope.launch {
                        try {
                            val respuesta = api.registrarDesarrolladora(nombre.trim(), pais.trim(), fundacionNumero)
                            if (respuesta.isSuccessful) {
                                Toast.makeText(context, "Desarrolladora registrada con éxito", Toast.LENGTH_SHORT).show()
                                nombre = ""
                                pais = ""
                                fundacion = ""
                                desarrolladoras.clear()
                                desarrolladoras.addAll(api.buscarDesarrolladoras())
                            } else {
                                Toast.makeText(context, "El servidor rechazó el registro (${respuesta.code()})", Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            Log.e("API", "Error al registrar desarrolladora: ${e.message}")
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
        ) { Text("Guardar") }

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
                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            scope.launch {
                                try {
                                    val respuesta = api.eliminarDesarrolladora(desarrolladora.id)
                                    if (respuesta.isSuccessful) {
                                        Toast.makeText(context, "Desarrolladora eliminada con éxito", Toast.LENGTH_SHORT).show()
                                        desarrolladoras.removeAt(index)
                                    } else {
                                        Toast.makeText(context, "No se pudo eliminar (¿está en uso?)", Toast.LENGTH_SHORT).show()
                                    }
                                } catch (e: Exception) {
                                    Log.e("API", "Error al eliminar desarrolladora: ${e.message}")
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFC62828),
                            contentColor = Color.White
                        )
                    ) { Text("Eliminar") }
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
            painter = painterResource(R.drawable.fondo_inicio),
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
            // Aquí irán nuestras cajas de texto y botones.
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
