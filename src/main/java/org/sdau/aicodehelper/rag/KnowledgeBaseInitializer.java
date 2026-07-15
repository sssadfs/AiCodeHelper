package org.sdau.aicodehelper.rag;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.sdau.aicodehelper.config.AiAssistantProperties;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Slf4j
@Component
public class KnowledgeBaseInitializer {
    //向量模型实例
    @Resource
    private EmbeddingModel embeddingModel;

    //向量化后数据存储的位置（放在内存进行存储）
    @Resource
    private EmbeddingStore<TextSegment> embeddingStore;

    //加载配置信息
    @Resource
    private AiAssistantProperties properties;

    //对文档切割，并向量化入库
//    @PostConstruct  //项目启动时初始化该方法
    public void ingestorDocument(){
        Path docPath = Path.of(properties.getDocPath());
        if(!Files.exists(docPath)){
            log.warn("文档目录不存在，跳过知识库进行初始化:{}",properties.getDocPath());
            return;
        }
        log.info("开始加载知识库文档:{}",properties.getDocPath());
        //加载指定目录下的所有文档到集合中
        List<Document> documents = FileSystemDocumentLoader
                .loadDocuments(properties.getDocPath());

        if(documents.isEmpty()){
            log.warn("当前目录未找到任何文档，请检查目录:{}",properties.getDocPath());
            return;
        }
        log.info("共加载了 {} 个文档，开始向量化入库....",documents.size());

        //创建入库器并执行入库
        EmbeddingStoreIngestor ingestor = createIngestor();
        ingestor.ingest(documents);
        log.info("知识库初始化完成，共处理 {} 个文档",documents.size());
    }

    private EmbeddingStoreIngestor createIngestor(){
        log.info("创建文档入库器: chunkSize = "+properties.getChunkSize());

        return EmbeddingStoreIngestor.builder()
                .documentSplitter(
                        //文档分割器:使用递归分割策略，指定分块大小和重合数量
                        DocumentSplitters.recursive(
                                properties.getChunkSize(),
                                properties.getChunkOverlap()
                        )
                )
                //对文本片段进行增强处理(添加信息来源文件名)
                .textSegmentTransformer(this::enrichWithSource)
                //向量化模型
                .embeddingModel(embeddingModel)
                //设置向量存储到内存中
                .embeddingStore(embeddingStore)
                .build();
    }

    /**
     * 增强文本片段，添加来源信息
     * @param segment 原始的文本片段
     * @return 包含来源信息的增强的文本片段
     * */
    private TextSegment enrichWithSource(TextSegment segment){
        //提取文件名
        String fileName = segment.metadata().getString("file_name");

        //在文本开头添加来源标识
        String text = String.format("【来源:%s】\n%s",fileName,segment.text());

        //创建新的文本片段(来源 + 原有数据)
        return TextSegment.from(text,segment.metadata());
    }


}
