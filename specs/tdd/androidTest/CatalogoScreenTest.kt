/*
 * ECO-RA — Especificación TDD de UI (red-first).
 * ESTE ARCHIVO NO COMPILA: las pantallas referenciadas aún no existen.
 * Destino: app/src/androidTest/java/com/ecora/app/ui/shop/CatalogoScreenTest.kt
 * Trazabilidad: specs/bdd/06_productos.feature
 */
package com.ecora.app.ui.shop

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class CatalogoScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val productosDelMockup = listOf(
        ProductoUi(id = "p1", nombre = "Cuaderno ecológico", precio = "S/ 18.90", esNuevo = true),
        ProductoUi(id = "p2", nombre = "Lapicero ecológico", precio = "S/ 4.90", esNuevo = true),
    )

    private fun montarPantalla(
        productos: List<ProductoUi> = productosDelMockup,
        onAccion: (AccionCatalogo) -> Unit = {},
    ) {
        composeRule.setContent {
            CatalogoScreen(
                uiState = CatalogoUiState(productos = productos),
                onAccion = onAccion,
            )
        }
    }

    // Origen: @mockup — chips de categoría.
    @Test
    fun muestra_los_chips_de_categoria_del_mockup() {
        montarPantalla()
        listOf("Todos", "Cuadernos", "Papelería", "Accesorios", "Kits", "Nuevos").forEach {
            composeRule.onNodeWithText(it).assertIsDisplayed()
        }
        composeRule.onNodeWithText("Todos").assertIsSelected()
    }

    // Origen: @mockup — tarjeta de producto con precio formateado.
    @Test
    fun la_tarjeta_muestra_nombre_precio_y_etiqueta_nuevo() {
        montarPantalla()
        composeRule.onNodeWithText("Cuaderno ecológico").assertIsDisplayed()
        composeRule.onNodeWithText("S/ 18.90").assertIsDisplayed()
        composeRule.onNodeWithText("Nuevo").assertIsDisplayed()
    }

    // Origen: @mockup — seleccionar categoría emite la acción de filtrado.
    @Test
    fun presionar_una_categoria_emite_la_accion_de_filtrado() {
        val acciones = mutableListOf<AccionCatalogo>()
        montarPantalla(onAccion = acciones::add)

        composeRule.onNodeWithText("Cuadernos").performClick()

        assert(acciones.contains(AccionCatalogo.FiltrarCategoria(Categoria.CUADERNOS)))
    }

    // Origen: @mockup — corazón de favorito.
    @Test
    fun presionar_el_corazon_emite_la_accion_de_favorito() {
        val acciones = mutableListOf<AccionCatalogo>()
        montarPantalla(onAccion = acciones::add)

        composeRule
            .onNodeWithContentDescription("Marcar Cuaderno ecológico como favorito")
            .performClick()

        assert(acciones.contains(AccionCatalogo.ToggleFavorito("p1")))
    }

    // Origen: @mockup — botón "+" agrega al carrito.
    @Test
    fun presionar_mas_emite_la_accion_de_agregar_al_carrito() {
        val acciones = mutableListOf<AccionCatalogo>()
        montarPantalla(onAccion = acciones::add)

        composeRule
            .onNodeWithContentDescription("Agregar Lapicero ecológico al carrito")
            .performClick()

        assert(acciones.contains(AccionCatalogo.AgregarAlCarrito("p2")))
    }

    // Origen: @recomendado — estado vacío de categoría.
    @Test
    fun una_categoria_sin_productos_muestra_el_aviso_de_vacio() {
        montarPantalla(productos = emptyList())
        composeRule.onNodeWithText("Aún no hay productos en esta categoría").assertIsDisplayed()
    }

    // Origen: @recomendado — accesibilidad mínima: toda acción por ícono
    // tiene contentDescription (corazón, "+", carrito).
    @Test
    fun las_acciones_por_icono_tienen_descripcion_de_contenido() {
        montarPantalla()
        composeRule.onNodeWithContentDescription("Abrir carrito").assertIsDisplayed()
    }
}
