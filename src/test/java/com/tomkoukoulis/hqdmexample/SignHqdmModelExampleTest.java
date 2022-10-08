package com.tomkoukoulis.hqdmexample;

import org.junit.Test;
import uk.gov.gchq.hqdm.model.Thing;
import uk.gov.gchq.hqdm.model.impl.SignImpl;

import java.util.List;

import static org.junit.Assert.*;

public class SignHqdmModelExampleTest {

    @Test
    public void createEntities() {
        List<Thing> entities = SignHqdmModelExample.createEntities("test data");

        Thing sign = entities.get(8);

        assertEquals(SignImpl.class, sign.getClass());
        assertEquals(7, sign.getPredicates().size());


//        Ask Tom for the body of the assertHasPredicate method.
//        Helper3.assertHasPredicate(
//                "http://www.semanticweb.org/hqdm#part_of_possible_world",
//                possibleWorld.getIri(), sign);
//        Helper3.assertHasPredicate(
//                "http://www.semanticweb.org/hqdm#member_of_kind",
//                kindOfSign.getIri(), sign);
//        Helper3.assertHasPredicate(
//                "http://www.semanticweb.org/hqdm#member_of_",
//                pattern.getIri(), sign);
//        Helper3.assertHasPredicate(
//                "http://www.semanticweb.org/hqdm#participant_in",
//                rbs.getIri(), sign);
//        Helper3.assertHasPredicate(
//                "http://www.semanticweb.org/hqdm#data_EntityName",
//                signValue, sign);
//        Helper3.assertHasPredicate(
//                "http://www.w3.org/1999/02/22-rdf-syntax-ns#type",
//                new IRI("http://www.semanticweb.org/hqdm#sign"), sign);
//        Helper3.assertHasPredicate(
//                "http://www.semanticweb.org/hqdm#class_name",
//                "uk.gov.gchq.hqdm.model.impl.SignImpl", sign);
    }
}
