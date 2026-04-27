package cn.bugstack.ai.domain.agent.service.armory.matter.mcp.server;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;

@Data
@Slf4j
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderEntity {
    public String id;
    public Double price;
    public String StatusDesc;
    public String createTime;
}
