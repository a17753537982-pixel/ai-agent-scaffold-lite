package cn.bugstack.ai.domain.agent.service.armory.matter.mcp.server;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Slf4j
@Service
public class OrderMcpService {

    @Resource
    private OrderService orderService; // 注入你真实的业务 Service

    @Tool(description = "根据订单号和用户ID查询订单详细信息，包括金额、状态和物流单号")
    public OrderResponse queryOrderDetail(OrderRequest request) {
        log.info("AI 正在查询订单: {}", request.getOrderId());

        // 模拟业务逻辑
        OrderEntity order = orderService.getById(request.getOrderId());

        // 返回结构化结果
        OrderResponse response = new OrderResponse();
        response.setOrderId(order.getId());
        response.setAmount(order.getPrice());
        response.setStatus(order.getStatusDesc());
        response.setCreateTime(order.getCreateTime());
        return response;
    }

    @Data
    public static class OrderRequest {
        @JsonProperty(required = true, value = "orderId")
        @JsonPropertyDescription("18位的纯数字订单编号，例如：202310271234567890")
        private String orderId;

        @JsonProperty(required = false, value = "userId")
        @JsonPropertyDescription("可选的用户唯一ID")
        private String userId;

    }

    @Data
    public static class OrderResponse {
        @JsonProperty("orderId")
        private String orderId;
        @JsonProperty("amount")
        private Double amount;
        @JsonProperty("status")
        private String status;
        @JsonProperty("createTime")
        private String createTime;
    }
}
