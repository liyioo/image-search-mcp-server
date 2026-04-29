package com.liyi.liyiimagesearchmcpserver;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.liyi.liyiimagesearchmcpserver.tools.ImageSearchTool;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class LiyiImageSearchMcpServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(LiyiImageSearchMcpServerApplication.class, args);
    }

    @Bean  // ← 加这个 Bean 就行了！
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }

    /**
     * 注册工具
     * @param imageSearchTool
     * @return
     */
    @Bean
    public ToolCallbackProvider imageSearchTools(ImageSearchTool imageSearchTool) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(imageSearchTool)
                .build();
    }
}
