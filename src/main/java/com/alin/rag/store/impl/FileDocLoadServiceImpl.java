package com.alin.rag.store.impl;

import com.alin.rag.store.DocLoadService;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.parser.TextDocumentParser;
import org.springframework.stereotype.Service;

import java.io.FileInputStream;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/**
 * 加载本地文件
 */
@Service
public class FileDocLoadServiceImpl implements DocLoadService {

    @Override
    public List<Document> load(Path path) {
        URL resource = FileDocLoadServiceImpl.class.getClassLoader().getResource(path.toString());
        if (resource == null) {
            throw new RuntimeException("目录下没有任何资源");
        }
        try (Stream<Path> list = Files.list(Path.of(resource.toURI()))){
            TextDocumentParser parser = new TextDocumentParser();

            return list.filter(Files::isRegularFile)
                    // 限定文档必须是md文档
                    .filter(f -> f.getFileName().toString().endsWith(".md"))
                    .map(m -> {
                        try {
                            Document doc = parser.parse(Files.newInputStream(m));
                            doc.metadata().put("source_file", m.getFileName().toString());
                            return doc;
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    }).toList();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }
}
