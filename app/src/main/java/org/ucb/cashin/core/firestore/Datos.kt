package org.ucb.cashin.core.firestore

import org.ucb.cashin.core.model.ErrorApp
import org.ucb.cashin.core.model.ErrorAppException

import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.*
import org.ucb.cashin.model.*
import org.ucb.cashin.core.util.ZONA_BOLIVIA
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

// Las claves son los mismos @SerialName que ya usa Cashin. Los importes nunca pasan por Double.
internal val formato = Json { encodeDefaults = true; ignoreUnknownKeys = true }

internal fun JsonElement.aFirestore(): Any? = when (this) {
    JsonNull -> null
    is JsonObject -> mapValues { it.value.aFirestore() }
    is JsonArray -> map { it.aFirestore() }
    is JsonPrimitive -> if (isString) content else booleanOrNull ?: longOrNull ?: content
}

internal fun Any?.aJson(): JsonElement = when (this) {
    null -> JsonNull
    is Map<*, *> -> JsonObject(entries.associate { (k, v) -> k.toString() to v.aJson() })
    is List<*> -> JsonArray(map { it.aJson() })
    is Boolean -> JsonPrimitive(this)
    is Number -> JsonPrimitive(this)
    is String -> JsonPrimitive(this)
    else -> error("Tipo de documento desconocido")
}

internal class Tabla<T>(val nombre: String, val serializer: KSerializer<T>, val id: (T) -> String)
internal val categorias = Tabla("categoria", Categoria.serializer(), Categoria::id)
internal val registros = Tabla("registro", Registro.serializer(), Registro::id)
internal val planes = Tabla("registro_planificado", RegistroPlanificado.serializer(), RegistroPlanificado::id)
internal val metas = Tabla("meta", Meta.serializer(), Meta::id)
internal val aportes = Tabla("aporte_meta", AporteMeta.serializer(), AporteMeta::id)
internal val deudas = Tabla("deuda", Deuda.serializer(), Deuda::id)
internal val abonos = Tabla("abono_deuda", AbonoDeuda.serializer(), AbonoDeuda::id)
internal val aumentos = Tabla("aumento_deuda", AumentoDeuda.serializer(), AumentoDeuda::id)
internal val retos = Tabla("desafio", Desafio.serializer(), Desafio::id)

internal fun nuevoId() = UUID.randomUUID().toString()
internal fun Instant.dia() = atZone(ZONA_BOLIVIA).toLocalDate()
internal fun validar(condicion: Boolean) {
    if (!condicion) throw ErrorAppException(ErrorApp.DATO_INVALIDO)
}
internal fun BigDecimal.validarMonto() {
    validar(signum() > 0 && stripTrailingZeros().scale() <= 2 && this < BigDecimal("1000000000000"))
}

/** Vista de una operación. Se descarta al terminar, también cuando cambia el usuario. */
internal class Datos(var perfil: Perfil, val ahora: Instant = Instant.now()) {
    val uid = perfil.id
    val hoy = ahora.dia()
    private val tablas = mutableMapOf<Tabla<*>, MutableMap<String, Any?>>()
    val cambios = mutableMapOf<String, JsonObject?>()

    fun <T> cargar(t: Tabla<T>, documentos: Map<String, JsonElement>) {
        val filas = mutableMapOf<String, Any?>()
        for ((id, documento) in documentos) {
            val fila = formato.decodeFromJsonElement(t.serializer, documento)
            check(t.id(fila) == id)
            filas[id] = fila
        }
        tablas[t] = filas
    }

    @Suppress("UNCHECKED_CAST")
    fun <T> lista(t: Tabla<T>): List<T> = tablas.getValue(t).values.toList() as List<T>

    @Suppress("UNCHECKED_CAST")
    fun <T> fila(t: Tabla<T>, id: String): T =
        (tablas.getValue(t)[id] ?: throw ErrorAppException(ErrorApp.DATO_INVALIDO)) as T

    fun <T> guardar(t: Tabla<T>, valor: T): T {
        val id = t.id(valor)
        tablas[t]?.put(id, valor)
        cambios["${t.nombre}/$id"] = formato.encodeToJsonElement(t.serializer, valor).jsonObject
        return valor
    }

    fun borrar(t: Tabla<*>, id: String) {
        validar(tablas.getValue(t).remove(id) != null)
        cambios["${t.nombre}/$id"] = null
    }

    fun propietario(id: String) {
        if (uid != id) throw ErrorAppException(ErrorApp.SIN_PERMISO)
    }
}
