package org.ucb.cashin.categorias.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.ucb.cashin.R
import org.ucb.cashin.auth.domain.usecase.ObtenerUsuarioActualUseCase
import org.ucb.cashin.categorias.domain.usecase.ArchivarCategoriaUseCase
import org.ucb.cashin.categorias.domain.usecase.CrearCategoriaUseCase
import org.ucb.cashin.categorias.domain.usecase.FijarImportanciaCategoriaUseCase
import org.ucb.cashin.categorias.domain.usecase.ListarCategoriasUseCase
import org.ucb.cashin.categorias.presentation.state.CategoriasEffect
import org.ucb.cashin.categorias.presentation.state.CategoriasEvent
import org.ucb.cashin.categorias.presentation.state.CategoriasUiState
import org.ucb.cashin.categorias.presentation.state.ICONOS
import org.ucb.cashin.categorias.presentation.state.mismoNombre
import org.ucb.cashin.model.Categoria
import org.ucb.cashin.core.model.ErrorApp
import org.ucb.cashin.model.IMPORTANCIA_POR_DEFECTO
import org.ucb.cashin.model.NuevaCategoria
import org.ucb.cashin.model.TipoRegistro
import org.ucb.cashin.core.model.comoErrorApp
import org.ucb.cashin.designsystem.theme.ColoresCategoria

import org.ucb.cashin.categorias.domain.ValidacionCategoria

/** Crear categorías propias y archivarlas sin perder el historial. */
class CategoriasViewModel(
    private val listarCategorias: ListarCategoriasUseCase,
    private val crearCategoria: CrearCategoriaUseCase,
    private val archivarCategoria: ArchivarCategoriaUseCase,
    private val fijarImportancia: FijarImportanciaCategoriaUseCase,
    private val obtenerUsuarioActual: ObtenerUsuarioActualUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoriasUiState())
    val uiState: StateFlow<CategoriasUiState> = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<CategoriasEffect>()
    val effect: SharedFlow<CategoriasEffect> = _effect.asSharedFlow()

    private var carga: Job? = null

    init {
        cargar()
    }

    fun emitEvent(evento: CategoriasEvent) {
        when (evento) {
            CategoriasEvent.Cargar -> cargar()
            is CategoriasEvent.CambiarTipo -> onTipoCambio(evento.tipo)
            CategoriasEvent.AbrirDialogo -> abrirDialogo()
            CategoriasEvent.CerrarDialogo -> cerrarDialogo()
            is CategoriasEvent.CambiarNombre -> onNombreCambio(evento.nombre)
            is CategoriasEvent.CambiarIcono -> onIconoCambio(evento.icono)
            is CategoriasEvent.CambiarColor -> onColorCambio(evento.color)
            CategoriasEvent.Crear -> crear()
            is CategoriasEvent.Archivar -> archivar(evento.categoria, evento.archivada)
            is CategoriasEvent.AbrirImportancia -> abrirImportancia(evento.categoria)
            is CategoriasEvent.CambiarImportancia -> onImportanciaCambio(evento.importancia)
            CategoriasEvent.GuardarImportancia -> guardarImportancia()
            CategoriasEvent.CerrarImportancia -> cerrarImportancia()
            CategoriasEvent.Volver -> emitEffect(CategoriasEffect.NavegarAtras)
        }
    }

    private fun emitEffect(efecto: CategoriasEffect) {
        viewModelScope.launch { _effect.emit(efecto) }
    }

    private fun cargar() {
        val tipo = _uiState.value.tipo
        carga?.cancel()
        carga = viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            listarCategorias(tipo)
                .onSuccess { lista -> _uiState.update { it.copy(categorias = ordenar(lista), cargando = false) } }
                .onFailure { e -> _uiState.update { it.copy(cargando = false, error = e.comoErrorApp()) } }
        }
    }

    private fun onTipoCambio(tipo: TipoRegistro) {
        if (tipo == _uiState.value.tipo) return
        _uiState.update { it.copy(tipo = tipo, categorias = emptyList(), errorAccion = null) }
        cargar()
    }

    private fun abrirDialogo() = _uiState.update {
        it.copy(
            dialogoAbierto = true,
            nombre = "",
            icono = ICONOS.first(),
            color = ColoresCategoria.first(),
            errorNombre = null,
            errorGuardar = null,
        )
    }

    private fun cerrarDialogo() {
        if (_uiState.value.guardando) return
        _uiState.update { it.copy(dialogoAbierto = false) }
    }

    private fun onNombreCambio(valor: String) =
        _uiState.update { it.copy(nombre = ValidacionCategoria.limitar(valor), errorNombre = null, errorGuardar = null) }

    private fun onIconoCambio(valor: String) = _uiState.update { it.copy(icono = valor) }

    private fun onColorCambio(valor: String) = _uiState.update { it.copy(color = valor) }

    private fun crear() {
        val estado = _uiState.value
        if (estado.guardando) return

        val nombre = estado.nombre.trim()
        if (nombre.isEmpty()) {
            _uiState.update { it.copy(errorNombre = R.string.categorias_error_nombre) }
            return
        }

        // No se repite un nombre, ni de las categorías del sistema ("Alimentación") ni con otras mayúsculas.
        if (estado.categorias.any { mismoNombre(it.nombre, nombre) }) {
            _uiState.update { it.copy(errorNombre = R.string.categorias_error_repetida) }
            return
        }

        val usuarioId = obtenerUsuarioActual()
        if (usuarioId == null) {
            _uiState.update { it.copy(errorGuardar = ErrorApp.SIN_PERMISO) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true, errorGuardar = null, errorNombre = null) }
            val nueva = NuevaCategoria(
                usuarioId = usuarioId,
                nombre = nombre,
                tipo = estado.tipo,
                icono = estado.icono,
                color = estado.color,
            )
            crearCategoria(nueva)
                .onSuccess {
                    _uiState.update { it.copy(guardando = false, dialogoAbierto = false) }
                    cargar()
                }
                .onFailure { e ->
                    _uiState.update { it.copy(guardando = false, errorGuardar = e.comoErrorApp()) }
                }
        }
    }

    /** Con [archivada] = true se archiva; con false vuelve a aparecer al anotar. */
    private fun archivar(categoria: Categoria, archivada: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(errorAccion = null) }
            archivarCategoria(categoria, archivada)
                .onSuccess { cargar() }
                .onFailure { e -> _uiState.update { it.copy(errorAccion = e.comoErrorApp()) } }
        }
    }

    private fun abrirImportancia(categoria: Categoria) = _uiState.update {
        it.copy(categoriaEditando = categoria, importanciaElegida = categoria.importancia, errorImportancia = null)
    }

    private fun onImportanciaCambio(valor: Int) = _uiState.update { it.copy(importanciaElegida = valor, errorImportancia = null) }

    private fun cerrarImportancia() {
        if (_uiState.value.guardandoImportancia) return
        _uiState.update { it.copy(categoriaEditando = null) }
    }

    /** Si no cambió nada solo cierra. Si falla, la hoja sigue abierta con lo elegido. */
    private fun guardarImportancia() {
        val estado = _uiState.value
        val categoria = estado.categoriaEditando ?: return
        if (estado.guardandoImportancia) return

        val importancia = estado.importanciaElegida
        if (importancia == categoria.importancia) {
            _uiState.update { it.copy(categoriaEditando = null) }
            return
        }
        val usuarioId = obtenerUsuarioActual()
        if (usuarioId == null) {
            _uiState.update { it.copy(errorImportancia = ErrorApp.SIN_PERMISO) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(guardandoImportancia = true, errorImportancia = null) }
            fijarImportancia(usuarioId, categoria.id, importancia)
                .onSuccess {
                    _uiState.update { actual ->
                        actual.copy(
                            guardandoImportancia = false,
                            categoriaEditando = null,
                            categorias = actual.categorias.map { c ->
                                if (c.id == categoria.id) c.copy(importancia = importancia) else c
                            },
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(guardandoImportancia = false, errorImportancia = e.comoErrorApp()) }
                }
        }
    }

    /** Activas primero (del sistema y luego propias); las archivadas van al final. */
    private fun ordenar(lista: List<Categoria>): List<Categoria> =
        lista.sortedWith(compareBy({ it.archivada }, { !it.esDelSistema }, { it.nombre.lowercase() }))
}
