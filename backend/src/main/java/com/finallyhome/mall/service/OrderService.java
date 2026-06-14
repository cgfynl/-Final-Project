package com.finallyhome.mall.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.finallyhome.mall.dto.MallDtos.OrderLine;
import com.finallyhome.mall.dto.MallDtos.OrderView;
import com.finallyhome.mall.entity.CartItem;
import com.finallyhome.mall.entity.Order;
import com.finallyhome.mall.entity.OrderItem;
import com.finallyhome.mall.entity.Product;
import com.finallyhome.mall.entity.UserAddress;
import com.finallyhome.mall.entity.UserCoupon;
import com.finallyhome.mall.mapper.CartItemMapper;
import com.finallyhome.mall.mapper.OrderItemMapper;
import com.finallyhome.mall.mapper.OrderMapper;
import com.finallyhome.mall.mapper.ProductMapper;
import com.finallyhome.mall.mapper.UserAddressMapper;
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
    private final UserAddressMapper addressMapper;
    private final CouponService couponService;

    public OrderService(OrderMapper orderMapper, OrderItemMapper orderItemMapper, CartItemMapper cartItemMapper, ProductMapper productMapper, UserAddressMapper addressMapper, CouponService couponService) {
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.cartItemMapper = cartItemMapper;
        this.productMapper = productMapper;
        this.addressMapper = addressMapper;
        this.couponService = couponService;
    }

    @Transactional
    public OrderView createFromCart(Long userId, List<Long> cartItemIds, Long addressId, String receiverName, String receiverPhone, String receiverAddress, Long userCouponId) {
        QueryWrapper<CartItem> queryWrapper = new QueryWrapper<CartItem>().eq("user_id", userId);
        if (cartItemIds != null && !cartItemIds.isEmpty()) {
            queryWrapper.in("id", cartItemIds);
        }
        List<CartItem> cartItems = cartItemMapper.selectList(queryWrapper);
        if (cartItems.isEmpty()) {
            throw new IllegalArgumentException("未选中任何结算商品");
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
        UserCoupon userCoupon = null;
        BigDecimal discount = BigDecimal.ZERO;
        if (userCouponId != null) {
            userCoupon = couponService.requireUsable(userId, userCouponId, total);
            discount = couponService.discountOf(userCoupon).min(total);
        }
        order.discountAmount = discount;
        order.payAmount = total.subtract(discount);
        order.status = "UNPAID";
        ReceiverSnapshot receiver = receiverSnapshot(userId, addressId, receiverName, receiverPhone, receiverAddress);
        order.receiverName = receiver.name();
        order.receiverPhone = receiver.phone();
        order.receiverAddress = receiver.address();
        orderMapper.insert(order);
        if (userCoupon != null) {
            couponService.markUsed(userCoupon, order.id);
        }
        for (OrderItem item : orderItems) {
            item.orderId = order.id;
            orderItemMapper.insert(item);
            
            // 并发扣减库存乐观锁逻辑
            int rows = productMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<Product>()
                .setSql("stock = stock - " + item.quantity + ", sales = sales + " + item.quantity)
                .eq("id", item.productId)
                .ge("stock", item.quantity));
            if (rows == 0) {
                throw new IllegalArgumentException(item.productName + " 库存不足，下单失败");
            }
        }
        
        // 仅清除本次结算的购物车条目
        if (cartItemIds != null && !cartItemIds.isEmpty()) {
            cartItemMapper.delete(new QueryWrapper<CartItem>().eq("user_id", userId).in("id", cartItemIds));
        } else {
            cartItemMapper.delete(new QueryWrapper<CartItem>().eq("user_id", userId));
        }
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

    @Transactional
    public OrderView ship(Long orderId) {
        Order order = requireExisting(orderId);
        if (!"PAID".equals(order.status)) {
            throw new IllegalArgumentException("仅已付款订单可发货");
        }
        order.status = "SHIPPED";
        order.shippedAt = LocalDateTime.now();
        order.logisticsNo = "FH-EXP-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        orderMapper.updateById(order);
        return detailForAdmin(orderId);
    }

    @Transactional
    public OrderView complete(Long userId, Long orderId) {
        Order order = requireOrder(userId, orderId);
        if (!"SHIPPED".equals(order.status)) {
            throw new IllegalArgumentException("仅已发货订单可确认收货");
        }
        order.status = "COMPLETED";
        order.completedAt = LocalDateTime.now();
        orderMapper.updateById(order);
        return detailForUser(userId, orderId);
    }

    @Transactional
    public OrderView refund(Long userId, Long orderId, String type, String reason, String remark) {
        Order order = requireOrder(userId, orderId);
        if (!List.of("PAID", "SHIPPED", "COMPLETED").contains(order.status)) {
            throw new IllegalArgumentException("当前订单状态不可申请退款");
        }
        order.status = "REFUND_PENDING";
        order.refundType = normalizeRefundType(type);
        order.refundReason = reason == null || reason.isBlank() ? "用户申请售后退款" : reason.trim();
        order.refundRemark = remark == null ? null : remark.trim();
        order.refundRejectReason = null;
        order.refundAt = LocalDateTime.now();
        orderMapper.updateById(order);
        return detailForUser(userId, orderId);
    }

    @Transactional
    public OrderView approveRefund(Long orderId) {
        Order order = requireExisting(orderId);
        if (!"REFUND_PENDING".equals(order.status)) {
            throw new IllegalArgumentException("仅待审核售后订单可同意退款");
        }
        order.status = "REFUNDED";
        order.refundRejectReason = null;
        orderMapper.updateById(order);
        return detailForAdmin(orderId);
    }

    @Transactional
    public OrderView rejectRefund(Long orderId, String rejectReason) {
        Order order = requireExisting(orderId);
        if (!"REFUND_PENDING".equals(order.status)) {
            throw new IllegalArgumentException("仅待审核售后订单可拒绝退款");
        }
        order.status = "REFUND_REJECTED";
        order.refundRejectReason = rejectReason == null || rejectReason.isBlank() ? "商家审核未通过" : rejectReason.trim();
        orderMapper.updateById(order);
        return detailForAdmin(orderId);
    }

    @Transactional
    public OrderView cancel(Long userId, Long orderId) {
        Order order = requireOrder(userId, orderId);
        if (!"UNPAID".equals(order.status)) {
            throw new IllegalArgumentException("仅能取消未支付订单");
        }
        order.status = "CANCELLED";
        orderMapper.updateById(order);
        couponService.releaseForOrder(userId, orderId);
        
        List<OrderItem> items = items(orderId);
        for (OrderItem item : items) {
            productMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<Product>()
                .setSql("stock = stock + " + item.quantity + ", sales = sales - " + item.quantity)
                .eq("id", item.productId));
        }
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

    public OrderView detailForAdmin(Long orderId) {
        Order order = requireExisting(orderId);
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

    private Order requireExisting(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        return order;
    }

    private String normalizeRefundType(String type) {
        if (type == null || type.isBlank()) {
            return "REFUND_ONLY";
        }
        if (!List.of("REFUND_ONLY", "RETURN_REFUND", "EXCHANGE").contains(type)) {
            throw new IllegalArgumentException("售后类型不正确");
        }
        return type;
    }

    private List<OrderItem> items(Long orderId) {
        return orderItemMapper.selectList(new QueryWrapper<OrderItem>().eq("order_id", orderId));
    }

    private ReceiverSnapshot receiverSnapshot(Long userId, Long addressId, String receiverName, String receiverPhone, String receiverAddress) {
        if (addressId != null) {
            UserAddress address = addressMapper.selectById(addressId);
            if (address == null || !address.userId.equals(userId)) {
                throw new IllegalArgumentException("收货地址不存在");
            }
            return new ReceiverSnapshot(
                    requireText(address.receiverName, "请填写收货人姓名"),
                    requireText(address.receiverPhone, "请填写收货人手机号"),
                    requireText(address.region, "请填写所在地区") + " " + requireText(address.detailAddress, "请填写详细地址"));
        }
        return new ReceiverSnapshot(
                requireText(receiverName, "请选择收货地址"),
                requireText(receiverPhone, "请选择收货地址"),
                requireText(receiverAddress, "请选择收货地址"));
    }

    private String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    private OrderView toView(Order order, List<OrderItem> items) {
        List<OrderLine> lines = items.stream()
                .map(item -> new OrderLine(item.productId, item.productName, item.productImage, item.price, item.quantity, item.subtotal))
                .toList();
        BigDecimal discount = order.discountAmount == null ? BigDecimal.ZERO : order.discountAmount;
        BigDecimal payAmount = order.payAmount == null ? order.totalAmount.subtract(discount) : order.payAmount;
        return new OrderView(order.id, order.orderNo, order.totalAmount, discount, payAmount, order.status, order.createdAt, order.paidAt, order.shippedAt, order.completedAt, order.logisticsNo, order.refundType, order.refundReason, order.refundRemark, order.refundRejectReason, order.refundAt, order.receiverName, order.receiverPhone, order.receiverAddress, lines);
    }

    private record ReceiverSnapshot(String name, String phone, String address) {}
}
