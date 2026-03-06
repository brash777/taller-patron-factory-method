package com.globaldocs.model;

public enum Country {
    COLOMBIA("Colombia", "CO", "COP", "DIAN"),
    MEXICO("Mexico", "MX", "MXN", "SAT"),
    ARGENTINA("Argentina", "AR", "ARS", "AFIP"),
    CHILE("Chile", "CL", "CLP", "SII");

    private final String name;
    private final String code;
    private final String currency;
    private final String regulatoryAuthority;

    Country(String name, String code, String currency, String regulatoryAuthority) {
        this.name = name;
        this.code = code;
        this.currency = currency;
        this.regulatoryAuthority = regulatoryAuthority;
    }

    public String getName() { return name; }
    public String getCode() { return code; }
    public String getCurrency() { return currency; }
    public String getRegulatoryAuthority() { return regulatoryAuthority; }

    @Override
    public String toString() {
        return name + " (" + regulatoryAuthority + ")";
    }
}
