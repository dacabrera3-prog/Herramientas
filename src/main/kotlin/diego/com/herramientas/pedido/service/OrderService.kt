package diego.com.herramientas.pedido.service

import diego.com.herramientas.pedido.model.Order
import diego.com.herramientas.pedido.repository.OrderRepository
import diego.com.herramientas.service.ProductService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import tools.jackson.core.type.TypeReference
import tools.jackson.databind.ObjectMapper
import java.security.SecureRandom
import jakarta.persistence.EntityNotFoundException

data class OrderItemRequest(val productId: Int, val quantity: Int)
data class OrderItem(val productId: Int, val productName: String, val quantity: Int)
data class CreateOrderRequest(val customerName: String, val items: List<OrderItemRequest>)
data class OrderResponse(
    val id: Long,
    val customerName: String,
    val status: String,
    val verificationCode: String,
    val items: List<OrderItem>
)

@Service
class OrderService(
    private val orderRepository: OrderRepository,
    private val productService: ProductService,
    private val objectMapper: ObjectMapper
) {
    private val random = SecureRandom()
    private val itemsType = object : TypeReference<List<OrderItem>>() {}

    fun create(request: CreateOrderRequest): OrderResponse {
        val customerName = request.customerName.trim()
        require(customerName.isNotEmpty()) { "El nombre del cliente es obligatorio" }
        require(request.items.isNotEmpty()) { "El pedido debe incluir al menos un producto" }
        require(request.items.all { it.quantity > 0 }) { "La cantidad debe ser mayor que cero" }
        check(!orderRepository.existsByCustomerNameIgnoreCaseAndStatus(customerName, PENDING)) {
            "El cliente ya tiene un pedido pendiente"
        }

        val quantities = request.items.groupBy { it.productId }.mapValues { (_, rows) -> rows.sumOf { it.quantity } }
        val reserved = mutableListOf<Pair<Int, Int>>()
        try {
            val items = quantities.map { (productId, quantity) ->
                val product = productService.findById(productId)
                check(productService.reserveStock(productId, quantity)) {
                    "Stock insuficiente para el producto ${product.name ?: productId}"
                }
                reserved += productId to quantity
                OrderItem(productId, product.name ?: product.description ?: "Producto $productId", quantity)
            }
            val order = Order().apply {
                this.customerName = customerName
                status = PENDING
                verificationCode = "%06d".format(random.nextInt(1_000_000))
                itemsJson = objectMapper.writeValueAsString(items)
            }
            return orderRepository.save(order).toResponse()
        } catch (exception: Exception) {
            reserved.forEach { (productId, quantity) -> productService.restoreStock(productId, quantity) }
            throw exception
        }
    }

    @Transactional("orderTransactionManager", readOnly = true)
    fun list(): List<OrderResponse> = orderRepository.findAll().map { it.toResponse() }

    @Transactional("orderTransactionManager")
    fun ship(id: Long): OrderResponse {
        val order = getOrder(id)
        check(order.status == PENDING) { "Solo se puede enviar un pedido pendiente" }
        order.status = SHIPPED
        return orderRepository.save(order).toResponse()
    }

    @Transactional("orderTransactionManager")
    fun receive(id: Long, code: String): OrderResponse {
        val order = getOrder(id)
        check(order.status == SHIPPED) { "El pedido debe estar enviado antes de recibirlo" }
        check(!orderRepository.existsByCustomerNameIgnoreCaseAndStatusAndIdNot(
            order.customerName,
            PENDING,
            id
        )) {
            "El cliente tiene otro pedido pendiente"
        }
        check(order.verificationCode == code) { "Código de verificación incorrecto" }
        order.status = RECEIVED
        return orderRepository.save(order).toResponse()
    }

    private fun getOrder(id: Long): Order =
        orderRepository.findById(id).orElseThrow { EntityNotFoundException("Pedido $id no encontrado") }

    private fun Order.toResponse() = OrderResponse(
        id = id!!,
        customerName = customerName,
        status = status,
        verificationCode = verificationCode,
        items = objectMapper.readValue(itemsJson, itemsType)
    )

    companion object {
        const val PENDING = "PENDIENTE"
        const val SHIPPED = "ENVIADO"
        const val RECEIVED = "RECIBIDO"
    }
}
