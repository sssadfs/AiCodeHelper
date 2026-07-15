package org.sdau.aicodehelper.rag;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.sdau.aicodehelper.config.AiAssistantProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class RagConfig {

    //向量模型实例
    @Resource
    private EmbeddingModel embeddingModel;

    //向量化后数据存储的位置（放在内存进行存储）
    @Resource
    private EmbeddingStore<TextSegment> embeddingStore;

    //加载配置信息
    @Resource
    private AiAssistantProperties properties;

    @Bean
    public ContentRetriever contentRetriever(){
        log.info("");

        log.info("初始化内容检索器: maxResults = {},minScore = {}",
                properties.getRagMaxResults(),
                properties.getRagMinScore());

        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(embeddingStore)            //向量存储内存对象
                .embeddingModel(embeddingModel)        //向量化模型
                .maxResults(properties.getRagMaxResults()) //最多检索几个相似片段
                .minScore(properties.getRagMinScore())     //置信度
                .build();
    }
}
