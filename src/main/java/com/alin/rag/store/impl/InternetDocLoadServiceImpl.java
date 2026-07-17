package com.alin.rag.store.impl;

import com.alin.rag.store.DocLoadService;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.UrlDocumentLoader;
import dev.langchain4j.data.document.parser.TextDocumentParser;
import org.springframework.stereotype.Service;

import java.net.MalformedURLException;
import java.net.URI;
import java.nio.file.Path;
import java.util.List;

/**
 * 网络资源加载器
 */
@Service
public class InternetDocLoadServiceImpl implements DocLoadService {

    @Override
    public List<Document> load(Path path) {
        URI uri = path.toUri();
        try {
            Document load = UrlDocumentLoader.load(uri.toURL(), new TextDocumentParser());
            return List.of(load);
        } catch (MalformedURLException e) {

            throw new RuntimeException(e);
        }

    }
}
