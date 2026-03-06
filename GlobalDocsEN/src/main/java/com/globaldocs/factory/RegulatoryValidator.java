package com.globaldocs.factory;

import com.globaldocs.exception.InvalidDocumentException;
import com.globaldocs.model.Document;
import java.util.List;

public interface RegulatoryValidator {
    void validate(Document document) throws InvalidDocumentException;
    List<String> getLogs();
    String getRegulatoryAuthority();
}
