package Ecom.Ecommerce.service.order;

import Ecom.Ecommerce.model.item.Item;
import Ecom.Ecommerce.model.order.Order;
import Ecom.Ecommerce.model.order.OrderItem;
import Ecom.Ecommerce.model.order.OrderResponse;
import Ecom.Ecommerce.model.order.OrderStatus;
import Ecom.Ecommerce.model.profile.Profile;
import Ecom.Ecommerce.model.user.CustomerUser;
import Ecom.Ecommerce.repository.item.ItemRepo;
import Ecom.Ecommerce.repository.order.OrderRepo;
import Ecom.Ecommerce.repository.orderItem.OrderItemRepo;
import Ecom.Ecommerce.service.profile.ProfileService;
import Ecom.Ecommerce.service.user.UserService;
import Ecom.Ecommerce.service.item.ItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.acls.model.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepo orderRepo;

    @Autowired
    private OrderItemRepo orderItemRepo;

    @Autowired
    private ItemRepo itemRepo;

    @Autowired
    private ItemService itemService;

    @Autowired
    private UserService userService;

    @Autowired
    private ProfileService profileService;

    @Override
    public List<Order> getAllOrders(String username) {
        CustomerUser customerUser = userService.getExistingUser(username);
        return orderRepo.getOrdersByUserId(customerUser.getId());
    }

    @Override
    public OrderResponse getOrderDetails(String username, Integer orderId) {
        CustomerUser customerUser = userService.getExistingUser(username);
        Order order = orderRepo.getOrderById(orderId);
        if (order == null || !order.getUserId().equals(customerUser.getId())) {
            throw new NotFoundException("Order with id " + orderId + " not found");
        }
        return buildOrderResponse(order);
    }

    @Override
    public OrderResponse getTempOrder(String username) {
        CustomerUser customerUser = userService.getExistingUser(username);
        Order tempOrder = orderRepo.getTempOrderByUserId(customerUser.getId());

        if (tempOrder == null) {
            return null;
        }
        return buildOrderResponse(tempOrder);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderResponse addItemToOrder(String username, Integer itemId) throws Exception {
        CustomerUser customerUser = userService.getExistingUser(username);
        Item item = itemService.getItemById(itemId);

        if (item.getStock() <= 0) {
            throw new Exception(item.getTitle() + " is out of stock");
        }
        Order tempOrder = orderRepo.getTempOrderByUserId(customerUser.getId());
        if (tempOrder == null) {
            tempOrder = createTempOrder(customerUser);
        }

        OrderItem orderItem = orderItemRepo.getOrderItem(tempOrder.getOrderId(), itemId);
        if (orderItem == null) {
            orderItemRepo.createOrderItem(new OrderItem(tempOrder.getOrderId(), itemId, 1, item.getPrice()));
        } else {
            Integer newQuantity = orderItem.getQuantity() + 1;
            if (newQuantity > item.getStock()) {
                throw new Exception("Only " + item.getStock() + " items of " + item.getTitle() + " left in stock");
            }
            orderItemRepo.updateOrderItemQuantity(tempOrder.getOrderId(), itemId, newQuantity);
        }

        updateTotalPrice(tempOrder.getOrderId());
        return buildOrderResponse(orderRepo.getOrderById(tempOrder.getOrderId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderResponse removeItemFromOrder(String username, Integer itemId) throws Exception {
        Order tempOrder = getExistingTempOrder(username);
        OrderItem orderItem = getExistingOrderItem(tempOrder.getOrderId(), itemId);

        if (orderItem.getQuantity() > 1) {
            orderItemRepo.updateOrderItemQuantity(tempOrder.getOrderId(), itemId, orderItem.getQuantity() - 1);
        } else {
            orderItemRepo.deleteOrderItem(tempOrder.getOrderId(), itemId);
        }

        return finishOrderChange(tempOrder.getOrderId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderResponse deleteItemFromOrder(String username, Integer itemId) throws Exception {
        Order tempOrder = getExistingTempOrder(username);
        getExistingOrderItem(tempOrder.getOrderId(), itemId);

        orderItemRepo.deleteOrderItem(tempOrder.getOrderId(), itemId);

        return finishOrderChange(tempOrder.getOrderId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderResponse payOrder(String username) throws Exception {
        Order tempOrder = getExistingTempOrder(username);
        List<OrderItem> orderItems = orderItemRepo.getOrderItemsByOrderId(tempOrder.getOrderId());
        for (OrderItem orderItem : orderItems) {
            Integer updatedRows = itemRepo.decreaseStock(orderItem.getItemId(), orderItem.getQuantity());
            if (updatedRows == 0) {
                Item item = itemService.getItemById(orderItem.getItemId());
                throw new Exception("Not enough stock for " + item.getTitle() +
                        " - only " + item.getStock() + " items left in stock");
            }
        }

        updateTotalPrice(tempOrder.getOrderId());
        orderRepo.updateOrderStatus(tempOrder.getOrderId(), OrderStatus.CLOSE);

        return buildOrderResponse(orderRepo.getOrderById(tempOrder.getOrderId()));
    }

    private Order createTempOrder(CustomerUser customerUser) throws Exception {
        Profile profile = profileService.getProfileByUserId(customerUser.getId());

        Order newOrder = new Order(
                null,
                customerUser.getId(),
                LocalDateTime.now(),
                profile.toShippingAddress(),
                0.0,
                OrderStatus.TEMP
        );

        Integer orderId = orderRepo.createOrder(newOrder);
        return orderRepo.getOrderById(orderId);
    }

    private Order getExistingTempOrder(String username) {
        CustomerUser customerUser = userService.getExistingUser(username);
        Order tempOrder = orderRepo.getTempOrderByUserId(customerUser.getId());

        if (tempOrder == null) {
            throw new NotFoundException("You don't have an open order");
        }
        return tempOrder;
    }

    private OrderItem getExistingOrderItem(Integer orderId, Integer itemId) {
        OrderItem orderItem = orderItemRepo.getOrderItem(orderId, itemId);

        if (orderItem == null) {
            throw new NotFoundException("Item with id " + itemId + " is not in your order");
        }
        return orderItem;
    }

    private OrderResponse finishOrderChange(Integer orderId) throws Exception {
        if (orderItemRepo.countOrderItems(orderId) == 0) {
            orderRepo.deleteOrderById(orderId);
            return null;
        }

        updateTotalPrice(orderId);
        return buildOrderResponse(orderRepo.getOrderById(orderId));
    }

    private void updateTotalPrice(Integer orderId) throws Exception {
        Double totalPrice = orderItemRepo.getOrderTotalPrice(orderId);
        Double roundedTotalPrice = Math.round(totalPrice * 100.0) / 100.0;
        orderRepo.updateOrderTotalPrice(orderId, roundedTotalPrice);
    }

    private OrderResponse buildOrderResponse(Order order) {
        List<OrderItemResponse> items = orderItemRepo.getOrderItemsDetailsByOrderId(order.getOrderId());
        return new OrderResponse(order, items);
    }
}
