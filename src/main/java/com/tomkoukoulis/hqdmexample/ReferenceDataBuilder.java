package com.tomkoukoulis.hqdmexample;

import uk.gov.gchq.hqdm.model.*;

import java.util.List;

public class ReferenceDataBuilder {
    private KindOfAssociation signAndRecognisingLanguageCommunityKindOfAssociation;
    private RecognizingLanguageCommunity recognisingLanguageCommunity;
    private KindOfSociallyConstructedObject kindOfSign;
    private Role recognisingLanguageCommunityRole;
    private PossibleWorld possibleWorld;
    private Description description;
    private Pattern pattern;
    private String tableCellContent;
    private final List<Thing> entities;

    public ReferenceDataBuilder(List<Thing> entities) {
        this.entities = entities;
    }

    public ReferenceDataBuilder setSignAndRecognisingLanguageCommunityKindOfAssociation(KindOfAssociation signAndRecognisingLanguageCommunityKindOfAssociation) {
        this.signAndRecognisingLanguageCommunityKindOfAssociation = signAndRecognisingLanguageCommunityKindOfAssociation;
        entities.add(signAndRecognisingLanguageCommunityKindOfAssociation);
        return this;
    }

    public ReferenceDataBuilder setRecognisingLanguageCommunity(RecognizingLanguageCommunity recognisingLanguageCommunity) {
        this.recognisingLanguageCommunity = recognisingLanguageCommunity;
        entities.add(recognisingLanguageCommunity);
        return this;
    }

    public ReferenceDataBuilder setKindOfSign(KindOfSociallyConstructedObject kindOfSign) {
        this.kindOfSign = kindOfSign;
        entities.add(kindOfSign);
        return this;
    }

    public ReferenceDataBuilder setRecognisingLanguageCommunityRole(Role recognisingLanguageCommunityRole) {
        this.recognisingLanguageCommunityRole = recognisingLanguageCommunityRole;
        entities.add(recognisingLanguageCommunityRole);
        return this;
    }

    public ReferenceDataBuilder setPossibleWorld(PossibleWorld possibleWorld) {
        this.possibleWorld = possibleWorld;
        entities.add(possibleWorld);
        return this;
    }

    public ReferenceDataBuilder setDescription(Description description) {
        this.description = description;
        entities.add(description);
        return this;
    }

    public ReferenceDataBuilder setPattern(Pattern pattern) {
        this.pattern = pattern;
        entities.add(pattern);
        return this;
    }

    public ReferenceDataBuilder setTableCellContent(String tableCellContent) {
        this.tableCellContent = tableCellContent;
        return this;
    }

    public ReferenceData createReferenceData() {
        return new ReferenceData(signAndRecognisingLanguageCommunityKindOfAssociation, recognisingLanguageCommunity, kindOfSign, recognisingLanguageCommunityRole, possibleWorld, description, pattern, tableCellContent);
    }
}