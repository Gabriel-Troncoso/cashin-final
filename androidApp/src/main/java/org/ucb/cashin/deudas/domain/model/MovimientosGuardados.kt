package org.ucb.cashin.deudas.domain.model

import org.ucb.cashin.model.AumentoDeuda
import org.ucb.cashin.model.AbonoDeuda

/** Los aumentos y abonos de una deuda (el inicio está en la deuda misma). */
data class MovimientosGuardados(
    val aumentos: List<AumentoDeuda>,
    val abonos: List<AbonoDeuda>,
)
