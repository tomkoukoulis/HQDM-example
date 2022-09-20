package com.tomkoukoulis.hqdmexample;

import uk.gov.gchq.hqdm.model.Thing;

import java.util.List;

/**
 * @author: Bahattin Kaya
 * @since: 20.09.2022
 */
public class HqdmExecutor {

    public static void main(String[] args) {
        System.out.println("SignHqdmModelExample is starting");
        List<Thing> entities = SignHqdmModelExample.createEntities("test data");
        System.out.println("entities size: " + entities.size());
        System.out.println("SignHqdmModelExample is ended");
    }
}
