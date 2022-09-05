package com.tomkoukoulis.hqdmexample;

import uk.gov.gchq.hqdm.model.*;

public class ReferenceData {
    private final KindOfAssociation signAndRecognisingLanguageCommunityKindOfAssociation;

    private final RecognizingLanguageCommunity recognisingLanguageCommunity;

    private final KindOfSociallyConstructedObject kindOfSign;
    private final Role recognisingLanguageCommunityRole;
    private final PossibleWorld possibleWorld;
    private final Description description;
    private final Pattern pattern;
    private final String tableCellContent;

    public ReferenceData(KindOfAssociation signAndRecognisingLanguageCommunityKindOfAssociation,
                         RecognizingLanguageCommunity recognisingLanguageCommunity, KindOfSociallyConstructedObject kindOfSign,
                         Role recognisingLanguageCommunityRole, PossibleWorld possibleWorld, Description description,
                         Pattern pattern, String tableCellContent) {
        this.signAndRecognisingLanguageCommunityKindOfAssociation = signAndRecognisingLanguageCommunityKindOfAssociation;
        this.recognisingLanguageCommunity = recognisingLanguageCommunity;
        this.kindOfSign = kindOfSign;
        this.recognisingLanguageCommunityRole = recognisingLanguageCommunityRole;
        this.possibleWorld = possibleWorld;
        this.description = description;
        this.pattern = pattern;
        this.tableCellContent = tableCellContent;
    }

    KindOfAssociation getSignAndRecognisingLanguageCommunityKindOfAssociation() {
        return signAndRecognisingLanguageCommunityKindOfAssociation;
    }

    RecognizingLanguageCommunity getRecognisingLanguageCommunity() {
        return recognisingLanguageCommunity;
    }

    KindOfSociallyConstructedObject getKindOfSign() {
        return kindOfSign;
    }

    Role getRecognisingLanguageCommunityRole() {
        return recognisingLanguageCommunityRole;
    }

    PossibleWorld getPossibleWorld() {
        return possibleWorld;
    }

    Description getDescription() {
        return description;
    }

    Pattern getPattern() {
        return pattern;
    }

    public String getTableCellContent() {
        return tableCellContent;
    }
}