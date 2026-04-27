package cn.bugstack.ai.domain.agent.service.armory.matter.mcp.server;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class OrderService {
    public OrderEntity getById(String orderId) {
        return OrderEntity.builder().build();
    }
}
