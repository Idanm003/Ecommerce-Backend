package Ecom.Ecommerce.controller.order;
import Ecom.Ecommerce.model.order.Order;
import Ecom.Ecommerce.model.order.OrderResponse;
import Ecom.Ecommerce.service.order.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping(value = "/api/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping(value = "/all")
    @CrossOrigin
    public List<Order> getAllOrders(Principal principal) {
        return orderService.getAllOrders(principal.getName());
    }

    @GetMapping(value = "/temp")
    @CrossOrigin
    public OrderResponse getTempOrder(Principal principal) {
        return orderService.getTempOrder(principal.getName());
    }

    @GetMapping(value = "/{orderId}")
    @CrossOrigin
    public OrderResponse getOrderDetails(Principal principal, @PathVariable(value = "orderId") Integer orderId) {
        return orderService.getOrderDetails(principal.getName(), orderId);
    }

    @PostMapping(value = "/item/add/{itemId}")
    @CrossOrigin
    public OrderResponse addItemToOrder(Principal principal, @PathVariable(value = "itemId") Integer itemId) throws Exception {
        return orderService.addItemToOrder(principal.getName(), itemId);
    }

    @DeleteMapping(value = "/item/remove/{itemId}")
    @CrossOrigin
    public OrderResponse removeItemFromOrder(Principal principal, @PathVariable(value = "itemId") Integer itemId) throws Exception {
        return orderService.removeItemFromOrder(principal.getName(), itemId);
    }

    @DeleteMapping(value = "/item/delete/{itemId}")
    @CrossOrigin
    public OrderResponse deleteItemFromOrder(Principal principal, @PathVariable(value = "itemId") Integer itemId) throws Exception {
        return orderService.deleteItemFromOrder(principal.getName(), itemId);
    }

    @PostMapping(value = "/pay")
    @CrossOrigin
    public OrderResponse payOrder(Principal principal) throws Exception {
        return orderService.payOrder(principal.getName());
    }
}
