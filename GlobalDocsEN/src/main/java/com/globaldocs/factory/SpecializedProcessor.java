package com.globaldocs.factory;

import com.globaldocs.exception.ProcessingException;
import com.globaldocs.model.Document;
import java.util.List;

public interface SpecializedProcessor {
    String getName();
    void process(Document document) throws ProcessingException;
    List<String> getLogs();
}
