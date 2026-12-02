package com.example.gestionpsdm.utils

import android.content.Context
import java.io.File
import android.net.Uri
import androidx.core.content.FileProvider

private fun carpetaSesion(context: Context, clave: String): File {

    val carpeta = File(context.cacheDir, "capturas_zaror/$clave")

    carpeta.mkdirs()

    return carpeta
}

fun crearArchivoComprobante(context: Context, clave: String): File {

    val carpeta = carpetaSesion(context, clave)

    val archivo = File.createTempFile(
        "comprobante_",
        ".jpg",
        carpeta
    )

    return archivo
}

fun crearUriComprobante(
    context: Context,
    archivo: File
): Uri {
    val uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        archivo
    )

    return uri
}

/** Solo recorre los temporales de cámara creados por esta integración. */
fun limpiarCapturas(context: Context, conservar: String?) {
    val raiz = File(context.cacheDir, "capturas_zaror")
    raiz.listFiles()?.filter { it.isDirectory && it.name != conservar }?.forEach { carpeta ->
        carpeta.listFiles()?.filter { it.isFile && it.name.startsWith("comprobante_") }?.forEach { it.delete() }
        carpeta.delete()
    }
}
