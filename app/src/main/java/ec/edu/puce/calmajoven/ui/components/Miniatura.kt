package ec.edu.puce.calmajoven.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

/** Carga una versión reducida de la foto fuera del hilo principal; null mientras carga o si falla. */
@Composable
fun rememberMiniatura(uri: String?, ladoMaximo: Int = 1080): ImageBitmap? {
    val contexto = LocalContext.current.applicationContext
    var miniatura by remember(uri) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(uri) {
        miniatura = if (uri == null) null else withContext(Dispatchers.IO) {
            decodificar(contexto, Uri.parse(uri), ladoMaximo)
        }
    }
    return miniatura
}

private fun decodificar(contexto: Context, uri: Uri, ladoMaximo: Int): ImageBitmap? = try {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        // ImageDecoder respeta la orientación EXIF de la cámara.
        ImageDecoder.decodeBitmap(ImageDecoder.createSource(contexto.contentResolver, uri)) { decoder, info, _ ->
            decoder.setTargetSampleSize(muestreo(info.size.width, info.size.height, ladoMaximo))
        }.asImageBitmap()
    } else {
        val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        contexto.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, limites) }
        val opciones = BitmapFactory.Options().apply {
            inSampleSize = muestreo(limites.outWidth, limites.outHeight, ladoMaximo)
        }
        contexto.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opciones) }
            ?.asImageBitmap()
    }
} catch (e: IOException) {
    null
} catch (e: SecurityException) {
    // El permiso temporal del selector de fotos expira cuando muere el proceso.
    null
}

private fun muestreo(ancho: Int, alto: Int, ladoMaximo: Int): Int {
    var muestra = 1
    while (maxOf(ancho, alto) / (muestra * 2) >= ladoMaximo) muestra *= 2
    return muestra
}
