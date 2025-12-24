package org.jeecg.modules.workflow.config;

import org.dromara.warm.flow.core.handler.DataFillHandler;
import org.jeecg.modules.workflow.handle.WarmFlowCustomDataFillHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class WarmFlowConfig {

    @Bean
    public DataFillHandler dataFillHandler() {
        return new WarmFlowCustomDataFillHandler();
    }
}