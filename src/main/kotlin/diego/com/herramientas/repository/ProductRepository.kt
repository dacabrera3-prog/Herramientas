package diego.com.herramientas.repository

import diego.com.herramientas.model.Product
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface ProductRepository : JpaRepository<Product, Int> {
    @Modifying
    @Query("update Product p set p.stock = p.stock - :quantity where p.id = :productId and p.stock >= :quantity")
    fun reserveStock(@Param("productId") productId: Int, @Param("quantity") quantity: Int): Int

    @Modifying
    @Query("update Product p set p.stock = p.stock + :quantity where p.id = :productId")
    fun restoreStock(@Param("productId") productId: Int, @Param("quantity") quantity: Int): Int
}
