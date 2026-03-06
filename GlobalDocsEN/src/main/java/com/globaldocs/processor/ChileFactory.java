package com.globaldocs.processor;

import com.globaldocs.exception.InvalidDocumentException;
import com.globaldocs.exception.ProcessingException;
import com.globaldocs.factory.*;
import com.globaldocs.model.*;

import java.util.ArrayList;
import java.util.List;

public class ChileFactory extends DocumentProcessorFactory {

    @Override
    public Country getCountry() {
        return Country.CHILE;
    }

    @Override
    protected SpecializedProcessor createProcessor(DocumentType type) {
        return switch (type) {
            case ELECTRONIC_INVOICE  -> new DTEChile();
            case TAX_DECLARATION     -> new TaxDeclarationChile();
            case LEGAL_CONTRACT      -> new LegalContractChile();
            case FINANCIAL_REPORT    -> new FinancialReportChile();
            case DIGITAL_CERTIFICATE -> new DigitalCertificateChile();
        };
    }

    @Override
    protected RegulatoryValidator createValidator() {
        return new SIIValidator();
    }

    @Override
    protected CodeGenerator createCodeGenerator() {
        return new SIIFolioGenerator();
    }

    private static class SIIValidator implements RegulatoryValidator {
        private final List<String> logs = new ArrayList<>();

        @Override
        public void validate(Document document) throws InvalidDocumentException {
            logs.add("SII: Verifying issuer RUT (format XX.XXX.XXX-X)");
            logs.add("SII: Validating DTE XML structure against SII XSD schema");
            logs.add("SII: Verifying advanced electronic signature (FEA)");
            logs.add("SII: Checking CAF (Folio Authorization Code) validity");
            logs.add("SII: Validating electronic stamp with issuer private key");

            if (document.getType() == DocumentType.ELECTRONIC_INVOICE
                    && document.getFormat() == FileFormat.XLSX) {
                throw new InvalidDocumentException(
                        ".xlsx format is not valid for DTE (SII Resolution 45/2003)",
                        "SII-DTE-001", "CL");
            }
            if (document.getSizeBytes() > 8_388_608) {
                throw new InvalidDocumentException(
                        "Document exceeds 8 MB allowed by SII",
                        "SII-SIZE-001", "CL");
            }
            logs.add("SII: Validation approved (Resolution 45/2003 and Law 20.727)");
        }

        @Override public List<String> getLogs() { return logs; }
        @Override public String getRegulatoryAuthority() { return "SII"; }
    }

    private static class SIIFolioGenerator implements CodeGenerator {
        @Override
        public String generate(Document document) {
            int folio = Math.abs(document.getId().hashCode()) % 9_999_999 + 1;
            return String.format("DTE-CL-%s-F%07d", document.getCountry().getCode(), folio);
        }
        @Override public String getFormat() { return "CAF Folio / DTE Chile SII"; }
    }

    private static class DTEChile implements SpecializedProcessor {
        private final List<String> logs = new ArrayList<>();
        @Override public String getName() { return "DTE (Electronic Tax Document) Processor - SII Chile"; }
        @Override
        public void process(Document document) throws ProcessingException {
            logs.add("CL: Generating DTE XML per SII schema TipoDTE 33 taxable invoice");
            logs.add("CL: Assigning folio from active CAF (Folio Authorization Code)");
            logs.add("CL: Computing electronic stamp with SHA1withRSA algorithm");
            logs.add("CL: Applying 19% VAT general rate or exempt based on business activity");
            logs.add("CL: Sending to SII for validation: palena.sii.cl");
            logs.add("CL: Sending copy to receiver by email (mandatory under Law 20.727)");
        }
        @Override public List<String> getLogs() { return logs; }
    }

    private static class TaxDeclarationChile implements SpecializedProcessor {
        private final List<String> logs = new ArrayList<>();
        @Override public String getName() { return "Tax Declaration Processor - SII Chile"; }
        @Override
        public void process(Document document) throws ProcessingException {
            logs.add("CL: Preparing Form 29 (monthly VAT) or F22 (annual income tax)");
            logs.add("CL: Calculating PPM (Monthly Provisional Payments) Art. 84 LIR");
            logs.add("CL: Determining first-category tax (27% for large companies)");
            logs.add("CL: Calculating global complementary tax for individuals");
            logs.add("CL: Integrating with SII system misiir.sii.cl online declaration");
        }
        @Override public List<String> getLogs() { return logs; }
    }

    private static class LegalContractChile implements SpecializedProcessor {
        private final List<String> logs = new ArrayList<>();
        @Override public String getName() { return "Legal Contract Processor - Chile (Law 19.799)"; }
        @Override
        public void process(Document document) throws ProcessingException {
            logs.add("CL: Verifying Chilean Civil Code (Bello) requirements");
            logs.add("CL: Validating advanced electronic signature (FEA) under Law 19.799");
            logs.add("CL: Verifying accredited CSP (Certification Service Providers)");
            logs.add("CL: Registering at Registry of Real Estate if applicable");
        }
        @Override public List<String> getLogs() { return logs; }
    }

    private static class FinancialReportChile implements SpecializedProcessor {
        private final List<String> logs = new ArrayList<>();
        @Override public String getName() { return "Financial Report Processor - CMF Chile"; }
        @Override
        public void process(Document document) throws ProcessingException {
            logs.add("CL: Applying IFRS adopted by Chile (CMF Circular 856/2015)");
            logs.add("CL: Validating XBRL format for CMF (Financial Market Commission)");
            logs.add("CL: Verifying disclosure notes per NCG 30 CMF");
            logs.add("CL: Integrating with FECu system (Uniform Coded Statistical Report)");
        }
        @Override public List<String> getLogs() { return logs; }
    }

    private static class DigitalCertificateChile implements SpecializedProcessor {
        private final List<String> logs = new ArrayList<>();
        @Override public String getName() { return "Digital Certificate Processor - E-CERT Chile"; }
        @Override
        public void process(Document document) throws ProcessingException {
            logs.add("CL: Verifying accredited CSP registered with MINECON (E-Cert, BancoEstado, etc.)");
            logs.add("CL: Validating advanced electronic signature (FEA) under Law 19.799");
            logs.add("CL: Checking OCSP from issuing CSP");
            logs.add("CL: Verifying timestamp from accredited TSA in Chile");
        }
        @Override public List<String> getLogs() { return logs; }
    }
}
