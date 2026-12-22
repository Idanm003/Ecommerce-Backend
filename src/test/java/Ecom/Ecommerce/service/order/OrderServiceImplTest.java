package Ecom.Ecommerce.service.order;

import Ecom.Ecommerce.exceptions.NotFoundException;
import Ecom.Ecommerce.model.item.Item;
import Ecom.Ecommerce.model.order.*;
import Ecom.Ecommerce.model.user.CustomerUser;
import Ecom.Ecommerce.repository.item.ItemRepo;
import Ecom.Ecommerce.repository.order.OrderRepo;
import Ecom.Ecommerce.repository.orderItem.OrderItemRepo;
import Ecom.Ecommerce.service.item.ItemService;
import Ecom.Ecommerce.service.profile.ProfileService;
import Ecom.Ecommerce.service.user.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceImplTest {

    @Mock private OrderRepo orderRepo;
    @Mock private OrderItemRepo orderItemRepo;
    @Mock private ItemRepo itemRepo;
    @Mock private ItemService itemService;
    @Mock private UserService userService;
    @Mock private ProfileService profileService;

    @InjectMocks
    private OrderServiceImpl orderService;

    private final CustomerUser idan = new CustomerUser(
            1L,
            "Idan",
            "1234",
            "USER"
    );
    private final Order tempOrder = new Order(
            10,
            1L,
            LocalDateTime.now(),
            "Tel Aviv, Israel",
            0.0,
            OrderStatus.TEMP
    );

    @Test
    void addItemToOrder_throws_whenItemIsOutOfStock() throws Exception {
        when(userService.getExistingUser("Idan")).thenReturn(idan);
        when(itemService.getItemById(5)).thenReturn(new Item(5, "Mouse", "mouse.svg", 49.99, 0));

        assertThatThrownBy(() -> orderService.addItemToOrder("Idan", 5))
                .hasMessageContaining("out of stock");

        verify(orderItemRepo, never()).createOrderItem(any());
    }

    @Test
    void removeItemFromOrder_deletesOrder_whenLastItemIsRemoved() throws Exception {
        when(userService.getExistingUser("Idan")).thenReturn(idan);
        when(orderRepo.getTempOrderByUserId(1L)).thenReturn(tempOrder);
        when(orderItemRepo.getOrderItem(10, 5)).thenReturn(new OrderItem(10, 5, 1, 49.99));
        when(orderItemRepo.countOrderItems(10)).thenReturn(0);

        OrderResponse result = orderService.removeItemFromOrder("Idan", 5);

        assertThat(result).isNull();
        verify(orderItemRepo).deleteOrderItem(10, 5);
    }

    @Test
    void removeItemFromOrder_lowersQuantity_whenMoreThanOne() throws Exception {
        when(userService.getExistingUser("Idan")).thenReturn(idan);
        when(orderRepo.getTempOrderByUserId(1L)).thenReturn(tempOrder);
        when(orderItemRepo.getOrderItem(10, 5)).thenReturn(new OrderItem(10, 5, 3, 49.99));
        when(orderItemRepo.countOrderItems(10)).thenReturn(2);
        when(orderItemRepo.getOrderTotalPrice(10)).thenReturn(99.98);
        when(orderRepo.getOrderById(10)).thenReturn(tempOrder);

        OrderResponse result = orderService.removeItemFromOrder("Idan", 5);

        verify(orderItemRepo).updateOrderItemQuantity(10, 5, 2);
        verify(orderRepo, never()).deleteOrderById(1);
        assertThat(result.getOrder().getOrderId()).isEqualTo(10);
    }

    @Test
    void payOrder_throws_whenNotEnoughOfStock() throws Exception {
        when(userService.getExistingUser("Idan")).thenReturn(idan);
        when(orderRepo.getTempOrderByUserId(1L)).thenReturn(tempOrder);
        when(orderItemRepo.getOrderItemsByOrderId(10)).thenReturn(List.of(new OrderItem(10, 5, 2, 49.99)));
        when(itemRepo.decreaseStock(5, 2)).thenReturn(0);
        when(itemService.getItemById(5)).thenReturn(new Item(5, "Mouse", "mouse.svg", 49.99, 0));

        assertThatThrownBy(() -> orderService.payOrder("Idan"))
                .hasMessageContaining("Not enough stock");

        verify(orderRepo, never()).updateOrderStatus(5, OrderStatus.CLOSE);
    }

    @Test
    void payOrder_closesOrder_whenStockIsEnough() throws Exception {
        when(userService.getExistingUser("Idan")).thenReturn(idan);
        when(orderRepo.getTempOrderByUserId(1L)).thenReturn(tempOrder);
        when(orderItemRepo.getOrderItemsByOrderId(10)).thenReturn(List.of(new OrderItem(10, 5, 2, 49.99)));
        when(itemRepo.decreaseStock(5, 2)).thenReturn(1);
        when(orderItemRepo.getOrderTotalPrice(10)).thenReturn(99.98);
        when(orderRepo.getOrderById(10)).thenReturn(tempOrder);

        OrderResponse result = orderService.payOrder("Idan");

        verify(itemRepo).decreaseStock(5, 2);
        verify(orderRepo).updateOrderStatus(10, OrderStatus.CLOSE);
        assertThat(result).isNotNull();
    }

    @Test
    void getOrderDetails_throwsNotFound_whenOrderBelongsToDifferentUser() throws Exception {
        Order danasOrder = new Order(10, 2L, LocalDateTime.now(), "Haifa, Israel", 59.90, OrderStatus.CLOSE);
        when(userService.getExistingUser("Idan")).thenReturn(idan);
        when(orderRepo.getOrderById(10)).thenReturn(danasOrder);

        assertThatThrownBy(() -> orderService.getOrderDetails("Idan", 10))
                .isInstanceOf(NotFoundException.class);

        verify (orderItemRepo, never()).getOrderItemsDetailsByOrderId(10);
    }
}
