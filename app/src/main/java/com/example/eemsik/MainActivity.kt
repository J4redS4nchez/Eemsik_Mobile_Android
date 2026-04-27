package com.example.eemsik

import androidx.compose.ui.zIndex
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.graphics.SolidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem


import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLException
import com.yausername.youtubedl_android.YoutubeDLRequest
import java.io.File
import java.io.FileInputStream


import androidx.compose.ui.platform.LocalClipboardManager

import com.yausername.youtubedl_android.YoutubeDL.UpdateChannel


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        WindowCompat.setDecorFitsSystemWindows(window, false)

        val controlador_barras = WindowInsetsControllerCompat(window, window.decorView)
        controlador_barras.hide(WindowInsetsCompat.Type.systemBars())
        controlador_barras.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE


        try {
            YoutubeDL.getInstance().init(this)
            FFmpeg.getInstance().init(this)

            Thread {
                try {
                    YoutubeDL.getInstance().updateYoutubeDL(this, UpdateChannel.STABLE)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }.start()

        } catch (e: YoutubeDLException) {
            e.printStackTrace()
        }
        setContent {
            PantallaPrincipal()
        }
    }
}

@Composable
fun PantallaPrincipal() {
    var mostrarSplash by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(2000)
        mostrarSplash = false
    }

    if (mostrarSplash) {
        PantallaSplash()
    } else {
        PantallaInicio()
    }
}

@Composable
fun PantallaSplash() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF171717)),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.entrada_eemsik),
            contentDescription = "Entrada Eemsik",
            modifier = Modifier.size(220.dp)
        )
    }
}




@Composable
fun PantallaInicio() {
    val focus_manager = LocalFocusManager.current
    val teclado = LocalSoftwareKeyboardController.current
    val contexto = LocalContext.current
    val scope = rememberCoroutineScope()

    var combobox_expandido by remember { mutableStateOf(false) }
    var opcion_seleccionada by remember { mutableStateOf(" • • • ") }
    var texto_url by remember { mutableStateOf("") }
    var progreso_descarga by remember { mutableStateOf(0f) }
    var preparando_descarga by remember { mutableStateOf(false) }
    var descarga_en_proceso by remember { mutableStateOf(false) }

    val mostrar_boton_descargar = texto_url.isNotBlank() &&
            opcion_seleccionada != " • • • " &&
            !preparando_descarga &&
            !descarga_en_proceso
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF171717))
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) {
                focus_manager.clearFocus()
                teclado?.hide()
                combobox_expandido = false
            }
            .padding(horizontal = 16.dp, vertical = 20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .zIndex(10f)
            ) {
                TarjetaSuperiorConUrl(
                    modifier = Modifier.fillMaxSize(),
                    expandido = combobox_expandido,
                    al_cambiar_expandido = { combobox_expandido = it },
                    opcion_seleccionada = opcion_seleccionada,
                    al_cambiar_opcion = { opcion_seleccionada = it },
                    texto_url = texto_url,
                    al_cambiar_texto_url = { texto_url = it }
                )

                if (combobox_expandido) {
                    MenuFormatoManual(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .offset(x = 20.dp, y = 135.dp),
                        opcion_seleccionada = opcion_seleccionada,
                        al_seleccionar = { opcion ->
                            opcion_seleccionada = opcion
                            combobox_expandido = false
                        }
                    )
                }
            }

            TarjetaConBarraDeProgreso(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                progreso = progreso_descarga
            )

            TarjetaInferiorConLogo(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                mostrar_boton_descargar = mostrar_boton_descargar,
                preparando_descarga = preparando_descarga,
                al_presionar_descargar = {
                    scope.launch {
                        preparando_descarga = true
                        descarga_en_proceso = true

                        val url_existe = verificarUrlYoutube(texto_url)
                        if (!url_existe) {
                            Toast.makeText(
                                contexto,
                                "No se encontro el URL",
                                Toast.LENGTH_SHORT
                            ).show()

                            texto_url = ""
                            preparando_descarga = false
                            descarga_en_proceso = false
                        } else {
                            if (
                                opcion_seleccionada.equals("Mp4", ignoreCase = true) ||
                                opcion_seleccionada.equals("Mp3", ignoreCase = true)
                            ) {
                                progreso_descarga = 0f

                                val actualizar_progreso: (Float) -> Unit = { progreso ->
                                    scope.launch {
                                        val progreso_normalizado = (progreso / 100f).coerceIn(0f, 1f)

                                        if (progreso_normalizado > 0f) {
                                            preparando_descarga = false
                                        }

                                        progreso_descarga = progreso_normalizado
                                    }
                                }

                                val descarga_correcta = if (opcion_seleccionada.equals("Mp4", ignoreCase = true)) {
                                    descargarVideoMp4Youtube(
                                        contexto = contexto,
                                        url_video = texto_url,
                                        al_actualizar_progreso = actualizar_progreso
                                    )
                                } else {
                                    descargarAudioMp3Youtube(
                                        contexto = contexto,
                                        url_video = texto_url,
                                        al_actualizar_progreso = actualizar_progreso
                                    )
                                }

                                progreso_descarga = 0f

                                if (descarga_correcta) {
                                    Toast.makeText(
                                        contexto,
                                        "Fin de la descarga",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    texto_url = ""
                                    preparando_descarga = false
                                    descarga_en_proceso = false
                                } else {
                                    Toast.makeText(
                                        contexto,
                                        "No se pudo descargar",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    preparando_descarga = false
                                    descarga_en_proceso = false
                                }
                            }
                        }
                    }
                }
            )
        }
    }
}




@Composable
fun TarjetaSuperiorConUrl(
    modifier: Modifier = Modifier,
    expandido: Boolean,
    al_cambiar_expandido: (Boolean) -> Unit,
    opcion_seleccionada: String,
    al_cambiar_opcion: (String) -> Unit,
    texto_url: String,
    al_cambiar_texto_url: (String) -> Unit
) {
    var textbox_enfocado by remember { mutableStateOf(false) }

    val portapapeles = LocalClipboardManager.current
    var hay_texto_copiado by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            val texto_copiado = portapapeles.getText()?.text
            hay_texto_copiado = !texto_copiado.isNullOrBlank()
            delay(500)
        }
    }

    Box(
        modifier = modifier
            .background(
                color = Color(0xFF0F0F0F),
                shape = RoundedCornerShape(28.dp)
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "URL",
                color = Color(0xFFEBEBEB),
                fontSize = 24.sp
            )

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = texto_url,
                    onValueChange = { al_cambiar_texto_url(it) },
                    singleLine = true,
                    textStyle = TextStyle(
                        color = Color(0xFFEBEBEB),
                        fontSize = 16.sp
                    ),
                    cursorBrush = SolidColor(Color(0xFFEBEBEB)),
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            color = Color(0xFF171717),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .onFocusChanged { estado_focus ->
                            textbox_enfocado = estado_focus.isFocused
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (texto_url.isEmpty() && !textbox_enfocado) {
                                Text(
                                    text = "• Pega aquí la URL",
                                    color = Color(0xFFEBEBEB),
                                    fontSize = 16.sp
                                )
                            }
                            innerTextField()
                        }
                    }
                )

                Spacer(modifier = Modifier.width(16.dp))

                BotonBasura(
                    al_presionar = {
                        al_cambiar_texto_url("")
                    }
                )
            }
        }

        ComboBoxFormato(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 20.dp, bottom = 20.dp),
            expandido = expandido,
            al_cambiar_expandido = al_cambiar_expandido,
            opcion_seleccionada = opcion_seleccionada
        )


        if (hay_texto_copiado) {
            BotonPegar(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 20.dp),
                al_presionar = {
                    val texto_copiado = portapapeles.getText()?.text

                    if (!texto_copiado.isNullOrBlank()) {
                        al_cambiar_texto_url(texto_copiado)
                    }
                }
            )
        }


    }
}


@Composable
fun TarjetaConBarraDeProgreso(
    modifier: Modifier = Modifier,
    progreso: Float
) {
    Box(
        modifier = modifier.background(
            color = Color(0xFF0F0F0F),
            shape = RoundedCornerShape(28.dp)
        ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .height(18.dp)
                .background(
                    color = Color(0xFF171717),
                    shape = RoundedCornerShape(12.dp)
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progreso.coerceIn(0f, 1f))
                    .height(18.dp)
                    .background(
                        color = Color(0xFFEBEBEB),
                        shape = RoundedCornerShape(12.dp)
                    )
            )
        }
    }
}




@Composable
fun TarjetaInferiorConLogo(
    modifier: Modifier = Modifier,
    mostrar_boton_descargar: Boolean,
    preparando_descarga: Boolean,
    al_presionar_descargar: () -> Unit
) {
    Box(
        modifier = modifier.background(
            color = Color(0xFF0F0F0F),
            shape = RoundedCornerShape(28.dp)
        )
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo_eemsik),
            contentDescription = "Logo Eemsik",
            modifier = Modifier
                .align(Alignment.Center)
                .size(150.dp)
        )
        if (preparando_descarga) {
            Text(
                text = "Preparando . . .",
                color = Color(0xFFEBEBEB),
                fontSize = 18.sp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 28.dp)
            )
        }

        if (mostrar_boton_descargar) {
            BotonDescargar(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 20.dp, end = 20.dp),
                al_presionar = al_presionar_descargar
            )
        }
    }
}






@Composable
fun ComboBoxFormato(
    modifier: Modifier = Modifier,
    expandido: Boolean,
    al_cambiar_expandido: (Boolean) -> Unit,
    opcion_seleccionada: String
) {
    val ancho_fijo = 92.dp
    val alto_boton = 44.dp

    Box(
        modifier = modifier
            .width(ancho_fijo)
            .height(alto_boton)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    color = Color(0xFF171717),
                    shape = RoundedCornerShape(8.dp)
                )
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) {
                    al_cambiar_expandido(!expandido)
                }
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = opcion_seleccionada,
                color = Color(0xFFEBEBEB),
                fontSize = 18.sp,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = if (expandido) "▲" else "▼",
                color = Color(0xFFEBEBEB),
                fontSize = 18.sp
            )
        }
    }
}





@Composable
fun MenuFormatoManual(
    modifier: Modifier = Modifier,
    opcion_seleccionada: String,
    al_seleccionar: (String) -> Unit
) {
    val opciones = listOf(" • • • ", "Mp4", "Mp3")
    val ancho_fijo = 92.dp

    Column(
        modifier = modifier
            .width(ancho_fijo)
            .background(
                color = Color(0xFF2F3136),
                shape = RoundedCornerShape(0.dp)
            )
            .border(2.dp, Color(0xFFEBEBEB))
            .zIndex(100f)
    ) {
        opciones.forEach { opcion ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) {
                        al_seleccionar(opcion)
                    }
                    .background(
                        if (opcion == opcion_seleccionada) Color(0xFF3A3D44) else Color.Transparent
                    )
                    .padding(horizontal = 14.dp, vertical = 14.dp)
            ) {
                Text(
                    text = opcion,
                    color = Color(0xFFEBEBEB),
                    fontSize = 18.sp
                )
            }
        }
    }
}





@Composable
fun BotonBasura(
    modifier: Modifier = Modifier,
    al_presionar: () -> Unit
) {
    var animando by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val escala by animateFloatAsState(
        targetValue = if (animando) 1.12f else 1f,
        animationSpec = tween(durationMillis = 90),
        label = "escala_boton_basura"
    )

    Image(
        painter = painterResource(id = R.drawable.x),
        contentDescription = "Eliminar URL",
        modifier = modifier
            .size(28.dp)
            .scale(escala)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) {
                scope.launch {
                    animando = true
                    al_presionar()
                    delay(90)
                    animando = false
                }
            }
    )
}





@Composable
fun BotonDescargar(
    modifier: Modifier = Modifier,
    al_presionar: () -> Unit
) {
    var animando by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val escala by animateFloatAsState(
        targetValue = if (animando) 1.12f else 1f,
        animationSpec = tween(durationMillis = 90),
        label = "escala_boton_descargar"
    )

    Image(
        painter = painterResource(id = R.drawable.descargar),
        contentDescription = "Descargar",
        modifier = modifier
            .size(28.dp)
            .scale(escala)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) {
                scope.launch {
                    animando = true
                    al_presionar()
                    delay(90)
                    animando = false
                }
            }
    )
}





@Composable
fun BotonPegar(
    modifier: Modifier = Modifier,
    al_presionar: () -> Unit
) {
    var animando by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val escala by animateFloatAsState(
        targetValue = if (animando) 1.12f else 1f,
        animationSpec = tween(durationMillis = 90),
        label = "escala_boton_pegar"
    )

    Image(
        painter = painterResource(id = R.drawable.pegar),
        contentDescription = "Pegar URL",
        modifier = modifier
            .size(28.dp)
            .scale(escala)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) {
                scope.launch {
                    animando = true
                    al_presionar()
                    delay(90)
                    animando = false
                }
            }
    )
}



@Composable
fun TarjetaBase(
    modifier: Modifier = Modifier,
    radio: Dp = 28.dp
) {
    Box(
        modifier = modifier.background(
            color = Color(0xFF0F0F0F),
            shape = RoundedCornerShape(radio)
        )
    )
}


suspend fun verificarUrlYoutube(url_ingresado: String): Boolean {
    return withContext(Dispatchers.IO) {
        try {
            val url_limpio = url_ingresado.trim()

            val es_youtube = url_limpio.contains("youtube.com/watch") ||
                    url_limpio.contains("youtube.com/shorts/") ||
                    url_limpio.contains("youtu.be/")

            if (!es_youtube) {
                return@withContext false
            }

            val url_codificado = URLEncoder.encode(url_limpio, "UTF-8")
            val url_oembed = URL("https://www.youtube.com/oembed?url=$url_codificado&format=json")

            val conexion = url_oembed.openConnection() as HttpURLConnection
            conexion.requestMethod = "GET"
            conexion.connectTimeout = 7000
            conexion.readTimeout = 7000

            val codigo_respuesta = conexion.responseCode
            conexion.disconnect()

            codigo_respuesta == 200
        } catch (e: Exception) {
            false
        }
    }
}





suspend fun descargarVideoMp4Youtube(
    contexto: Context,
    url_video: String,
    al_actualizar_progreso: (Float) -> Unit
): Boolean {
    return withContext(Dispatchers.IO) {
        try {
            val carpeta_temporal = File(
                contexto.cacheDir,
                "descargas_eemsik_${System.currentTimeMillis()}"
            )

            if (!carpeta_temporal.exists()) {
                carpeta_temporal.mkdirs()
            }

            val ruta_salida = File(
                carpeta_temporal,
                "%(title)s.%(ext)s"
            ).absolutePath

            val solicitud = YoutubeDLRequest(url_video.trim())

            solicitud.addOption("-f", "best[ext=mp4][height<=720]/best[ext=mp4]/best")
            solicitud.addOption("--no-playlist")
            solicitud.addOption("-o", ruta_salida)

            val id_proceso = "descarga_eemsik_${System.currentTimeMillis()}"

            YoutubeDL.getInstance().execute(
                solicitud,
                id_proceso
            ) { progress: Float, etaInSeconds: Long, line: String ->
                al_actualizar_progreso(progress)
            }


            println("EEMSIK_DEBUG: Descarga terminada")
            println("EEMSIK_DEBUG: Carpeta temporal: ${carpeta_temporal.absolutePath}")

            carpeta_temporal.listFiles()?.forEach { archivo ->
                println("EEMSIK_DEBUG: Archivo encontrado: ${archivo.name} - ${archivo.length()} bytes")
            }


            al_actualizar_progreso(100f)

            val archivo_descargado = carpeta_temporal
                .listFiles()
                ?.filter { archivo ->
                    archivo.isFile && archivo.length() > 0
                }
                ?.maxByOrNull { archivo ->
                    archivo.lastModified()
                }

            if (archivo_descargado == null) {
                carpeta_temporal.deleteRecursively()
                return@withContext false
            }

            val guardado = guardarVideoEnGaleriaEemsik(
                contexto = contexto,
                archivo_video = archivo_descargado
            )

            carpeta_temporal.deleteRecursively()

            guardado
        } catch (e: Exception) {
            println("EEMSIK_ERROR_DESCARGA: ${e.message}")
            e.printStackTrace()
            false
        }
    }
}





suspend fun descargarAudioMp3Youtube(
    contexto: Context,
    url_video: String,
    al_actualizar_progreso: (Float) -> Unit
): Boolean {
    return withContext(Dispatchers.IO) {
        val carpeta_temporal = File(
            contexto.cacheDir,
            "descargas_audio_eemsik_${System.currentTimeMillis()}"
        )

        try {
            if (!carpeta_temporal.exists()) {
                carpeta_temporal.mkdirs()
            }

            val ruta_salida = File(
                carpeta_temporal,
                "%(title)s.%(ext)s"
            ).absolutePath

            val solicitud = YoutubeDLRequest(url_video.trim())

            solicitud.addOption("-f", "bestaudio/best")
            solicitud.addOption("--no-playlist")
            solicitud.addOption("--force-ipv4")
            solicitud.addOption("--no-update")

            solicitud.addOption("--extract-audio")
            solicitud.addOption("--audio-format", "mp3")
            solicitud.addOption("--audio-quality", "0")

            solicitud.addOption("-o", ruta_salida)

            val id_proceso = "descarga_audio_eemsik_${System.currentTimeMillis()}"

            YoutubeDL.getInstance().execute(
                solicitud,
                id_proceso
            ) { progress: Float, etaInSeconds: Long, line: String ->
                println("EEMSIK_AUDIO_LINEA: $line")
                al_actualizar_progreso(progress)
            }

            println("EEMSIK_DEBUG_AUDIO: Descarga terminada")
            println("EEMSIK_DEBUG_AUDIO: Carpeta temporal: ${carpeta_temporal.absolutePath}")

            carpeta_temporal.listFiles()?.forEach { archivo ->
                println("EEMSIK_DEBUG_AUDIO: Archivo encontrado: ${archivo.name} - ${archivo.length()} bytes")
            }

            al_actualizar_progreso(100f)

            val archivo_descargado = carpeta_temporal
                .listFiles()
                ?.filter { archivo ->
                    archivo.isFile &&
                            archivo.length() > 0 &&
                            archivo.extension.lowercase() == "mp3"
                }
                ?.maxByOrNull { archivo ->
                    archivo.lastModified()
                }

            if (archivo_descargado == null) {
                println("EEMSIK_ERROR_AUDIO: No se encontró archivo MP3")
                carpeta_temporal.deleteRecursively()
                return@withContext false
            }

            val guardado = guardarAudioEnMusicaEemsik(
                contexto = contexto,
                archivo_audio = archivo_descargado
            )

            carpeta_temporal.deleteRecursively()

            guardado
        } catch (e: Exception) {
            println("EEMSIK_ERROR_AUDIO: ${e.message}")
            e.printStackTrace()
            carpeta_temporal.deleteRecursively()
            false
        }
    }
}






fun guardarVideoEnGaleriaEemsik(
    contexto: Context,
    archivo_video: File
): Boolean {
    return try {
        val extension = archivo_video.extension.ifBlank { "mp4" }

        val nombre_archivo = limpiarNombreArchivo(
            archivo_video.nameWithoutExtension
        ) + "." + extension

        val valores = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, nombre_archivo)
            put(
                MediaStore.Video.Media.MIME_TYPE,
                if (extension.lowercase() == "mp4") "video/mp4" else "video/*"
            )

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(
                    MediaStore.Video.Media.RELATIVE_PATH,
                    Environment.DIRECTORY_MOVIES + "/Eemsik"
                )
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }
        }

        val resolver = contexto.contentResolver

        val uri = resolver.insert(
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            valores
        ) ?: return false

        resolver.openOutputStream(uri)?.use { salida ->
            FileInputStream(archivo_video).use { entrada ->
                entrada.copyTo(salida)
            }
        } ?: return false

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            valores.clear()
            valores.put(MediaStore.Video.Media.IS_PENDING, 0)
            resolver.update(uri, valores, null, null)
        }

        true
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }
}




fun guardarAudioEnMusicaEemsik(
    contexto: Context,
    archivo_audio: File
): Boolean {
    return try {
        val extension = archivo_audio.extension.ifBlank { "mp3" }

        val nombre_archivo = limpiarNombreArchivo(
            archivo_audio.nameWithoutExtension
        ) + "." + extension

        val tipo_mime = when (extension.lowercase()) {
            "mp3" -> "audio/mpeg"
            "m4a" -> "audio/mp4"
            "webm" -> "audio/webm"
            else -> "audio/*"
        }

        val valores = ContentValues().apply {
            put(MediaStore.Audio.Media.DISPLAY_NAME, nombre_archivo)
            put(MediaStore.Audio.Media.MIME_TYPE, tipo_mime)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(
                    MediaStore.Audio.Media.RELATIVE_PATH,
                    Environment.DIRECTORY_MUSIC + "/Eemsik"
                )
                put(MediaStore.Audio.Media.IS_PENDING, 1)
            }
        }

        val resolver = contexto.contentResolver

        val uri = resolver.insert(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            valores
        ) ?: return false

        resolver.openOutputStream(uri)?.use { salida ->
            FileInputStream(archivo_audio).use { entrada ->
                entrada.copyTo(salida)
            }
        } ?: return false

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            valores.clear()
            valores.put(MediaStore.Audio.Media.IS_PENDING, 0)
            resolver.update(uri, valores, null, null)
        }

        true
    } catch (e: Exception) {
        println("EEMSIK_ERROR_GUARDAR_AUDIO: ${e.message}")
        e.printStackTrace()
        false
    }
}

fun limpiarNombreArchivo(nombre: String): String {
    return nombre
        .replace(Regex("[\\\\/:*?\"<>|]"), "")
        .take(80)
        .ifBlank { "video_eemsik_${System.currentTimeMillis()}" }
}