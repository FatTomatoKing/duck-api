package com.ebusiness.tgbot.formatter;

import com.ebusiness.tgbot.dto.PayoutOrderDetailDto;
import com.ebusiness.tgbot.dto.TelegramBotStatisticsDto;

import java.math.BigDecimal;

/**
 * Telegram 消息格式化工具类
 * 提供统计数据格式化、HTML转义等功能
 * 
 * @author zard
 * @since 2025/11/26
 */
public class TelegramMessageFormatter {




    /**
     * 格式化代收订单统计数据为表格形式
     * 使用 HTML <pre> 标签保持表格对齐
     * 包含今日、近30分钟、近1小时三个时间段的统计数据
     *
     * @param stats 统计数据对象
     * @return 格式化后的 HTML 文本
     */
    public static String formatReceiveStatistics(TelegramBotStatisticsDto stats) {
        return "<b>📊 Receive Statistics</b>\n" +
                "<b>🕐 Today:</b>\n" +
                String.format("  Total: %s\n", formatInteger(stats.getTodayTotalOrders())) +
                String.format("  Success: %s\n", formatInteger(stats.getTodaySuccessOrders())) +
                String.format("  Rate: %s\n", formatPercentage(stats.getTodaySuccessRate())) +
                String.format("  Amount: %s\n", formatAmount(stats.getTodaySuccessAmount())) +
                String.format("  Avg Callback: %s\n", formatSeconds(stats.getTodayAvgCallback())) +

                "<b>🕐 Last 30 Minutes:</b>\n" +
                String.format("  Total: %s\n", formatInteger(stats.getLast30MinTotalOrders())) +
                String.format("  Success: %s\n", formatInteger(stats.getLast30MinSuccessOrders())) +
                String.format("  Rate: %s\n", formatPercentage(stats.getLast30MinSuccessRate())) +
                String.format("  Amount: %s\n", formatAmount(stats.getLast30MinSuccessAmount())) +
                String.format("  Avg Callback: %s\n", formatSeconds(stats.getLast30MinAvgCallback())) +

                "<b>🕐 Last 1 Hour:</b>\n" +
                String.format("  Total: %s\n", formatInteger(stats.getLast1HourTotalOrders())) +
                String.format("  Success: %s\n", formatInteger(stats.getLast1HourSuccessOrders())) +
                String.format("  Rate: %s\n", formatPercentage(stats.getLast1HourSuccessRate())) +
                String.format("  Amount: %s\n", formatAmount(stats.getLast1HourSuccessAmount())) +
                String.format("  Avg Callback: %s", formatSeconds(stats.getLast1HourAvgCallback()));
    }

    /**
     * 格式化代付订单统计数据为表格形式
     * 使用 HTML <pre> 标签保持表格对齐
     * 包含今日、近30分钟、近1小时三个时间段的统计数据
     * 注：代付订单没有平均回调时间字段
     *
     * @param stats 统计数据对象
     * @return 格式化后的 HTML 文本
     */
    public static String formatPayoutStatistics(TelegramBotStatisticsDto stats) {
        return "<b>📊 Payout Statistics</b>\n" +
                "<b>🕐 Today:</b>\n" +
                String.format("  Total: %s\n", formatInteger(stats.getTodayTotalOrders())) +
                String.format("  Success: %s\n", formatInteger(stats.getTodaySuccessOrders())) +
                String.format("  Rate: %s\n", formatPercentage(stats.getTodaySuccessRate())) +
                String.format("  Amount: %s\n", formatAmount(stats.getTodaySuccessAmount())) +

                "<b>🕐 Last 30 Minutes:</b>\n" +
                String.format("  Total: %s\n", formatInteger(stats.getLast30MinTotalOrders())) +
                String.format("  Success: %s\n", formatInteger(stats.getLast30MinSuccessOrders())) +
                String.format("  Rate: %s\n", formatPercentage(stats.getLast30MinSuccessRate())) +
                String.format("  Amount: %s\n", formatAmount(stats.getLast30MinSuccessAmount())) +

                "<b>🕐 Last 1 Hour:</b>\n" +
                String.format("  Total: %s\n", formatInteger(stats.getLast1HourTotalOrders())) +
                String.format("  Success: %s\n", formatInteger(stats.getLast1HourSuccessOrders())) +
                String.format("  Rate: %s\n", formatPercentage(stats.getLast1HourSuccessRate())) +
                String.format("  Amount: %s", formatAmount(stats.getLast1HourSuccessAmount()));
    }

    /**
     * 格式化代付订单详情
     * 将订单详情格式化为易读的 HTML 格式
     * 包含订单号、商户订单号、时间、状态、金额、UTR、UPI 等信息
     *
     * @param order 订单详情对象
     * @return 格式化后的 HTML 文本
     */
    public static String formatPayoutOrderDetail(PayoutOrderDetailDto order) {
        return String.format(
                        "\uD83D\uDCCB <b>Payout Order Details</b>\n" +
                        "<b>Platform Order Number:</b>  <code>%s</code>\n" +
                        "<b>Merchant Order Number:</b>  <code>%s</code>\n" +
                        "<b>Create Time:</b>  %s\n" +
                        "<b>Finish Time:</b>  %s\n" +
                        "<b>Merchant No:</b>  <code>%s</code>\n" +
                        "<b>Order Status:</b>  %s\n" +
                        "<b>User UID:</b>  <code>%s</code>\n" +
                        "<b>Order Amount:</b>  %s\n" +
                        "<b>UTR:</b>  <code>%s</code>\n" +
                        "<b>UPI:</b>  <code>%s</code>",
                order.getOrderNo() != null ? escapeHtml(order.getOrderNo()) : "-",
                order.getMerchantOrderNo() != null ? escapeHtml(order.getMerchantOrderNo()) : "-",
                order.getCreated() != null ? escapeHtml(order.getCreated()) : "-",
                order.getFinishTime() != null ? escapeHtml(order.getFinishTime()) : "-",
                order.getMerchantId() != null ? escapeHtml(order.getMerchantId()) : "-",
                order.getStatus() != null ? escapeHtml(order.getStatus()) : "-",
                order.getUid() != null ? escapeHtml(order.getUid()) : "-",
                order.getAmount() != null ? order.getAmount() : "-",
                order.getUtr() != null ? escapeHtml(order.getUtr()) : "-",
                order.getUpi() != null ? escapeHtml(order.getUpi()) : "-"
        );
    }

    /**
     * 格式化整数值
     * 
     * @param value 整数值
     * @return 格式化后的字符串，null 时返回 "-"
     */
    public static String formatInteger(Integer value) {
        return value == null ? "-" : String.valueOf(value);
    }

    /**
     * 格式化百分比值
     * 
     * @param value 百分比值（已经是百分比形式，如 95.67 表示 95.67%）
     * @return 格式化后的字符串，null 时返回 "-"
     */
    public static String formatPercentage(BigDecimal value) {
        return value == null ? "-" : String.format("%.2f%%", value);
    }

    /**
     * 格式化金额值
     * 
     * @param value 金额值
     * @return 格式化后的字符串（保留2位小数），null 时返回 "-"
     */
    public static String formatAmount(BigDecimal value) {
        return value == null ? "-" : String.format("%.2f", value);
    }

    /**
     * 格式化秒数值
     * 
     * @param value 秒数
     * @return 格式化后的字符串（带 "s" 后缀），null 时返回 "-"
     */
    public static String formatSeconds(Integer value) {
        return value == null ? "-" : value + "s";
    }

    /**
     * 转义 HTML 特殊字符
     * 防止 HTML 注入，确保文本安全显示
     * 转义字符：& < > "
     * 
     * @param text 原始文本
     * @return 转义后的文本
     */
    public static String escapeHtml(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}

