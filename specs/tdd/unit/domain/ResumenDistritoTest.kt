/*
 * ECO-RA — Especificación TDD (red-first).
 * ESTE ARCHIVO NO COMPILA: las clases referenciadas aún no existen.
 * Destino: app/src/test/java/com/ecora/app/domain/ResumenDistritoTest.kt
 * Trazabilidad: specs/bdd/04_mapa.feature — "Resumen del distrito".
 *
 * DISCREPANCIA DETECTADA EN EL MOCKUP (Imagen 4): con los conteos mostrados
 * (5 Muy alta, 9 Alta, 8 Moderada, 6 Baja/Muy baja; total 28), el redondeo
 * aritmético da 18% / 32% / 29% / 21%, pero el mockup muestra
 * 18% / 32% / 28% / 22%. O la regla de redondeo es otra, o los porcentajes
 * del diseño no salen del conteo de zonas. CONFIRMAR CON DISEÑO antes de
 * activar el test marcado @Ignore.
 */
package com.ecora.app.domain

import com.google.common.truth.Truth.assertThat
import org.junit.Ignore
import org.junit.Test

class ResumenDistritoTest {

    private val conteosDelMockup = mapOf(
        NivelContaminacion.MUY_ALTA to 5,
        NivelContaminacion.ALTA to 9,
        NivelContaminacion.MODERADA to 8,
        NivelContaminacion.BAJA_MUY_BAJA to 6,
    )

    // ---- Invariantes que valen con cualquier regla de redondeo ----

    @Test
    fun `los porcentajes se derivan de los conteos y suman 100`() {
        val resumen = ResumenDistrito.calcular(conteosDelMockup)
        assertThat(resumen.porcentajes.values.sum()).isEqualTo(100)
    }

    @Test
    fun `cada porcentaje difiere a lo sumo en 1 punto del valor exacto`() {
        val resumen = ResumenDistrito.calcular(conteosDelMockup)
        val total = conteosDelMockup.values.sum().toDouble()
        conteosDelMockup.forEach { (nivel, conteo) ->
            val exacto = conteo / total * 100
            assertThat(resumen.porcentajes.getValue(nivel).toDouble())
                .isWithin(1.0).of(exacto)
        }
    }

    @Test
    fun `el resumen conserva los conteos por nivel`() {
        val resumen = ResumenDistrito.calcular(conteosDelMockup)
        assertThat(resumen.conteos.getValue(NivelContaminacion.MUY_ALTA)).isEqualTo(5)
        assertThat(resumen.conteos.getValue(NivelContaminacion.ALTA)).isEqualTo(9)
    }

    @Test
    fun `sin zonas registradas no hay division entre cero`() {
        val resumen = ResumenDistrito.calcular(emptyMap())
        assertThat(resumen.porcentajes).isEmpty()
    }

    // ---- Pendiente de la regla de redondeo del diseño ----

    @Ignore("Mockup muestra 18/32/28/22; aritmética da 18/32/29/21 — confirmar regla con diseño")
    @Test
    fun `porcentajes exactos del mockup`() {
        val resumen = ResumenDistrito.calcular(conteosDelMockup)
        assertThat(resumen.porcentajes.getValue(NivelContaminacion.MUY_ALTA)).isEqualTo(18)
        assertThat(resumen.porcentajes.getValue(NivelContaminacion.ALTA)).isEqualTo(32)
        assertThat(resumen.porcentajes.getValue(NivelContaminacion.MODERADA)).isEqualTo(28)
        assertThat(resumen.porcentajes.getValue(NivelContaminacion.BAJA_MUY_BAJA)).isEqualTo(22)
    }

    // ---- Mapa nivel → color (leyenda visible en el mockup) ----

    @Test
    fun `cada nivel tiene el color de la leyenda del mockup`() {
        assertThat(NivelContaminacion.MUY_ALTA.color).isEqualTo(ColorSemantico.ROJO)
        assertThat(NivelContaminacion.ALTA.color).isEqualTo(ColorSemantico.NARANJA)
        assertThat(NivelContaminacion.MODERADA.color).isEqualTo(ColorSemantico.AMARILLO)
        assertThat(NivelContaminacion.BAJA.color).isEqualTo(ColorSemantico.VERDE)
        assertThat(NivelContaminacion.MUY_BAJA.color).isEqualTo(ColorSemantico.TURQUESA)
    }
}
