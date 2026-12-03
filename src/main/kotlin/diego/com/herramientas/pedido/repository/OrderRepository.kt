package diego.com.herramientas.pedido.repository

import diego.com.herramientas.pedido.model.Order
import org.springframework.data.jpa.repository.JpaRepository

interface OrderRepository : JpaRepository<Order, Long> {
    fun existsByCustomerNameIgnoreCaseAndStatus(customerName: String, status: String): Boolean

    fun existsByCustomerNameIgnoreCaseAndStatusAndIdNot(
        customerName: String,
        status: String,
        id: Long
    ): Boolean
}
