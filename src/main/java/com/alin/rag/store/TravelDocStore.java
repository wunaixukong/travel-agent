package com.alin.rag.store;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.filter.Filter;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

import static dev.langchain4j.store.embedding.filter.MetadataFilterBuilder.metadataKey;

@Slf4j
@Component
public class TravelDocStore {

    private static final String DOCS_DIR = "travel-docs";
    private static final String META_SOURCE_FILE = "source_file";
    private static final String META_FILE_HASH = "file_hash";

    private final DocLoadService loadService;
    private final EmbeddingModel embeddingModel;
    private final EmbeddingStore<TextSegment> embeddingStore;

    @Autowired
    public TravelDocStore(@Qualifier("fileDocLoadServiceImpl") DocLoadService loadService,
                          EmbeddingModel embeddingModel,
                          EmbeddingStore<TextSegment> embeddingStore) {
        this.loadService = loadService;
        this.embeddingModel = embeddingModel;
        this.embeddingStore = embeddingStore;
    }

    @PostConstruct
    public void init() {
        List<Document> documents = loadService.load(Path.of(DOCS_DIR));
        if (documents.isEmpty()) {
            log.warn("travel-docs 目录下没有找到任何文档");
            return;
        }

        List<Document> toIngest = new ArrayList<>();
        for (Document doc : documents) {
            String sourceFile = doc.metadata().getString(META_SOURCE_FILE);
            String hash = contentHash(doc.text());

            if (isAlreadyIndexed(sourceFile, hash)) {
                log.info("文档 [{}] 未变更，跳过", sourceFile);
                continue;
            }

            // 文件新增或内容有变更：先删除旧 segments 再重新写入
            removeOldSegments(sourceFile);
            doc.metadata().put(META_FILE_HASH, hash);
            toIngest.add(doc);
        }

        if (toIngest.isEmpty()) {
            log.info("所有文档已是最新，无需写入");
            return;
        }

        DocumentSplitter splitter = DocumentSplitters.recursive(500, 50);
        EmbeddingStoreIngestor.builder()
                .documentSplitter(splitter)
                .embeddingModel(embeddingModel)
                .embeddingStore(embeddingStore)
                .build()
                .ingest(toIngest);

        log.info("旅游攻略写入完成，新增/更新 {}/{} 篇文档", toIngest.size(), documents.size());
    }

    /**
     * 用 source_file + file_hash 双重过滤判断文档是否已以当前内容索引。
     * hash 不同说明文件已更新，需要重新索引。
     */
    private boolean isAlreadyIndexed(String sourceFile, String hash) {
        if (sourceFile == null) return false;
        try {
            Filter filter = metadataKey(META_SOURCE_FILE).isEqualTo(sourceFile)
                    .and(metadataKey(META_FILE_HASH).isEqualTo(hash));
            var probe = embeddingModel.embed(sourceFile).content();
            var result = embeddingStore.search(
                    EmbeddingSearchRequest.builder()
                            .queryEmbedding(probe)
                            .maxResults(1)
                            .filter(filter)
                            .build());
            return !result.matches().isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 删除指定文件对应的所有旧 segments，确保更新后不会出现新旧两份数据共存。
     */
    private void removeOldSegments(String sourceFile) {
        if (sourceFile == null) return;
        try {
            embeddingStore.removeAll(metadataKey(META_SOURCE_FILE).isEqualTo(sourceFile));
            log.info("已清除文档 [{}] 的旧索引", sourceFile);
        } catch (Exception e) {
            log.warn("清除文档 [{}] 旧索引失败: {}", sourceFile, e.getMessage());
        }
    }

    private String contentHash(String text) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw new RuntimeException("计算文档 hash 失败", e);
        }
    }
}
