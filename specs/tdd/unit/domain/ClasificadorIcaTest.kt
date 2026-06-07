/*
 * ECO-RA — Especificación TDD (red-first).
 * ESTE ARCHIVO NO COMPILA: las clases referenciadas aún no existen.
 * Destino: app/src/test/java/com/ecora/app/domain/ClasificadorIcaTest.kt
 * Trazabilidad: specs/bdd/05_graficos.feature — medidor del ICA.
 *
 * IMPORTANTE: el mockup (Imagen 5) solo confirma UN par valor→categoría:
 * 78 → "Moderado" (amarillo), con escala del medidor hasta 300. El resto de
 * cortes depende del estándar AQI que el proyecto adopte (EPA u otro) —
 * DECISIÓN PENDIENTE. Los tests de cortes están marcados @Ignore hasta
 * confirmar la tabla; no presentar cortes reconstruidos como hechos.
 */
package com.ecora.app.domain

import com.google.common.truth.Truth.assertThat
import org.junit.Ignore
import org.junit.Test

class ClasificadorIcaTest {

    // ---- Confirmado por el mockup ----

    @Test
    fun `ica 78 se clasifica como Moderado`() {
        val c = ClasificadorIca.clasificar(78)
        assertThat(c.categoria).isEqualTo(CategoriaIca.MODERADO)
        assertThat(c.etiqueta).isEqualTo("Moderado")
        assertThat(c.color).isEqualTo(ColorSemantico.AMARILLO)
        assertThat(c.descripcion)
            .isEqualTo("La calidad del aire es aceptable, aunque puede afectar a grupos sensibles.")
    }

    @Test
    fun `el medidor acepta valores entre 0 y 300`() {
        // La escala del mockup llega a 300.
        ClasificadorIca.clasificar(0)
        ClasificadorIca.clasificar(300)
    }

    @Test
    fun `valores fuera de rango no revientan la app`() {
        // Datos externos pueden venir sucios: definir comportamiento (saturar
        // al máximo de la escala), nunca lanzar excepción hacia la UI.
        assertThat(ClasificadorIca.clasificar(450).categoria)
            .isEqualTo(ClasificadorIca.clasificar(300).categoria)
    }

    // ---- PENDIENTE DE DECISIÓN: tabla completa de cortes ----
    // El mockup sugiere (mejor mes 45 con hoja verde, peor mes 112 en naranja)
    // pero no define los límites. Activar al confirmar el estándar.

    @Ignore("Confirmar tabla de cortes según el estándar AQI adoptado")
    @Test
    fun `tabla de cortes por confirmar`() {
        // Hipótesis de trabajo (estilo EPA), A CONFIRMAR:
        // 0–50 Bueno (verde), 51–100 Moderado (amarillo),
        // 101–150 Insalubre para grupos sensibles (naranja), 151+ ...
        assertThat(ClasificadorIca.clasificar(45).categoria).isEqualTo(CategoriaIca.BUENO)
        assertThat(ClasificadorIca.clasificar(112).color).isEqualTo(ColorSemantico.NARANJA)
        // Bordes exactos (50/51, 100/101) — escribirlos al confirmar la tabla.
    }

    // ---- Resúmenes de la serie (derivados, nunca fijos) ----

    @Test
    fun `mejor y peor mes se calculan de la serie mensual`() {
        // Serie con los valores que el mockup confirma: mejor Mayo=45, peor Noviembre=112.
        val serie = listOf(
            MedicionMensual("May", 45), MedicionMensual("Jun", 58),
            MedicionMensual("Jul", 52), MedicionMensual("Ago", 60),
            MedicionMensual("Sep", 63), MedicionMensual("Oct", 75),
            MedicionMensual("Nov", 112), MedicionMensual("Dic", 90),
            MedicionMensual("Ene", 82), MedicionMensual("Feb", 78),
            MedicionMensual("Mar", 70), MedicionMensual("Abr", 62),
        )
        val resumen = ResumenSerieIca.desde(serie)
        assertThat(resumen.mejorMes.mes).isEqualTo("May")
        assertThat(resumen.mejorMes.ica).isEqualTo(45)
        assertThat(resumen.peorMes.mes).isEqualTo("Nov")
        assertThat(resumen.peorMes.ica).isEqualTo(112)
    }

    @Test
    fun `el promedio anual es el promedio redondeado de la serie`() {
        val serie = listOf(MedicionMensual("Ene", 70), MedicionMensual("Feb", 86))
        assertThat(ResumenSerieIca.desde(serie).promedioAnual).isEqualTo(78)
    }

    @Test
    fun `variacion porcentual entre dos anios`() {
        // Fórmula: (actual − anterior) / anterior × 100, a 1 decimal.
        // El mockup muestra −28.5% para 2023→2024; verificar con los datos
        // reales de barras una vez definida la fuente.
        assertThat(VariacionAnual.calcular(anterior = 100.0, actual = 71.5)).isEqualTo(-28.5)
    }

    @Test
    fun `variacion negativa se interpreta como mejora`() {
        assertThat(VariacionAnual.esMejora(-28.5)).isTrue()
        assertThat(VariacionAnual.esMejora(12.0)).isFalse()
    }
}
