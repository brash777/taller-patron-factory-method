package com.globaldocs.factory;

import com.globaldocs.exception.InvalidDocumentException;
import com.globaldocs.exception.ProcessingException;
import com.globaldocs.model.*;

import java.util.ArrayList;
import java.util.List;

public abstract class DocumentProcessorFactory {

    protected abstract SpecializedProcessor createProcessor(DocumentType type);
    protected abstract RegulatoryValidator createValidator();
    protected abstract CodeGenerator createCodeGenerator();
    public abstract Country getCountry();

    public final ProcessingResult process(Document document) {
        long start = System.currentTimeMillis();
        List<String> logs = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        try {
            logs.add("Starting processing in " + getCountry().getName()
                    + " [" + getCountry().getRegulatoryAuthority() + "]");

            validateFormat(document);
            logs.add("File format verified: " + document.getFormat().getExtension());

            document.setStatus(DocumentStatus.VALIDATING);
            RegulatoryValidator validator = createValidator();
            validator.validate(document);
            logs.addAll(validator.getLogs());

            document.setStatus(DocumentStatus.PROCESSING);
            SpecializedProcessor processor = createProcessor(document.getType());
            logs.add("Processor assigned: " + processor.getName());
            processor.process(document);
            logs.addAll(processor.getLogs());

            CodeGenerator generator = createCodeGenerator();
            String code = generator.generate(document);
            document.setValidationCode(code);
            logs.add("Validation code generated: " + code);

            document.setStatus(DocumentStatus.COMPLETED);
            document.setProcessingResult("Successfully processed in " + getCountry().getName());
            logs.add("Document completed successfully");

            return new ProcessingResult(document, true, logs, errors,
                    System.currentTimeMillis() - start);

        } catch (InvalidDocumentException e) {
            errors.add("Validation failed [" + e.getErrorCode() + "]: " + e.getMessage());
            document.setStatus(DocumentStatus.REJECTED);
            return new ProcessingResult(document, false, logs, errors,
                    System.currentTimeMillis() - start);

        } catch (ProcessingException e) {
            errors.add("Processing error: " + e.getMessage());
            document.setStatus(DocumentStatus.ERROR);
            return new ProcessingResult(document, false, logs, errors,
                    System.currentTimeMillis() - start);
        }
    }

    private void validateFormat(Document document) throws InvalidDocumentException {
        if (document.getFormat() == null) {
            throw new InvalidDocumentException(
                    "Null file format", "FMT-001", getCountry().getCode());
        }
    }
}
