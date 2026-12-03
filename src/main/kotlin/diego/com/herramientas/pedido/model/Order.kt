package diego.com.herramientas.pedido.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "pedido")
class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null

    @Column(name = "customer_name", nullable = false, length = 150)
    lateinit var customerName: String

    @Column(nullable = false, length = 20)
    lateinit var status: String

    @Column(name = "verification_code", nullable = false, length = 6)
    lateinit var verificationCode: String

    @Column(name = "items_json", nullable = false, columnDefinition = "TEXT")
    lateinit var itemsJson: String
}
