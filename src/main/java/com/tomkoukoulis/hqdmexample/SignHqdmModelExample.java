package com.tomkoukoulis.hqdmexample;

import uk.gov.gchq.hqdm.iri.HQDM;
import uk.gov.gchq.hqdm.iri.IRI;
import uk.gov.gchq.hqdm.model.*;
import uk.gov.gchq.hqdm.model.impl.*;
import uk.gov.gchq.magmacore.database.MagmaCoreJenaDatabase;

import java.util.ArrayList;
import java.util.List;

import static uk.gov.gchq.magmacore.util.DataObjectUtils.USER_BASE;
import static uk.gov.gchq.magmacore.util.DataObjectUtils.uid;

public class SignHqdmModelExample {

    public static SignHqdmModel createEntities(
            String tableCellContent
    ) {
        List<Thing> entities = new ArrayList<>();
        // REFERENCE DATA (ie. schema)
        ReferenceDataBuilder referenceDataBuilder = new ReferenceDataBuilder(entities);
        referenceDataBuilder.setTableCellContent(tableCellContent);
        PossibleWorld possibleWorld = new PossibleWorldImpl(new IRI(USER_BASE, uid()));
        possibleWorld.addStringValue(HQDM.ENTITY_NAME, "POSSIBLE_WORLD");
        referenceDataBuilder.setPossibleWorld(possibleWorld);
        Role recognisingLanguageCommunityRole = new RoleImpl.Builder(new IRI(USER_BASE, uid()))
                .build();
        recognisingLanguageCommunityRole.addStringValue(HQDM.ENTITY_NAME, "RECOGNISING_LANGUAGE_COMMUNITY_ROLE");
        referenceDataBuilder.setRecognisingLanguageCommunityRole(recognisingLanguageCommunityRole);
        RecognizingLanguageCommunity recognisingLanguageCommunity
                = new RecognizingLanguageCommunityImpl.Builder(new IRI(USER_BASE, uid()))
                .part_Of_Possible_World_M(possibleWorld)
                .member_Of_Kind_M(recognisingLanguageCommunityRole)
                .build();
        recognisingLanguageCommunity.addStringValue(HQDM.ENTITY_NAME, "RECOGNISING_LANGUAGE_COMMUNITY");
        referenceDataBuilder.setRecognisingLanguageCommunity(recognisingLanguageCommunity);
        KindOfSociallyConstructedObject kindOfSign
                = new KindOfSociallyConstructedObjectImpl.Builder(new IRI(USER_BASE, uid()))
                .build();
        kindOfSign.addStringValue(HQDM.ENTITY_NAME, "KIND_OF_SIGN");
        referenceDataBuilder.setKindOfSign(kindOfSign);
        Pattern pattern = new PatternImpl.Builder(new IRI(USER_BASE, uid()))
                .build();
        pattern.addStringValue(HQDM.ENTITY_NAME, "PATTERN");
        referenceDataBuilder.setPattern(pattern);
//        RepresentationByPattern representationByPattern =
//                new RepresentationByPatternImpl.Builder(new IRI(USER_BASE, uid()))
//                        .consists_Of_In_Members_M(recognizingLanguageCommunity)
//                        .consists_Of_By_Class_M(pattern)
//                        .represented_M(kindOfSign)
//                        .build();
//        entities.add(representationByPattern);

        Description description = new DescriptionImpl.Builder(new IRI(USER_BASE, uid()))
                .represented_M(kindOfSign)
                .consists_Of_By_Class_M(pattern)
                .consists_Of_In_Members_M(recognisingLanguageCommunity)
                .build();
        description.addStringValue(HQDM.ENTITY_NAME, "DESCRIPTION");
        referenceDataBuilder.setDescription(description);
        KindOfAssociation signAndRecognisingLanguageCommunityKindOfAssociation = new KindOfAssociationImpl.Builder(new IRI(USER_BASE, uid()))
                .build();
        signAndRecognisingLanguageCommunityKindOfAssociation
                .addStringValue(HQDM.ENTITY_NAME, "SIGN_AND_RECOGNISING_LANGUAGE_COMMUNITY_KIND_OF_ASSOCIATION");
        referenceDataBuilder.setSignAndRecognisingLanguageCommunityKindOfAssociation(signAndRecognisingLanguageCommunityKindOfAssociation);
        // ACTUAL DATA

        // This is the part of the RecognisingLanguageCommunity that exists in time only related to the Sign. It could
        // be the same as the whole life RecognisingLanguageCommunity, but this is intended to represent only its temporal
        // existence.
        ReferenceData referenceData = referenceDataBuilder.createReferenceData();
        ActualData actualData = buildActualData(entities,referenceData);
        return new SignHqdmModel(referenceData, actualData,entities);
    }

    private static ActualData buildActualData(List<Thing> entities, ReferenceData referenceData) {
        RecognizingLanguageCommunity temporalPartOfRecognisingLanguageCommunity
                = new RecognizingLanguageCommunityImpl.Builder(new IRI(USER_BASE, uid()))
                .part_Of_Possible_World_M(referenceData.getPossibleWorld())
                .member_Of_Kind_M(referenceData.getRecognisingLanguageCommunityRole())
                .temporal__Part_Of(referenceData.getRecognisingLanguageCommunity())
                .build();
        temporalPartOfRecognisingLanguageCommunity.addStringValue(HQDM.ENTITY_NAME, "Temporal part of recognising language community for " + referenceData.getTableCellContent());
        // Don't add to entities until RepresentationBySign relationship has been added to this - see line 99

        // A Sign only has meaning to a Language Community that recognises it. This is the association of the Sign and
        // its RecognizingLanguageCommunity
        RepresentationBySign representationBySign = new RepresentationBySignImpl.Builder(new IRI(USER_BASE, uid()))
                .part_Of_Possible_World_M(referenceData.getPossibleWorld())
//                .member_Of__M(representationByPattern) //Could have either RepresentationByPattern or a specialisation
                .member_Of__M(referenceData.getDescription())               //like Description
                .member_Of_Kind_M(referenceData.getSignAndRecognisingLanguageCommunityKindOfAssociation())
                .represents_M(referenceData.getPattern())
                .consists_Of_(temporalPartOfRecognisingLanguageCommunity)
                .build();
        representationBySign.addStringValue(HQDM.ENTITY_NAME, "Representation by sign for " + referenceData.getTableCellContent());
        //Don't add to entities until Sign relationship has been added to this - see line 111

        temporalPartOfRecognisingLanguageCommunity.addValue(HQDM.PARTICIPANT_IN, representationBySign.getIri());

        Sign sign = new SignImpl.Builder(new IRI(USER_BASE, uid()))
                .part_Of_Possible_World_M(referenceData.getPossibleWorld())
                .member_Of__M(referenceData.getPattern())
                .participant_In_M(representationBySign)
                .member_Of_Kind(referenceData.getKindOfSign())
                .build();
        sign.addStringValue(HQDM.ENTITY_NAME, referenceData.getTableCellContent());

        representationBySign.addValue(HQDM.CONSISTS_OF, sign.getIri());
        return new ActualDataBuilder(entities)
                .setTemporalPartOfRecognisingLanguageCommunity(temporalPartOfRecognisingLanguageCommunity)
                .setSign(sign)
                .setRepresentationBySign(representationBySign)
                .createActualData();
    }

    public static void writeEntitiesToDatabase(
    ) {
        SignHqdmModel signHqdmModel =  createEntities("Test data");

        MagmaCoreJenaDatabase tdb = new MagmaCoreJenaDatabase("tdb");
        tdb.begin();
        signHqdmModel.getEntities().forEach(tdb::create);
        tdb.commit();
    }


}
