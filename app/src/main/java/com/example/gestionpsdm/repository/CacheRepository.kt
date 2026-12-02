package com.example.gestionpsdm.repository

import com.example.gestionpsdm.data.local.CacheDao
import com.example.gestionpsdm.data.local.Instantanea
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

data class Lectura<T>(val datos: T, val guardado: Long? = null, val aviso: String? = null)

class CacheRepository(private val dao: CacheDao, private val sesion: Sesion,
    private val sesiones: SesionRepository = SesionRepository.compartida
) {
    private val gson = Gson()
    suspend fun <T> leer(recurso: String, tipo: TypeToken<T>, remoto: suspend () -> T): Lectura<T> = withContext(Dispatchers.IO) {
        sesiones.tokenVigente(sesion)
        val usuario = sesion.usuario
        val datos = try {
            remoto()
        } catch (e: Exception) {
            if (e is HttpException && e.code() in listOf(401, 403, 404)) dao.retirar(usuario.id, usuario.rol.name, recurso)
            if (e !is IOException && !(e is HttpException && e.code() >= 500)) throw e
            sesiones.tokenVigente(sesion)
            val copia = dao.leer(usuario.id, usuario.rol.name, recurso) ?: throw e
            return@withContext Lectura(requireNotNull(gson.fromJson<T>(copia.contenido, tipo.type)), copia.actualizado)
        }
        sesiones.tokenVigente(sesion)
        dao.reemplazar(Instantanea(usuario.id, usuario.rol.name, recurso, System.currentTimeMillis(), gson.toJson(datos)))
        Lectura(datos)
    }
}
