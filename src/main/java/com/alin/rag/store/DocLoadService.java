package com.alin.rag.store;

import dev.langchain4j.data.document.Document;

import java.nio.file.Path;
import java.util.List;

/**
 * 文档加载器
 */
public interface DocLoadService {

    List<Document> load(Path path);

}
