package com.globaldocs.batch;

import com.globaldocs.factory.DocumentProcessorFactory;
import com.globaldocs.factory.FactoryRegistry;
import com.globaldocs.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class BatchProcessor {

    private final List<Document> queue = new ArrayList<>();

    public void addDocument(Document document) {
        queue.add(document);
    }

    public BatchResult processAll() {
        List<ProcessingResult> results = new ArrayList<>();

        Map<Country, List<Document>> groupedByCountry = queue.stream()
                .collect(Collectors.groupingBy(Document::getCountry));

        groupedByCountry.forEach((country, documents) -> {
            DocumentProcessorFactory factory = FactoryRegistry.getFactory(country);
            for (Document doc : documents) {
                results.add(factory.process(doc));
            }
        });

        queue.clear();
        return new BatchResult(results);
    }

    public int getQueueSize() {
        return queue.size();
    }
}
