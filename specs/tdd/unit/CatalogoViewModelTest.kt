/*
 * ECO-RA — Especificación TDD (red-first).
 * ESTE ARCHIVO NO COMPILA: las clases referenciadas aún no existen.
 * Destino: app/src/test/java/com/ecora/app/ui/shop/CatalogoViewModelTest.kt
 * Trazabilidad: specs/bdd/06_productos.feature
 */
package com.ecora.app.ui.shop

import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class CatalogoViewModelTest {

    private lateinit var catalogoRepository: FakeCatalogoRepository
    private lateinit var favoritosRepository: FakeFavoritosRepository
    private lateinit var carritoRepository: FakeCarritoRepository
    private lateinit var viewModel: CatalogoViewModel

    // Productos del mockup (Imagen 6).
    private val cuaderno = Producto(
        id = "p1", nombre = "Cuaderno ecológico", precio = 18.90,
        categoria = Categoria.CUADERNOS, esNuevo = true,
    )
    private val lapicero = Producto(
        id = "p2", nombre = "Lapicero ecológico", precio = 4.90,
        categoria = Categoria.PAPELERIA, esNuevo = true,
    )
    private val estuche = Producto(
        id = "p3", nombre = "Estuche ecológico", precio = 16.90,
        categoria = Categoria.ACCESORIOS, esNuevo = false,
    )

    @Before
    fun setUp() {
        catalogoRepository = FakeCatalogoRepository(listOf(cuaderno, lapicero, estuche))
        favoritosRepository = FakeFavoritosRepository()
        carritoRepository = FakeCarritoRepository()
        viewModel = CatalogoViewModel(catalogoRepository, favoritosRepository, carritoRepository)
    }

    // Origen: @mockup — catálogo completo por defecto.
    @Test
    fun `al cargar se muestran todos los productos`() = runTest {
        viewModel.cargar()
        assertThat(viewModel.uiState.value.productos).hasSize(3)
    }

    // Origen: @mockup — filtrado por categoría.
    @Test
    fun `filtrar por Cuadernos deja solo esa categoria`() = runTest {
        viewModel.cargar()
        viewModel.onCategoriaSeleccionada(Categoria.CUADERNOS)

        assertThat(viewModel.uiState.value.productos).containsExactly(cuaderno)
    }

    // Origen: @mockup — "Nuevos" es un filtro transversal, no una categoría.
    @Test
    fun `el filtro Nuevos muestra los productos marcados como nuevos`() = runTest {
        viewModel.cargar()
        viewModel.onFiltroNuevos()

        assertThat(viewModel.uiState.value.productos).containsExactly(cuaderno, lapicero)
    }

    @Test
    fun `la categoria Todos restaura el catalogo completo`() = runTest {
        viewModel.cargar()
        viewModel.onCategoriaSeleccionada(Categoria.CUADERNOS)
        viewModel.onCategoriaTodos()

        assertThat(viewModel.uiState.value.productos).hasSize(3)
    }

    // Origen: @recomendado — categoría vacía.
    @Test
    fun `una categoria sin productos expone el estado vacio`() = runTest {
        viewModel.cargar()
        viewModel.onCategoriaSeleccionada(Categoria.KITS)

        assertThat(viewModel.uiState.value.productos).isEmpty()
        assertThat(viewModel.uiState.value.categoriaVacia).isTrue()
    }

    // Origen: @mockup + @inferido — favoritos con persistencia por usuario.
    @Test
    fun `marcar favorito persiste y desmarcar lo elimina`() = runTest {
        viewModel.cargar()

        viewModel.onFavoritoPresionado("p1")
        assertThat(favoritosRepository.idsGuardados).containsExactly("p1")

        viewModel.onFavoritoPresionado("p1")
        assertThat(favoritosRepository.idsGuardados).isEmpty()
    }

    // Origen: @mockup — botón "+" agrega al carrito.
    @Test
    fun `agregar al carrito incrementa el contador visible`() = runTest {
        viewModel.cargar()
        viewModel.onAgregarAlCarrito("p2")

        assertThat(carritoRepository.items).hasSize(1)
        assertThat(viewModel.uiState.value.contadorCarrito).isEqualTo(1)
    }

    // Origen: @mockup — formato de precio en soles.
    @Test
    fun `el precio se formatea como soles con dos decimales`() {
        assertThat(FormatoPrecio.soles(18.9)).isEqualTo("S/ 18.90")
        assertThat(FormatoPrecio.soles(4.9)).isEqualTo("S/ 4.90")
        assertThat(FormatoPrecio.soles(3.5)).isEqualTo("S/ 3.50")
        assertThat(FormatoPrecio.soles(28.9)).isEqualTo("S/ 28.90")
    }

    // Origen: @recomendado — no inventar reseñas.
    @Test
    fun `un producto sin resenas no expone rating`() = runTest {
        viewModel.cargar()
        val items = viewModel.uiState.value.productos
        items.filter { it.totalResenas == 0 }.forEach {
            assertThat(it.ratingVisible).isFalse()
        }
    }

    // Origen: @recomendado — catálogo offline desde caché.
    @Test
    fun `sin conexion se muestra la ultima descarga del catalogo`() = runTest {
        catalogoRepository.simularSinConexionConCache(listOf(cuaderno))
        viewModel.cargar()

        assertThat(viewModel.uiState.value.productos).containsExactly(cuaderno)
    }
}
