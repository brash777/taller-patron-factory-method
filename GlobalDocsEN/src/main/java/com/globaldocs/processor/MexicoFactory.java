package com.globaldocs.processor;

import com.globaldocs.exception.InvalidDocumentException;
import com.globaldocs.exception.ProcessingException;
import com.globaldocs.factory.*;
import com.globaldocs.model.*;

import java.util.ArrayList;
import java.util.List;

public class MexicoFactory extends DocumentProcessorFactory {

    @Override
    public Country getCountry() {
        return Country.MEXICO;
    }

    @Override
    protected SpecializedProcessor createProcessor(DocumentType type) {
        return switch (type) {
            case ELECTRONIC_INVOICE  -> new CFDIInvoiceMexico();
            case TAX_DECLARATION     -> new TaxDeclarationMexico();
            case LEGAL_CONTRACT      -> new LegalContractMexico();
            case FINANCIAL_REPORT    -> new FinancialReportMexico();
            case DIGITAL_CERTIFICATE -> new ESignatureMexico();
        };
    }

    @Override
    protected RegulatoryValidator createValidator() {
        return new SATValidator();
    }

    @Override
    protected CodeGenerator createCodeGenerator() {
        return new SATUUIDGenerator();
    }

    private static class SATValidator implements RegulatoryValidator {
        private final List<String> logs = new ArrayList<>();

        @Override
        public void validate(Document document) throws InvalidDocumentException {
            logs.add("SAT: Verifying taxpayer RFC with homoclave");
            logs.add("SAT: Validating CFDI 4.0 structure (Annex 20)");
            logs.add("SAT: Verifying active digital seal certificate (CSD)");
            logs.add("SAT: Checking Authorized Certification Provider (PAC)");
            logs.add("SAT: Validating UsoCFDI and RegimenFiscalReceptor fields");

            if (document.getType() == DocumentType.ELECTRONIC_INVOICE
                    && document.getFormat() == FileFormat.CSV) {
                throw new InvalidDocumentException(
                        "CFDI invoices cannot be .csv format (CFF Art. 29)",
                        "SAT-CFDI-001", "MX");
            }
            if (document.getSizeBytes() > 4_194_304) {
                throw new InvalidDocumentException(
                        "Document exceeds 4 MB allowed by the PAC",
                        "SAT-SIZE-001", "MX");
            }
            logs.add("SAT: Validation approved (Miscellaneous Tax Resolution 2024)");
        }

        @Override public List<String> getLogs() { return logs; }
        @Override public String getRegulatoryAuthority() { return "SAT"; }
    }

    private static class SATUUIDGenerator implements CodeGenerator {
        @Override
        public String generate(Document document) {
            String uuid = java.util.UUID.randomUUID().toString().toUpperCase();
            return "CFDI-MX-" + uuid.substring(0, 18);
        }
        @Override public String getFormat() { return "UUID v4 / Fiscal Folio CFDI Mexico"; }
    }

    private static class CFDIInvoiceMexico implements SpecializedProcessor {
        private final List<String> logs = new ArrayList<>();
        @Override public String getName() { return "CFDI 4.0 Invoice Processor - SAT Mexico"; }
        @Override
        public void process(Document document) throws ProcessingException {
            logs.add("MX: Generating CFDI version 4.0 with all mandatory nodes");
            logs.add("MX: Applying taxpayer digital seal (CSD)");
            logs.add("MX: Stamping with SAT-authorized PAC provider");
            logs.add("MX: Retrieving UUID (Fiscal Folio) from TimbreFiscalDigital complement");
            logs.add("MX: Generating printed representation PDF with QR code");
            logs.add("MX: Validating Carta Porte 2.0 complement if applicable");
        }
        @Override public List<String> getLogs() { return logs; }
    }

    private static class TaxDeclarationMexico implements SpecializedProcessor {
        private final List<String> logs = new ArrayList<>();
        @Override public String getName() { return "Tax Declaration Processor - SAT Mexico"; }
        @Override
        public void process(Document document) throws ProcessingException {
            logs.add("MX: Calculating ISR (Income Tax) Art. 9 LISR");
            logs.add("MX: Determining transferred/creditable VAT at 16% standard rate");
            logs.add("MX: Calculating IEPS if applicable for special goods");
            logs.add("MX: Generating annual corporate declaration (DEM form)");
            logs.add("MX: Integrating with portal e.sat.sat.gob.mx");
        }
        @Override public List<String> getLogs() { return logs; }
    }

    private static class LegalContractMexico implements SpecializedProcessor {
        private final List<String> logs = new ArrayList<>();
        @Override public String getName() { return "Legal Contract Processor - Mexico"; }
        @Override
        public void process(Document document) throws ProcessingException {
            logs.add("MX: Verifying Mexican Federal Civil Code requirements");
            logs.add("MX: Validating advanced electronic signature (FIEL / e.firma)");
            logs.add("MX: Verifying NOM-151-SCFI-2016 for data messages");
            logs.add("MX: Registering before authorized electronic notary");
        }
        @Override public List<String> getLogs() { return logs; }
    }

    private static class FinancialReportMexico implements SpecializedProcessor {
        private final List<String> logs = new ArrayList<>();
        @Override public String getName() { return "Financial Report Processor - CNBV Mexico"; }
        @Override
        public void process(Document document) throws ProcessingException {
            logs.add("MX: Applying Mexican NIF (Financial Reporting Standards)");
            logs.add("MX: Validating XBRL format for CNBV");
            logs.add("MX: Verifying financial statements: Balance Sheet and Income Statement");
            logs.add("MX: Integrating with EMISNET system for public companies");
        }
        @Override public List<String> getLogs() { return logs; }
    }

    private static class ESignatureMexico implements SpecializedProcessor {
        private final List<String> logs = new ArrayList<>();
        @Override public String getName() { return "e.firma / FIEL Certificate Processor - SAT Mexico"; }
        @Override
        public void process(Document document) throws ProcessingException {
            logs.add("MX: Verifying e.firma issued by SAT");
            logs.add("MX: Validating taxpayer .cer and .key files");
            logs.add("MX: Checking validity via SAT OCSP service");
            logs.add("MX: Verifying NOM-151 timestamp compliance");
        }
        @Override public List<String> getLogs() { return logs; }
    }
}
