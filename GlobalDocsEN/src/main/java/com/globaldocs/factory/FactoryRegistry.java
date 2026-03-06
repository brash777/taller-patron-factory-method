package com.globaldocs.factory;

import com.globaldocs.model.Country;
import com.globaldocs.processor.ColombiaFactory;
import com.globaldocs.processor.MexicoFactory;
import com.globaldocs.processor.ArgentinaFactory;
import com.globaldocs.processor.ChileFactory;

public final class FactoryRegistry {

    private FactoryRegistry() {}

    public static DocumentProcessorFactory getFactory(Country country) {
        return switch (country) {
            case COLOMBIA  -> new ColombiaFactory();
            case MEXICO    -> new MexicoFactory();
            case ARGENTINA -> new ArgentinaFactory();
            case CHILE     -> new ChileFactory();
        };
    }
}
