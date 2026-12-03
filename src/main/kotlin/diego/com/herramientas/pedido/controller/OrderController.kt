package diego.com.herramientas.pedido.controller

import diego.com.herramientas.pedido.service.CreateOrderRequest
import diego.com.herramientas.pedido.service.OrderResponse
import diego.com.herramientas.pedido.service.OrderService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

data class ReceiveOrderRequest(val verificationCode: String)

@RestController
@RequestMapping("/orders")
class OrderController(private val orderService: OrderService) {
    @GetMapping
    fun list(): List<OrderResponse> = orderService.list()

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@RequestBody request: CreateOrderRequest): OrderResponse = orderService.create(request)

    @PostMapping("/{id}/ship")
    fun ship(@PathVariable id: Long): OrderResponse = orderService.ship(id)

    @PostMapping("/{id}/receive")
    fun receive(
        @PathVariable id: Long,
        @RequestBody request: ReceiveOrderRequest
    ): OrderResponse = orderService.receive(id, request.verificationCode)
}
