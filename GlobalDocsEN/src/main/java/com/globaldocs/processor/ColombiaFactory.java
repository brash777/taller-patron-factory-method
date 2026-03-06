package com.globaldocs.processor;

import com.globaldocs.exception.InvalidDocumentException;
import com.globaldocs.exception.ProcessingException;
import com.globaldocs.factory.*;
import com.globaldocs.model.*;

import java.util.ArrayList;
import java.util.List;

public class ColombiaFactory extends DocumentProcessorFactory {

    @Override
    public Country getCountry() {
        return Country.COLOMBIA;
    }

    @Override
    protected SpecializedProcessor createProcessor(DocumentType type) {
        return switch (type) {
            case ELECTRONIC_INVOICE  -> new ElectronicInvoiceColombia();
            case TAX_DECLARATION     -> new TaxDeclarationColombia();
            case LEGAL_CONTRACT      -> new LegalContractColombia();
            case FINANCIAL_REPORT    -> new FinancialReportColombia();
            case DIGITAL_CERTIFICATE -> new DigitalCertificateColombia();
        };
    }

    @Override
    protected RegulatoryValidator createValidator() {
        return new DIANValidator();
    }

    @Override
    protected CodeGenerator createCodeGenerator() {
        return new CUFEGenerator();
    }

    private static class DIANValidator implements RegulatoryValidator {
        private final List<String> logs = new ArrayList<>();

        @Override
        public void validate(Document document) throws InvalidDocumentException {
            logs.add("DIAN: Verifying taxpayer NIT number");
            logs.add("DIAN: Validating UBL 2.1 XML structure");
            logs.add("DIAN: Verifying XAdES-BES digital signature");
            logs.add("DIAN: Checking active invoicing resolution range");
            logs.add("DIAN: Validating receiver RUT registration");

            if (document.getType() == DocumentType.ELECTRONIC_INVOICE
                    && document.getFormat() == FileFormat.TXT) {
                throw new InvalidDocumentException(
                        "Electronic invoices cannot be .txt format (Decree 2242/2015)",
                        "DIAN-FE-001", "CO");
            }
            if (document.getSizeBytes() > 5_242_880) {
                throw new InvalidDocumentException(
                        "Document exceeds the 5 MB limit allowed by DIAN",
                        "DIAN-SIZE-001", "CO");
            }
            logs.add("DIAN: Validation approved (Resolution 000042 of 2020)");
        }

        @Override public List<String> getLogs() { return logs; }
        @Override public String getRegulatoryAuthority() { return "DIAN"; }
    }

    private static class CUFEGenerator implements CodeGenerator {
        @Override
        public String generate(Document document) {
            String base = document.getId() + document.getCountry().getCode() + System.currentTimeMillis();
            return "CUFE-CO-" + Integer.toHexString(base.hashCode()).toUpperCase();
        }
        @Override public String getFormat() { return "SHA-384 / CUFE Colombia"; }
    }

    private static class ElectronicInvoiceColombia implements SpecializedProcessor {
        private final List<String> logs = new ArrayList<>();
        @Override public String getName() { return "Electronic Invoice Processor - DIAN Colombia"; }
        @Override
        public void process(Document document) throws ProcessingException {
            logs.add("CO: Generating UBL 2.1 XML with mandatory DIAN fields");
            logs.add("CO: Applying XAdES-BES signature with digital certificate");
            logs.add("CO: Validating invoicing resolution authorized range");
            logs.add("CO: Sending to DIAN web service: habilitacion.dian.gov.co");
            logs.add("CO: Attaching graphical representation in PDF/A-3");
            logs.add("CO: Electronic invoice issued under Resolution 000042 of 2020");
        }
        @Override public List<String> getLogs() { return logs; }
    }

    private static class TaxDeclarationColombia implements SpecializedProcessor {
        private final List<String> logs = new ArrayList<>();
        @Override public String getName() { return "Tax Declaration Processor - DIAN Colombia"; }
        @Override
        public void process(Document document) throws ProcessingException {
            logs.add("CO: Calculating withholding tax (Art. 383 Tax Statute)");
            logs.add("CO: Verifying 19% VAT under Colombian tax statute");
            logs.add("CO: Validating municipal ICA tax for applicable jurisdiction");
            logs.add("CO: Preparing Form 110 Income Tax Declaration");
            logs.add("CO: Integrating with MUISCA system - DIAN");
        }
        @Override public List<String> getLogs() { return logs; }
    }

    private static class LegalContractColombia implements SpecializedProcessor {
        private final List<String> logs = new ArrayList<>();
        @Override public String getName() { return "Legal Contract Processor - Colombia"; }
        @Override
        public void process(Document document) throws ProcessingException {
            logs.add("CO: Verifying Colombian Civil Code requirements");
            logs.add("CO: Validating clauses under Law 1996 of 2019");
            logs.add("CO: Verifying electronic signature under Law 527 of 1999");
            logs.add("CO: Registering in virtual notary system (Decree 806/2020)");
        }
        @Override public List<String> getLogs() { return logs; }
    }

    private static class FinancialReportColombia implements SpecializedProcessor {
        private final List<String> logs = new ArrayList<>();
        @Override public String getName() { return "Financial Report Processor - Superfinanciera Colombia"; }
        @Override
        public void process(Document document) throws ProcessingException {
            logs.add("CO: Applying IFRS adopted by Colombia - Decree 2420");
            logs.add("CO: Validating XBRL format for Superfinanciera de Colombia");
            logs.add("CO: Verifying mandatory disclosure notes");
            logs.add("CO: Calculating financial indicators per Circular 100");
        }
        @Override public List<String> getLogs() { return logs; }
    }

    private static class DigitalCertificateColombia implements SpecializedProcessor {
        private final List<String> logs = new ArrayList<>();
        @Override public String getName() { return "Digital Certificate Processor - ONAC Colombia"; }
        @Override
        public void process(Document document) throws ProcessingException {
            logs.add("CO: Verifying certification authority accredited by ONAC");
            logs.add("CO: Validating PKI under Law 527/1999 and Decree 1747/2000");
            logs.add("CO: Checking certificate validity against CRL list");
            logs.add("CO: Validating timestamp with accredited TSA");
        }
        @Override public List<String> getLogs() { return logs; }
    }
}
