package org.ucb.cashin.core.firestore

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.*
import org.ucb.cashin.core.model.ErrorApp
import org.ucb.cashin.core.model.ErrorAppException
import org.ucb.cashin.model.Perfil
import java.time.Instant

/**
 * La revisión del perfil coordina cambios de varios documentos, incluso desde dos teléfonos.
 * Las reglas exigen incrementarla en la misma transacción que cualquier escritura.
 */
class FirestoreDataSource(internal val auth: FirebaseAuth, private val db: FirebaseFirestore) {
    internal val mutex = Mutex()
    private var version: Pair<String, Long>? = null
    private val cache = mutableMapOf<String, MutableMap<String, JsonElement>>()

    internal fun limpiar() {
        version = null
        cache.clear()
    }

    private suspend fun inicializar(raiz: DocumentReference, usuario: FirebaseUser) {
        val nombre = usuario.displayName?.takeIf { it.isNotBlank() }
            ?: usuario.email?.substringBefore('@').orEmpty()
        val perfil = Perfil(usuario.uid, nombre, creadoEn = Instant.now())
        db.runTransaction { tx ->
            if (!tx.get(raiz).exists()) {
                tx.set(raiz, mapOf("revision" to 0L, "perfil" to formato.encodeToJsonElement(perfil).aFirestore()))
                catalogoInicial.forEach {
                    tx.set(raiz.collection(categorias.nombre).document(it.id),
                        checkNotNull(formato.encodeToJsonElement(it).aFirestore()))
                }
            }
            Unit
        }.await()
    }

    internal suspend fun <T> operar(vararg tablas: Tabla<*>, accion: Datos.() -> T): T {
        val usuario = auth.currentUser ?: throw ErrorAppException(ErrorApp.SIN_PERMISO)
        val uid = usuario.uid
        val raiz = db.collection("cashin").document(uid)
        return withContext(Dispatchers.Default) {
            mutex.withLock {
                repeat(5) {
                    check(auth.uid == uid)
                    val documento = raiz.get(Source.SERVER).await()
                    if (!documento.exists()) {
                        limpiar()
                        inicializar(raiz, usuario)
                        return@repeat
                    }
                    val revision = checkNotNull(documento.getLong("revision"))
                    if (version != (uid to revision)) {
                        limpiar()
                        version = uid to revision
                    }
                    val perfil = formato.decodeFromJsonElement<Perfil>(documento.get("perfil").aJson())
                    check(perfil.id == uid)
                    val faltantes = tablas.filter { it.nombre !in cache }
                    if (faltantes.isNotEmpty()) {
                        val leidas = coroutineScope {
                            faltantes.map { tabla ->
                                async {
                                    val documentos = raiz.collection(tabla.nombre).get(Source.SERVER).await()
                                    tabla.nombre to documentos.documents.associate {
                                        it.id to it.data.aJson()
                                    }.toMutableMap()
                                }
                            }.awaitAll()
                        }
                        if (raiz.get(Source.SERVER).await().getLong("revision") != revision) return@repeat
                        cache.putAll(leidas)
                    }
                    val datos = Datos(perfil)
                    tablas.forEach { datos.cargar(it, cache.getValue(it.nombre)) }
                    val resultado = datos.accion()
                    if (datos.cambios.isNotEmpty() || perfil != datos.perfil) {
                        val guardado = db.runTransaction { tx ->
                            if (tx.get(raiz).getLong("revision") != revision) return@runTransaction false
                            check(auth.uid == uid)
                            tx.update(raiz, "revision", revision + 1, "perfil",
                                formato.encodeToJsonElement(datos.perfil).aFirestore())
                            datos.cambios.forEach { (ruta, valor) ->
                                val ref = db.document("${raiz.path}/$ruta")
                                if (valor == null) tx.delete(ref) else tx.set(ref, checkNotNull(valor.aFirestore()))
                            }
                            true
                        }.await()
                        if (!guardado) return@repeat
                        datos.cambios.forEach { (ruta, valor) ->
                            cache[ruta.substringBefore('/')]?.let { filas ->
                                val id = ruta.substringAfter('/')
                                if (valor == null) filas.remove(id) else filas[id] = valor
                            }
                        }
                        version = uid to revision + 1
                    }
                    check(auth.uid == uid)
                    return@withLock resultado
                }
                error("La cuenta cambió durante la operación. Vuelve a intentarlo.")
            }
        }
    }
}
