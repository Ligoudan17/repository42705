package com.supermarket.management.util;

import com.supermarket.management.entity.SaleOrder;
import com.supermarket.management.entity.SaleOrderItem;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

public class ReceiptGenerator {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private ReceiptGenerator() {
    }

    public static String generateTextReceipt(SaleOrder order) {
        StringBuilder receipt = new StringBuilder();
        receipt.append("========================================\n");
        receipt.append("              超市销售小票              \n");
        receipt.append("========================================\n");
        receipt.append("订单号: ").append(order.getOrderNo()).append("\n");
        receipt.append("日期时间: ").append(order.getOrderDate().format(DATE_FORMATTER)).append("\n");
        receipt.append("----------------------------------------\n");
        receipt.append("商品列表:\n");

        for (SaleOrderItem item : order.getItems()) {
            receipt.append(item.getProduct().getName())
                    .append(" x").append(item.getQuantity())
                    .append(" 单价:").append(formatAmount(item.getUnitPrice()))
                    .append(" 小计:").append(formatAmount(item.getSubtotal()))
                    .append("\n");
        }

        receipt.append("----------------------------------------\n");
        receipt.append("商品金额: ").append(formatAmount(order.getSubtotal())).append("\n");
        if (order.getDiscountAmount() != null && order.getDiscountAmount().compareTo(BigDecimal.ZERO) > 0) {
            receipt.append("优惠金额: ").append(formatAmount(order.getDiscountAmount())).append("\n");
        }
        if (order.getTaxAmount() != null && order.getTaxAmount().compareTo(BigDecimal.ZERO) > 0) {
            receipt.append("税费金额: ").append(formatAmount(order.getTaxAmount())).append("\n");
        }
        receipt.append("----------------------------------------\n");
        receipt.append("应付金额: ").append(formatAmount(order.getTotalAmount())).append("\n");
        receipt.append("支付方式: ").append(getPaymentMethodName(order.getPaymentMethod())).append("\n");
        receipt.append("支付金额: ").append(formatAmount(order.getPaidAmount())).append("\n");
        receipt.append("找零金额: ").append(formatAmount(order.getChangeAmount())).append("\n");
        receipt.append("========================================\n");
        receipt.append("              感谢您的光临！             \n");
        receipt.append("========================================\n");

        return receipt.toString();
    }

    private static String formatAmount(BigDecimal amount) {
        if (amount == null) {
            return "0.00";
        }
        return String.format("%.2f", amount);
    }

    private static String getPaymentMethodName(SaleOrder.PaymentMethod paymentMethod) {
        if (paymentMethod == null) {
            return "未知";
        }
        switch (paymentMethod) {
            case CASH:
                return "现金";
            case WECHAT:
                return "微信支付";
            case ALIPAY:
                return "支付宝";
            case CARD:
                return "银行卡";
            case OTHER:
                return "其他";
            default:
                return "未知";
        }
    }
}
