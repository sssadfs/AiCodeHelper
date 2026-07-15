package org.sdau.aicodehelper.config;


import org.springframework.stereotype.Component;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ai.assistant")
@Component
@Data
public class AiAssistantProperties {
    private Integer ragMaxResults;
    private Double ragMinScore;
    private Integer chunkSize;
    private Integer chunkOverlap;
    private String docPath;
}
