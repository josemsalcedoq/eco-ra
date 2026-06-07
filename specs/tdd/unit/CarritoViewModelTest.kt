/*
 * ECO-RA — Especificación TDD (red-first).
 * ESTE ARCHIVO NO COMPILA: las clases referenciadas aún no existen.
 * Destino: app/src/test/java/com/ecora/app/ui/shop/CarritoViewModelTest.kt
 * Trazabilidad: specs/bdd/07_carrito_checkout.feature (INFERIDO + RECOMENDADO:
 * checkout Fase 1 por WhatsApp + Yape/Plin, sin pasarela de pagos).
 */
package com.ecora.app.ui.shop

import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class CarritoViewModelTest {

    private lateinit var carritoRepository: FakeCarritoRepository
    private lateinit var pedidosRepository: FakePedidosRepository
    private lateinit var viewModel: CarritoViewModel

    private val cuaderno = Producto(id = "p1", nombre = "Cuaderno ecológico", precio = 18.90)
    private val lapicero = Producto(id = "p2", nombre = "Lapicero ecológico", precio = 4.90)

    @Before
    fun setUp() {
        carritoRepository = FakeCarritoRepository()
        pedidosRepository = FakePedidosRepository()
        viewModel = CarritoViewModel(carritoRepository, pedidosRepository)
    }

    // Origen: @inferido — total del pedido (ejemplo con precios del mockup).
    @Test
    fun `el total es la suma de precio por cantidad`() = runTest {
        carritoRepository.agregar(cuaderno, cantidad = 2) // 37.80
        carritoRepository.agregar(lapicero, cantidad = 1) //  4.90
        viewModel.cargar()

        assertThat(viewModel.uiState.value.totalFormateado).isEqualTo("S/ 42.70")
    }

    @Test
    fun `cambiar la cantidad recalcula el total`() = runTest {
        carritoRepository.agregar(cuaderno, cantidad = 2)
        viewModel.cargar()
        viewModel.onCantidadCambiada("p1", 1)

        assertThat(viewModel.uiState.value.totalFormateado).isEqualTo("S/ 18.90")
    }

    @Test
    fun `reducir la cantidad a cero elimina el producto del carrito`() = runTest {
        carritoRepository.agregar(cuaderno, cantidad = 1)
        viewModel.cargar()
        viewModel.onCantidadCambiada("p1", 0)

        assertThat(viewModel.uiState.value.items).isEmpty()
    }

    @Test
    fun `el carrito vacio expone su estado propio`() = runTest {
        viewModel.cargar()
        assertThat(viewModel.uiState.value.vacio).isTrue()
    }

    // Origen: @inferido — persistencia local del carrito.
    @Test
    fun `el carrito se restaura desde el repositorio al abrir`() = runTest {
        carritoRepository.agregar(cuaderno, cantidad = 3)

        val otroViewModel = CarritoViewModel(carritoRepository, pedidosRepository)
        otroViewModel.cargar()

        assertThat(otroViewModel.uiState.value.items.single().cantidad).isEqualTo(3)
    }

    // Origen: @recomendado — checkout Fase 1 por WhatsApp.
    @Test
    fun `el mensaje de WhatsApp incluye productos, total, entrega y pago`() = runTest {
        carritoRepository.agregar(cuaderno, cantidad = 2)
        carritoRepository.agregar(lapicero, cantidad = 1)
        viewModel.cargar()

        val mensaje = viewModel.construirMensajePedido(
            DatosEntrega(nombre = "María Quispe", telefono = "987654321", zona = "Zona Norte"),
        )

        assertThat(mensaje).contains("Cuaderno ecológico x2")
        assertThat(mensaje).contains("Lapicero ecológico x1")
        assertThat(mensaje).contains("S/ 42.70")
        assertThat(mensaje).contains("María Quispe")
        assertThat(mensaje).contains("Zona Norte")
        assertThat(mensaje).contains("Yape")
    }

    @Test
    fun `enviar el pedido lo registra como pendiente de confirmacion`() = runTest {
        carritoRepository.agregar(cuaderno, cantidad = 1)
        viewModel.cargar()

        viewModel.onEnviarPedido(
            DatosEntrega(nombre = "María Quispe", telefono = "987654321", zona = "Zona Norte"),
        )

        val pedido = pedidosRepository.pedidos.single()
        assertThat(pedido.estado).isEqualTo(EstadoPedido.PENDIENTE_DE_CONFIRMACION)
    }

    // Origen: @recomendado — validación de datos de entrega.
    @Test
    fun `telefono invalido bloquea el envio del pedido`() = runTest {
        carritoRepository.agregar(cuaderno, cantidad = 1)
        viewModel.cargar()

        viewModel.onEnviarPedido(
            DatosEntrega(nombre = "María Quispe", telefono = "12345", zona = "Zona Norte"),
        )

        assertThat(viewModel.uiState.value.error)
            .isEqualTo("El teléfono debe tener 9 dígitos")
        assertThat(pedidosRepository.pedidos).isEmpty()
    }

    // Origen: @inferido — stock agotado al confirmar.
    @Test
    fun `producto sin stock se reporta y permite continuar con el resto`() = runTest {
        carritoRepository.agregar(cuaderno, cantidad = 1)
        carritoRepository.agregar(lapicero, cantidad = 1)
        pedidosRepository.simularSinStock("p1")
        viewModel.cargar()

        viewModel.onEnviarPedido(
            DatosEntrega(nombre = "María Quispe", telefono = "987654321", zona = "Zona Norte"),
        )

        val estado = viewModel.uiState.value
        assertThat(estado.productosSinStock).containsExactly("Cuaderno ecológico")
        assertThat(estado.items.map { it.producto.id }).contains("p2") // el resto sigue
    }
}
