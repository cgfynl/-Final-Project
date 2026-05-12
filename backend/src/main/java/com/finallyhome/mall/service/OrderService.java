package com.finallyhome.mall.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.finallyhome.mall.dto.MallDtos.OrderLine;
import com.finallyhome.mall.dto.MallDtos.OrderView;
import com.finallyhome.mall.entity.CartItem;
import com.finallyhome.mall.entity.Order;
import com.finallyhome.mall.entity.OrderItem;
import com.finallyhome.mall.entity.Product;
import com.finallyhome.mall.mapper.CartItemMapper;
import com.finallyhome.mall.mapper.OrderItemMapper;
import com.finallyhome.mall.mapper.OrderMapper;
import com.finallyhome.mall.mapper.ProductMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final CartItemMapper cartItemMapper;
    private final ProductMapper productMapper;

    public OrderService(OrderMapper orderMapper, OrderItemMapper orderItemMapper, CartItemMapper cartItemMapper, ProductMapper productMapper) {
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.cartItemMapper = cartItemMapper;
        this.productMapper = productMapper;
    }

    @Transactional
    public OrderView createFromCart(Long userId) {
        List<CartItem> cartItems = cartItemMapper.selectList(new QueryWrapper<CartItem>().eq("user_id", userId));
        if (cartItems.isEmpty()) {
            throw new IllegalArgumentException("购物车为空");
        }
        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem cartItem : cartItems) {
            Product product = productMapper.selectById(cartItem.productId);
            if (product == null || !"ON_SHELF".equals(product.status)) {
                throw new IllegalArgumentException("购物车中存在已下架商品");
            }
            if (product.stock < cartItem.quantity) {
                throw new IllegalArgumentException(product.name + " 库存不足");
            }
            BigDecimal subtotal = product.price.multiply(BigDecimal.valueOf(cartItem.quantity));
            total = total.add(subtotal);
            OrderItem item = new OrderItem();
            item.productId = product.id;
            item.productName = product.name;
            item.productImage = product.imageUrl;
            item.price = product.price;
            item.quantity = cartItem.quantity;
            item.subtotal = subtotal;
            orderItems.add(item);
        }
        Order order = new Order();
        order.orderNo = "FH" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
        order.userId = userId;
        order.totalAmount = total;
        order.status = "UNPAID";
        orderMapper.insert(order);
        for (OrderItem item : orderItems) {
            item.orderId = order.id;
            orderItemMapper.insert(item);
            Product product = productMapper.selectById(item.productId);
            product.stock = product.stock - item.quantity;
            product.sales = product.sales + item.quantity;
            productMapper.updateById(product);
        }
        cartItemMapper.delete(new QueryWrapper<CartItem>().eq("user_id", userId));
        return detailForUser(userId, order.id);
    }

    @Transactional
    public OrderView pay(Long userId, Long orderId) {
        Order order = requireOrder(userId, orderId);
        if (!"UNPAID".equals(order.status)) {
            throw new IllegalArgumentException("订单不可支付");
        }
        order.status = "PAID";
        order.paidAt = LocalDateTime.now();
        orderMapper.updateById(order);
        return detailForUser(userId, orderId);
    }

    public List<OrderView> listForUser(Long userId) {
        return orderMapper.selectList(new QueryWrapper<Order>().eq("user_id", userId).orderByDesc("created_at"))
                .stream()
                .map(order -> toView(order, items(order.id)))
                .toList();
    }

    public OrderView detailForUser(Long userId, Long orderId) {
        Order order = requireOrder(userId, orderId);
        return toView(order, items(order.id));
    }

    public List<OrderView> listAll() {
        return orderMapper.selectList(new QueryWrapper<Order>().orderByDesc("created_at"))
                .stream()
                .map(order -> toView(order, items(order.id)))
                .toList();
    }

    private Order requireOrder(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.userId.equals(userId)) {
            throw new IllegalArgumentException("订单不存在");
        }
        return order;
    }

    private List<OrderItem> items(Long orderId) {
        return orderItemMapper.selectList(new QueryWrapper<OrderItem>().eq("order_id", orderId));
    }

    private OrderView toView(Order order, List<OrderItem> items) {
        List<OrderLine> lines = items.stream()
                .map(item -> new OrderLine(item.productId, item.productName, item.productImage, item.price, item.quantity, item.subtotal))
                .toList();
        return new OrderView(order.id, order.orderNo, order.totalAmount, order.status, order.createdAt, order.paidAt, lines);
    }
}
