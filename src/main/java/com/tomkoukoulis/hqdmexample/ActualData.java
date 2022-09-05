package com.tomkoukoulis.hqdmexample;

import uk.gov.gchq.hqdm.model.RecognizingLanguageCommunity;
import uk.gov.gchq.hqdm.model.RepresentationBySign;
import uk.gov.gchq.hqdm.model.Sign;

/**
 * @author: Bahattin Kaya
 * @since: 5.09.2022
 */
public class ActualData {

    private final RecognizingLanguageCommunity temporalPartOfRecognisingLanguageCommunity;

    private final RepresentationBySign representationBySign;

    private final Sign sign;

    public ActualData(RecognizingLanguageCommunity temporalPartOfRecognisingLanguageCommunity, RepresentationBySign representationBySign, Sign sign) {
        this.temporalPartOfRecognisingLanguageCommunity = temporalPartOfRecognisingLanguageCommunity;
        this.representationBySign = representationBySign;
        this.sign = sign;
    }

    public RecognizingLanguageCommunity getTemporalPartOfRecognisingLanguageCommunity() {
        return temporalPartOfRecognisingLanguageCommunity;
    }

    public RepresentationBySign getRepresentationBySign() {
        return representationBySign;
    }

    public Sign getSign() {
        return sign;
    }
}
