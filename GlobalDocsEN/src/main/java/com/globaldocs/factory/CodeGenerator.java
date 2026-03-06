package com.globaldocs.factory;

import com.globaldocs.model.Document;

public interface CodeGenerator {
    String generate(Document document);
    String getFormat();
}
