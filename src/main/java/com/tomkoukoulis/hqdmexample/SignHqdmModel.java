package com.tomkoukoulis.hqdmexample;

import uk.gov.gchq.hqdm.model.Thing;

import java.util.List;

/**
 * @author: Bahattin Kaya
 * @since: 5.09.2022
 */
public class SignHqdmModel {
    private final ReferenceData referenceData;

    private final ActualData actualData;
    private final List<Thing> entities;

    public SignHqdmModel(ReferenceData referenceData, ActualData actualData, List<Thing> entities) {
        this.referenceData = referenceData;
        this.actualData = actualData;
        this.entities = entities;
    }

    public ReferenceData getReferenceData() {
        return referenceData;
    }

    public ActualData getActualData() {
        return actualData;
    }

    public List<Thing> getEntities() {
        return entities;
    }
}
