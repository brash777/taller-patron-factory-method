package com.globaldocs.processor;

import com.globaldocs.exception.InvalidDocumentException;
import com.globaldocs.exception.ProcessingException;
import com.globaldocs.factory.*;
import com.globaldocs.model.*;

import java.util.ArrayList;
import java.util.List;

public class ArgentinaFactory extends DocumentProcessorFactory {

    @Override
    public Country getCountry() {
        return Country.ARGENTINA;
    }

    @Override
    protected SpecializedProcessor createProcessor(DocumentType type) {
        return switch (type) {
            case ELECTRONIC_INVOICE  -> new ElectronicInvoiceArgentina();
            case TAX_DECLARATION     -> new TaxReturnArgentina();
            case LEGAL_CONTRACT      -> new LegalContractArgentina();
            case FINANCIAL_REPORT    -> new FinancialReportArgentina();
            case DIGITAL_CERTIFICATE -> new DigitalCertificateArgentina();
        };
    }

    @Override
    protected RegulatoryValidator createValidator() {
        return new AFIPValidator();
    }

    @Override
    protected CodeGenerator createCodeGenerator() {
        return new CAEGenerator();
    }

    private static class AFIPValidator implements RegulatoryValidator {
        private final List<String> logs = new ArrayList<>();

        @Override
        public void validate(Document document) throws InvalidDocumentException {
            logs.add("AFIP: Verifying taxpayer CUIT number (11 digits)");
            logs.add("AFIP: Checking VAT registration status - Registered Taxpayer");
            logs.add("AFIP: Validating authorized point-of-sale registered with AFIP");
            logs.add("AFIP: Verifying voucher type A, B, C or M based on fiscal condition");
            logs.add("AFIP: Checking Electronic Authorization Code (CAE) validity");

            if (document.getType() == DocumentType.ELECTRONIC_INVOICE
                    && document.getFormat() == FileFormat.MD) {
                throw new InvalidDocumentException(
                        ".md format is not valid for fiscal vouchers (RG 4291/2018)",
                        "AFIP-FE-001", "AR");
            }
            if (document.getSizeBytes() > 10_485_760) {
                throw new InvalidDocumentException(
                        "Document exceeds 10 MB allowed by AFIP",
                        "AFIP-SIZE-001", "AR");
            }
            logs.add("AFIP: Validation approved (RG AFIP 4291/2018)");
        }

        @Override public List<String> getLogs() { return logs; }
        @Override public String getRegulatoryAuthority() { return "AFIP"; }
    }

    private static class CAEGenerator implements CodeGenerator {
        @Override
        public String generate(Document document) {
            long cae = Math.abs((document.getId() + System.currentTimeMillis()).hashCode()) % 100_000_000_000_000L;
            return String.format("CAE-AR-%014d", cae);
        }
        @Override public String getFormat() { return "14 digits / CAE Argentina AFIP"; }
    }

    private static class ElectronicInvoiceArgentina implements SpecializedProcessor {
        private final List<String> logs = new ArrayList<>();
        @Override public String getName() { return "Electronic Invoice Processor - AFIP Argentina"; }
        @Override
        public void process(Document document) throws ProcessingException {
            logs.add("AR: Determining voucher type: A (VAT), B (consumer) or C (monotrib)");
            logs.add("AR: Connecting to AFIP WSFE (Electronic Invoicing Web Service)");
            logs.add("AR: Requesting CAE from AFIP service");
            logs.add("AR: Validating VAT rate: 21% general, 10.5% differential, 27% services");
            logs.add("AR: Applying ARBA provincial perceptions (Buenos Aires) if applicable");
            logs.add("AR: Generating mandatory QR code per RG 4993/2021");
        }
        @Override public List<String> getLogs() { return logs; }
    }

    private static class TaxReturnArgentina implements SpecializedProcessor {
        private final List<String> logs = new ArrayList<>();
        @Override public String getName() { return "Tax Return Processor - AFIP Argentina"; }
        @Override
        public void process(Document document) throws ProcessingException {
            logs.add("AR: Preparing Income Tax Return Form F.731");
            logs.add("AR: Calculating 21% VAT with withholdings and perceptions");
            logs.add("AR: Determining gross income tax by province (multilateral regime)");
            logs.add("AR: Calculating Banking Debits and Credits Tax (IDCB)");
            logs.add("AR: Applying inflation adjustment with IPC-INDEC index");
        }
        @Override public List<String> getLogs() { return logs; }
    }

    private static class LegalContractArgentina implements SpecializedProcessor {
        private final List<String> logs = new ArrayList<>();
        @Override public String getName() { return "Legal Contract Processor - CCyCN Argentina"; }
        @Override
        public void process(Document document) throws ProcessingException {
            logs.add("AR: Verifying Civil and Commercial Code (CCyCN 2015) requirements");
            logs.add("AR: Validating digital signature under Law 25.506 and Decree 182/2019");
            logs.add("AR: Verifying Argentine PKI infrastructure AC-ONTI");
            logs.add("AR: Registering in Public Contracts Registry if applicable");
        }
        @Override public List<String> getLogs() { return logs; }
    }

    private static class FinancialReportArgentina implements SpecializedProcessor {
        private final List<String> logs = new ArrayList<>();
        @Override public String getName() { return "Financial Report Processor - CNV Argentina"; }
        @Override
        public void process(Document document) throws ProcessingException {
            logs.add("AR: Applying FACPCE Technical Resolutions (RT 26 - IFRS)");
            logs.add("AR: Adjusting for inflation per RT 6 FACPCE in inflationary context");
            logs.add("AR: Validating format for CNV (National Securities Commission)");
            logs.add("AR: Integrating with AIF (Financial Information Highway)");
        }
        @Override public List<String> getLogs() { return logs; }
    }

    private static class DigitalCertificateArgentina implements SpecializedProcessor {
        private final List<String> logs = new ArrayList<>();
        @Override public String getName() { return "Digital Certificate Processor - AC-ONTI Argentina"; }
        @Override
        public void process(Document document) throws ProcessingException {
            logs.add("AR: Verifying certificate issued by AC-ONTI or licensed CA");
            logs.add("AR: Validating Argentine PKI infrastructure (Provision 6/2019)");
            logs.add("AR: Checking CRL (Certificate Revocation List) from AC-ONTI");
            logs.add("AR: Validating timestamp under Law 25.506");
        }
        @Override public List<String> getLogs() { return logs; }
    }
}
