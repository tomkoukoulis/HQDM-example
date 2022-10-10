package com.tomkoukoulis.hqdmexample;


import org.junit.BeforeClass;
import org.junit.Test;
import uk.gov.gchq.hqdm.iri.HQDM;
import uk.gov.gchq.hqdm.iri.IRI;
import uk.gov.gchq.hqdm.iri.RDFS;
import uk.gov.gchq.hqdm.model.Thing;
import uk.gov.gchq.hqdm.model.impl.PossibleWorldImpl;
import uk.gov.gchq.hqdm.model.impl.SignImpl;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;


public class SignHqdmModelExampleTest {

    private static final String ENTITY_CLASS_NAME = "http://www.semanticweb.org/magma-core/ontologies/universe/class_name";
    private static Thing possibleWorld;
    private static Thing recognisingLanguageCommunityRole;
    private static Thing recognisingLanguageCommunity;
    private static Thing kindOfSign;
    private static Thing pattern;
    private static Thing description;
    private static Thing signAndRecognisingLanguageCommunityKindOfAssociation;
    private static Thing temporalPartOfRecognisingLanguageCommunity;
    private static Thing sign;
    private static Thing representationBySign;

    @BeforeClass
    public static void createEntities() {
        List<Thing> entities = SignHqdmModelExample.createEntities("test data");
        assertEquals(10, entities.size());
        possibleWorld = entities.get(0);
        recognisingLanguageCommunityRole = entities.get(1);
        recognisingLanguageCommunity = entities.get(2);
        kindOfSign = entities.get(3);
        pattern = entities.get(4);
        description = entities.get(5);
        signAndRecognisingLanguageCommunityKindOfAssociation = entities.get(6);
        temporalPartOfRecognisingLanguageCommunity = entities.get(7);
        sign = entities.get(8);
        representationBySign = entities.get(9);
    }

    @Test
    public void possibleWorld() {
        assertEquals(PossibleWorldImpl.class, possibleWorld.getClass());
        assertEquals(3, possibleWorld.getPredicates().size());
        assertHasPredicate(ENTITY_CLASS_NAME, PossibleWorldImpl.class.getName(), possibleWorld);
        assertHasPredicate(HQDM.ENTITY_NAME.getIri(), "POSSIBLE_WORLD", possibleWorld);
        assertHasPredicate(RDFS.TYPE.getIri(), new IRI(HQDM.POSSIBLE_WORLD.getIri()), possibleWorld);
    }

    @Test
    public void sign() {
        assertEquals(SignImpl.class, sign.getClass());
        assertEquals(7, sign.getPredicates().size());
        assertHasPredicate(HQDM.PART_OF_POSSIBLE_WORLD.getIri(), possibleWorld.getIri(), sign);
        assertHasPredicate(HQDM.MEMBER_OF_KIND.getIri(), kindOfSign.getIri(), sign);
        assertHasPredicate(HQDM.MEMBER_OF_.getIri(), pattern.getIri(), sign);
        assertHasPredicate(HQDM.PARTICIPANT_IN.getIri(), representationBySign.getIri(), sign);
        assertHasPredicate(HQDM.ENTITY_NAME.getIri(), "test data", sign);
        assertHasPredicate(RDFS.TYPE.getIri(), new IRI(HQDM.SIGN.getIri()), sign);
        assertHasPredicate(ENTITY_CLASS_NAME, SignImpl.class.getName(), sign);
    }

    private void assertHasPredicate(String predicate, String value, Thing thing) {
        assertTrue(thing.hasThisStringValue(new IRI(predicate), value));
    }

    private void assertHasPredicate(String predicate, IRI objectIri, Thing thing) {
        IRI predicateIri = new IRI(predicate);
        assertTrue(thing.hasValue(predicateIri));
        assertTrue(thing.hasThisValue(predicateIri, objectIri));
    }
}