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
    public static List<Thing> createEntities(
            String tableCellContent
    ) {
        List<Thing> entities = new ArrayList<>();

        // REFERENCE DATA (ie. schema)

        PossibleWorld possibleWorld = new PossibleWorldImpl(new IRI(USER_BASE, uid()));
        possibleWorld.addStringValue(HQDM.ENTITY_NAME, "POSSIBLE_WORLD");
        entities.add(possibleWorld);

        Role recognisingLanguageCommunityRole = new RoleImpl.Builder(new IRI(USER_BASE, uid()))
                .build();
        recognisingLanguageCommunityRole.addStringValue(HQDM.ENTITY_NAME, "RECOGNISING_LANGUAGE_COMMUNITY_ROLE");
        entities.add(recognisingLanguageCommunityRole);

        RecognizingLanguageCommunity recognisingLanguageCommunity
                = new RecognizingLanguageCommunityImpl.Builder(new IRI(USER_BASE, uid()))
                .part_Of_Possible_World_M(possibleWorld)
                .member_Of_Kind_M(recognisingLanguageCommunityRole)
                .build();
        recognisingLanguageCommunity.addStringValue(HQDM.ENTITY_NAME, "RECOGNISING_LANGUAGE_COMMUNITY");
        entities.add(recognisingLanguageCommunity);

        KindOfSociallyConstructedObject kindOfSign
                = new KindOfSociallyConstructedObjectImpl.Builder(new IRI(USER_BASE, uid()))
                .build();
        kindOfSign.addStringValue(HQDM.ENTITY_NAME, "KIND_OF_SIGN");
        entities.add(kindOfSign);

        Pattern pattern = new PatternImpl.Builder(new IRI(USER_BASE, uid()))
                .build();
        pattern.addStringValue(HQDM.ENTITY_NAME, "PATTERN");
        entities.add(pattern);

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
        entities.add(description);

        KindOfAssociation signAndRecognisingLanguageCommunityKindOfAssociation = new KindOfAssociationImpl.Builder(new IRI(USER_BASE, uid()))
                .build();
        signAndRecognisingLanguageCommunityKindOfAssociation
                .addStringValue(HQDM.ENTITY_NAME, "SIGN_AND_RECOGNISING_LANGUAGE_COMMUNITY_KIND_OF_ASSOCIATION");
        entities.add(signAndRecognisingLanguageCommunityKindOfAssociation);

        List<Thing> actualEntities = buildActualData(tableCellContent, possibleWorld, recognisingLanguageCommunityRole,
                recognisingLanguageCommunity, kindOfSign, pattern, description, signAndRecognisingLanguageCommunityKindOfAssociation);

        entities.addAll(actualEntities);
        return entities;
    }

    private static List<Thing> buildActualData(String tableCellContent, PossibleWorld possibleWorld, Role recognisingLanguageCommunityRole,
                                               RecognizingLanguageCommunity recognisingLanguageCommunity, KindOfSociallyConstructedObject kindOfSign,
                                               Pattern pattern, Description description, KindOfAssociation signAndRecognisingLanguageCommunityKindOfAssociation) {
        // ACTUAL DATA

        // This is the part of the RecognisingLanguageCommunity that exists in time only related to the Sign. It could
        // be the same as the whole life RecognisingLanguageCommunity, but this is intended to represent only its temporal
        // existence.
        List<Thing> entities = new ArrayList<>();
        RecognizingLanguageCommunity temporalPartOfRecognisingLanguageCommunity
                = new RecognizingLanguageCommunityImpl.Builder(new IRI(USER_BASE, uid()))
                .part_Of_Possible_World_M(possibleWorld)
                .member_Of_Kind_M(recognisingLanguageCommunityRole)
                .temporal__Part_Of(recognisingLanguageCommunity)
                .build();
        temporalPartOfRecognisingLanguageCommunity.addStringValue(HQDM.ENTITY_NAME, "Temporal part of recognising language community for " + tableCellContent);
        // Don't add to entities until RepresentationBySign relationship has been added to this - see line 99

        // A Sign only has meaning to a Language Community that recognises it. This is the association of the Sign and
        // its RecognizingLanguageCommunity
        RepresentationBySign representationBySign = new RepresentationBySignImpl.Builder(new IRI(USER_BASE, uid()))
                .part_Of_Possible_World_M(possibleWorld)
//                .member_Of__M(representationByPattern) //Could have either RepresentationByPattern or a specialisation
                .member_Of__M(description)               //like Description
                .member_Of_Kind_M(signAndRecognisingLanguageCommunityKindOfAssociation)
                .represents_M(pattern)
                .consists_Of_(temporalPartOfRecognisingLanguageCommunity)
                .build();
        representationBySign.addStringValue(HQDM.ENTITY_NAME, "Representation by sign for " + tableCellContent);
        //Don't add to entities until Sign relationship has been added to this - see line 111

        temporalPartOfRecognisingLanguageCommunity.addValue(HQDM.PARTICIPANT_IN, representationBySign.getIri());
        entities.add(temporalPartOfRecognisingLanguageCommunity);

        Sign sign = new SignImpl.Builder(new IRI(USER_BASE, uid()))
                .part_Of_Possible_World_M(possibleWorld)
                .member_Of__M(pattern)
                .participant_In_M(representationBySign)
                .member_Of_Kind(kindOfSign)
                .build();
        sign.addStringValue(HQDM.ENTITY_NAME, tableCellContent);
        entities.add(sign);

        representationBySign.addValue(HQDM.CONSISTS_OF, sign.getIri());
        entities.add(representationBySign);
        return entities;
    }

    public static void writeEntitiesToDatabase(
    ) {
        List<Thing> entities = createEntities("Test data");

        MagmaCoreJenaDatabase tdb = new MagmaCoreJenaDatabase("tdb");
        tdb.begin();
        entities.forEach(tdb::create);
        tdb.commit();
    }
}
