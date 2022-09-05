package com.tomkoukoulis.hqdmexample;

import uk.gov.gchq.hqdm.model.RecognizingLanguageCommunity;
import uk.gov.gchq.hqdm.model.RepresentationBySign;
import uk.gov.gchq.hqdm.model.Sign;
import uk.gov.gchq.hqdm.model.Thing;

import java.util.List;

public class ActualDataBuilder {
    private RecognizingLanguageCommunity temporalPartOfRecognisingLanguageCommunity;
    private RepresentationBySign representationBySign;
    private Sign sign;
    private final List<Thing> entities;

    public ActualDataBuilder(List<Thing> entities) {
        this.entities = entities;
    }

    public ActualDataBuilder setTemporalPartOfRecognisingLanguageCommunity(RecognizingLanguageCommunity temporalPartOfRecognisingLanguageCommunity) {
        this.temporalPartOfRecognisingLanguageCommunity = temporalPartOfRecognisingLanguageCommunity;
        entities.add(temporalPartOfRecognisingLanguageCommunity);
        return this;
    }

    public ActualDataBuilder setRepresentationBySign(RepresentationBySign representationBySign) {
        this.representationBySign = representationBySign;
        entities.add(representationBySign);
        return this;
    }

    public ActualDataBuilder setSign(Sign sign) {
        this.sign = sign;
        entities.add(sign);
        return this;
    }

    public ActualData createActualData() {
        return new ActualData(temporalPartOfRecognisingLanguageCommunity, representationBySign, sign);
    }
}