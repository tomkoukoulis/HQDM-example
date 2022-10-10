package com.tomkoukoulis.table3;

import org.apache.jena.query.Dataset;
import org.apache.jena.query.DatasetFactory;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.Resource;
import uk.gov.gchq.hqdm.iri.HQDM;
import uk.gov.gchq.hqdm.iri.IRI;
import uk.gov.gchq.hqdm.iri.IriBase;
import uk.gov.gchq.hqdm.model.*;
import uk.gov.gchq.hqdm.model.impl.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static uk.gov.gchq.magmacore.util.DataObjectUtils.*;

/**
 *  V0.1
 */
public final class Table3Objects {

    private Table3Objects() {}

     /**
     * Creates and populates a Jena dataset with the example data objects.
     *
     * @return The populated Jena dataset.
     */
    public static Dataset buildDataset() {
        final Model model = ModelFactory.createDefaultModel();

        createDataObjects().forEach(object -> {
            final Resource resource = model.createResource(object.getIri().toString());
            object.getPredicates()
                .forEach((iri, predicates) -> predicates
                    .forEach(predicate -> resource
                        .addProperty(
                            model.createProperty(iri.toString()),
                            predicate.toString())));
        });
        return DatasetFactory.create(model);
    }

    /**
     *
     * @return An ArrayList of <Thing>
     */
    public static List<Thing> createDataObjects() {
        final List<Thing> things = new ArrayList<>();

        // The main state: This is a mandatory component of all datasets if we are to stick to the
        // commitments in HQDM. This is the least-strict treatment, the creation of a single
        // possible world.  We will leave beginning and ending empty but this is a shortcut. For an actual
        // table data import the approach could be to generate a possibleWorld at time of import using a 
        // validated date of the earliest known source of the Table (e.g. original online report).
        // We will need a possible world for some RDL data so this is why it is created here.
        final PossibleWorld possibleWorld = new PossibleWorldImpl(new IRI(REF_BASE, uid()));
        possibleWorld.addStringValue(HQDM.ENTITY_NAME, "Table003_RefDataPossibleWorld1");
        things.add(possibleWorld);

        // RDL CLASSES - Can be created, stored and queried separately.

        final ClassOfPointInTime classOfPointInTimeAsXmlDateTimeDatatype =
                new ClassOfPointInTimeImpl.Builder(new IRI(REF_BASE, uid()))
                        .build();
        classOfPointInTimeAsXmlDateTimeDatatype.addStringValue(HQDM.ENTITY_NAME, "CLASS_OF_EVENT_AS_XML_DATETIME_DATATYPE");
        things.add(classOfPointInTimeAsXmlDateTimeDatatype);

        // Viewable is a class to assign other data things to, to indicate that they are likely to
        // be of direct interest to a system user.  This can include RDL classes that a user may need to interact with
        // e.g. in a drop-down list.
        final uk.gov.gchq.hqdm.model.Class viewable =
                new uk.gov.gchq.hqdm.model.impl.ClassImpl.Builder(new IRI(REF_BASE, uid()))
                        .build();
        viewable.addStringValue(HQDM.ENTITY_NAME, "VIEWABLE");
        things.add(viewable);

        // A sub-set of the Viewable class.  This is intended for states (s-t things)
        final uk.gov.gchq.hqdm.model.Class viewableObject =
                new uk.gov.gchq.hqdm.model.impl.ClassImpl.Builder(new IRI(REF_BASE, uid()))
                        .has_Superclass(viewable)
                        .build();
        viewableObject.addStringValue(HQDM.ENTITY_NAME, "VIEWABLE_OBJECT");
        things.add(viewableObject);

        // A sub-set of the Viewable Class for viewable classes/kinds of Associations.
        final uk.gov.gchq.hqdm.model.Class viewableClassOfActivityOrAssociation =
                new uk.gov.gchq.hqdm.model.impl.ClassImpl.Builder(new IRI(REF_BASE, uid()))
                        .has_Superclass(viewableObject)
                        .build();
        viewableClassOfActivityOrAssociation.addStringValue(HQDM.ENTITY_NAME, "VIEWABLE_ACTIVITY_OR_ASSOCIATION");
        things.add(viewableClassOfActivityOrAssociation);

        //// THIS ISN'T STRICTLY NEEDED FOR TABLE003 BUT IS INCLUDED TO SHOW THE OBJECT PATTERN
        // An system is composed of components so this is the class of components that a whole-life
        // person can have.
        final KindOfBiologicalSystemComponent kindOfBiologicalSystemHumanComponent =
                new KindOfBiologicalSystemComponentImpl.Builder(new IRI(REF_BASE, uid()))
                        .build();
        kindOfBiologicalSystemHumanComponent.addStringValue(HQDM.ENTITY_NAME, "KIND_OF_BIOLOGICAL_SYSTEM_HUMAN_COMPONENT");
        things.add(kindOfBiologicalSystemHumanComponent);

        // The class of role that every member of class of person plays.
        final Role personRole = new RoleImpl.Builder(new IRI(REF_BASE, uid()))
                .build();
        personRole.addStringValue(HQDM.ENTITY_NAME, "NATURAL_MEMBER_OF_SOCIETY_ROLE");
        things.add(personRole);

        // A class of whole-life person (re-)created as Reference Data.
        final KindOfPerson kindOfPerson = new KindOfPersonImpl.Builder(new IRI(REF_BASE, uid()))
                .member__Of(viewable)
                .has_Component_By_Class_M(kindOfBiologicalSystemHumanComponent)
                .build();
        kindOfPerson.addStringValue(HQDM.ENTITY_NAME, "KIND_OF_PERSON");
        things.add(kindOfPerson);

        // A class of temporal part (state) of a (whole-life) person.
        final ClassOfStateOfPerson classOfStateOfPerson = new ClassOfStateOfPersonImpl.Builder(new IRI(REF_BASE, uid()))
                .member__Of(viewable)
                .build();
        classOfStateOfPerson.addStringValue(HQDM.ENTITY_NAME, "CLASS_OF_STATE_OF_PERSON");
        things.add(classOfStateOfPerson);

        /////////////// Model for Documents with Table(s) /////////
        final Role documentRole = new RoleImpl.Builder(new IRI(REF_BASE, uid()))
                .build();
        documentRole.addStringValue(HQDM.ENTITY_NAME, "DOCUMENT_ROLE");
        things.add(documentRole);

        final Role tableInDocumentRole = new RoleImpl.Builder(new IRI(REF_BASE, uid()))
                .build();
        tableInDocumentRole.addStringValue(HQDM.ENTITY_NAME, "TABLE_IN_DOCUMENT_ROLE");
        things.add(tableInDocumentRole);

        // The document (whether file, printed or hand-written) is a physical thing with a function.
        // It is largely composed of signs (a page, for example, isn't a sign but signs are typically printed on it)
        final KindOfOrdinaryFunctionalObject kindOfDocument =
                new KindOfOrdinaryFunctionalObjectImpl.Builder(new IRI(REF_BASE, uid()))
                        .member__Of(viewable)
                        .intended_Role_By_Class_M(documentRole)
                        .build();
        kindOfDocument.addStringValue(HQDM.ENTITY_NAME, "KIND_OF_DOCUMENT_AS_ORDINARY_FUNCTIONAL_OBJECT");
        things.add(kindOfDocument);

        // The table, as part of a document, is a physical thing with a function.
        // It is composed of signs
        final KindOfOrdinaryFunctionalObject kindOfTableInDocument =
                new KindOfOrdinaryFunctionalObjectImpl.Builder(new IRI(REF_BASE, uid()))
                        .member__Of(viewable)
                        .intended_Role_By_Class_M(tableInDocumentRole)
                        .part__Of_By_Class(kindOfDocument)
                        .build();
        kindOfTableInDocument.addStringValue(HQDM.ENTITY_NAME, "KIND_OF_TABLE_IN_DOCUMENT_AS_ORDINARY_FUNCTIONAL_OBJECT");
        things.add(kindOfTableInDocument);

        // A class of whole-life system that is an Organization.  This is the most general case of organization
        // it can include companies, clubs, friendship groups, social media groups, organised crime gangs, etc.
        // Only if you know that an organization is a member of one of these sub-types (specializations) should
        // they be used.
        // As any organization is both intentional and formed by some sort of agreement, it is also a system.  As 
        // HQDM only allows systems to exist if they have components (this is part of what a system is), we need
        // to create a minimum of one class that represents a class of allowed components. 
        final KindOfOrganizationComponent kindOfOrganizationComponent =
                new KindOfOrganizationComponentImpl.Builder(new IRI(REF_BASE, uid()))
                        .build();
        kindOfOrganizationComponent.addStringValue(HQDM.ENTITY_NAME, "KIND_OF_ORGANIZATION_COMPONENT");
        things.add(kindOfOrganizationComponent);

        // A class of whole-life system that is an organisation.  
        final KindOfOrganization kindOfOrganization =
                new KindOfOrganizationImpl.Builder(new IRI(REF_BASE, uid()))
                        .has_Component_By_Class_M(kindOfOrganizationComponent)
                        .member__Of(viewable)
                        .build();
        kindOfOrganization.addStringValue(HQDM.ENTITY_NAME, "KIND_OF_ORGANIZATION");
        things.add(kindOfOrganization);

        final ClassOfStateOfOrganization classOfStateOfOrganization =
                new ClassOfStateOfOrganizationImpl.Builder(new IRI(REF_BASE, uid()))
                        .member__Of(viewable)
                        .build();
        classOfStateOfOrganization.addStringValue(HQDM.ENTITY_NAME, "CLASS_OF_STATE_OF_ORGANIZATION");
        things.add(classOfStateOfOrganization);

        
        // A class of whole-life system that is an IPv4 Network (this could be any kind of IPv4 network).
        final KindOfFunctionalSystem kindOfFunctionalSystemIPv4Network =
                new KindOfFunctionalSystemImpl(new IRI(REF_BASE, uid()));
        kindOfFunctionalSystemIPv4Network.addStringValue(HQDM.ENTITY_NAME, "KIND_OF_FUNCTIONAL_SYSTEM_IPv4_NETWORK");
        things.add(kindOfFunctionalSystemIPv4Network);

        // An IPv4 network consists of physical components that have IPv4 interfaces (that can be assigned 
        // IPv4 Addresses for periods of time).  There may be other components but we don't need to model them at
        // the moment.  
        final KindOfFunctionalSystemComponent kindOfFunctionalSystemIPv4NetworkComponent =
                new KindOfFunctionalSystemComponentImpl.Builder(new IRI(REF_BASE, uid()))
                        .build();
        kindOfFunctionalSystemIPv4NetworkComponent
                .addStringValue(HQDM.ENTITY_NAME, "KIND_OF_FUNCTIONAL_SYSTEM_IPv4_NETWORK_COMPONENT_HOST_WITH_IPv4_INTERFACE");
        things.add(kindOfFunctionalSystemIPv4NetworkComponent);

        // IPv4 Network Host Type(s)
        final Role ipv4NetworkHostRole = new RoleImpl.Builder(new IRI(REF_BASE, uid()))
                .build();
        ipv4NetworkHostRole.addStringValue(HQDM.ENTITY_NAME, "IPv4_NETWORK_HOST_ROLE");
        things.add(ipv4NetworkHostRole);

        final KindOfOrdinaryFunctionalObject kindOfFunctionalObjectIPv4NetworkHost = 
                new KindOfOrdinaryFunctionalObjectImpl.Builder(new IRI(REF_BASE, uid()))
                        .intended_Role_By_Class_M(ipv4NetworkHostRole)
                        .member__Of(viewable)
                        .build();
        kindOfFunctionalObjectIPv4NetworkHost.addStringValue(HQDM.ENTITY_NAME, "KIND_OF_IPv4_NETWORK_HOST");
        things.add(kindOfFunctionalObjectIPv4NetworkHost);

        final ClassOfStateOfFunctionalObject classOfStateOfFunctionalObjectIPv4NetworkHost =
                new ClassOfStateOfFunctionalObjectImpl.Builder(new IRI(REF_BASE, uid()))
                        .member__Of(viewable)
                        .build();
        classOfStateOfFunctionalObjectIPv4NetworkHost.addStringValue(HQDM.ENTITY_NAME, "CLASS_OF_STATE_OF_IPv4_NETWORK_HOST");
        things.add(classOfStateOfFunctionalObjectIPv4NetworkHost);

        // NUMBER SETS (ALMOST FORMAL)
        final ClassOfClass numberSets = new ClassOfClassImpl.Builder(new IRI(REF_BASE, uid()))
                .build();
        numberSets.addStringValue(HQDM.ENTITY_NAME, "NUMBER_SETS");
        things.add(numberSets);
        
        final ClassOfClass realNumbers = new ClassOfClassImpl.Builder(new IRI(REF_BASE, uid()))
                .has_Superclass(numberSets)
                .build();
        realNumbers.addStringValue(HQDM.ENTITY_NAME, "REAL_NUMBERS");
        things.add(realNumbers);

        final EnumeratedClass ordinalNumbers  = new EnumeratedClassImpl.Builder(new IRI(REF_BASE, uid()))
                .has_Superclass(numberSets)
                .build();
        ordinalNumbers.addStringValue(HQDM.ENTITY_NAME, "ORDINAL_NUMBERS");
        things.add(ordinalNumbers);

        final uk.gov.gchq.hqdm.model.Class ordinalOne =
                new uk.gov.gchq.hqdm.model.impl.ClassImpl.Builder(new IRI(REF_BASE, uid()))
                        .has_Superclass(viewable)
                        .member__Of(ordinalNumbers)
                        .build();
        ordinalOne.addStringValue(HQDM.ENTITY_NAME, "ORDINAL_1");
        things.add(ordinalOne);

        final uk.gov.gchq.hqdm.model.Class ordinalTwo =
                new uk.gov.gchq.hqdm.model.impl.ClassImpl.Builder(new IRI(REF_BASE, uid()))
                        .has_Superclass(viewable)
                        .member__Of(ordinalNumbers)
                        .build();
        ordinalTwo.addStringValue(HQDM.ENTITY_NAME, "ORDINAL_2");
        things.add(ordinalTwo);

        final uk.gov.gchq.hqdm.model.Class ordinalThree =
                new uk.gov.gchq.hqdm.model.impl.ClassImpl.Builder(new IRI(REF_BASE, uid()))
                        .has_Superclass(viewable)
                        .member__Of(ordinalNumbers)
                        .build();
        ordinalThree.addStringValue(HQDM.ENTITY_NAME, "ORDINAL_3");
        things.add(ordinalThree);

        final uk.gov.gchq.hqdm.model.Class ordinalFour =
                new uk.gov.gchq.hqdm.model.impl.ClassImpl.Builder(new IRI(REF_BASE, uid()))
                        .has_Superclass(viewable)
                        .member__Of(ordinalNumbers)
                        .build();
        ordinalFour.addStringValue(HQDM.ENTITY_NAME, "ORDINAL_4");
        things.add(ordinalFour);

        final ClassOfSign utf8String = new ClassOfSignImpl.Builder(new IRI(REF_BASE, uid()))
                .build();
        utf8String.addStringValue(HQDM.ENTITY_NAME, "CLASS_OF_SIGN_FOR_ALL_SIGNS_BASED_ON_UTF-8_CHARACTER_STRINGS");
        things.add(utf8String);

        final ClassOfSign asciiString = new ClassOfSignImpl.Builder(new IRI(REF_BASE, uid()))
                .has_Superclass(utf8String)
                .build();
        asciiString.addStringValue(HQDM.ENTITY_NAME, "CLASS_OF_SIGN_FOR_ALL_SIGNS_BASED_ON_ASCII_CHARACTER_STRINGS");
        things.add(asciiString);

        final ClassOfSign asciiString1to3NumberChars = new ClassOfSignImpl.Builder(new IRI(REF_BASE, uid()))
                .has_Superclass(utf8String)
                .build();
        asciiString1to3NumberChars.addStringValue(HQDM.ENTITY_NAME, 
                "CLASS_OF_SIGN_FOR_ALL_SIGNS_BASED_ON_ASCII_CHARACTER_STRINGS_THAT_ARE_1-3_NUMBER_CHARACTERS_LONG");
        things.add(asciiString1to3NumberChars);

        
        //////////////////////////// IP Address Representation By Sign Classes ///////////////////////////////
        final ClassOfSign networkAddressClassOfSign = new ClassOfSignImpl.Builder(new IRI(REF_BASE, uid()))
                .build();
        networkAddressClassOfSign.addStringValue(HQDM.ENTITY_NAME, "NETWORK_ADDRESS_CLASS_OF_SIGN");
        things.add(networkAddressClassOfSign);

        final Role ipv4NetworkAddressCommunityRole = new RoleImpl.Builder(new IRI(REF_BASE, uid()))
                .build();
        ipv4NetworkAddressCommunityRole.addStringValue(HQDM.ENTITY_NAME, "IPv4_NETWORK_ADDRESS_COMMUNITY_ROLE");
        things.add(ipv4NetworkAddressCommunityRole);

        final Event rfc791Beginning = eventWithClassMembership(
                "1981-09-01T00:00:00",
                possibleWorld,
                REF_BASE,
                classOfPointInTimeAsXmlDateTimeDatatype
        );
        things.add(rfc791Beginning);

        final RecognizingLanguageCommunity rfc791RecognizingLanguageCommunity = 
                new RecognizingLanguageCommunityImpl.Builder(new IRI(REF_BASE, uid()))
                .part_Of_Possible_World_M(possibleWorld)
                .beginning(rfc791Beginning) // These events are the bounding events for the organization that (properly) recognizes Ipv4 addresses
                .member_Of_Kind_M(ipv4NetworkAddressCommunityRole)
                .build();
        rfc791RecognizingLanguageCommunity.addStringValue(HQDM.ENTITY_NAME, "RFC791_RECOGNIZING_LANGUAGE_COMMUNITY");
        things.add(rfc791RecognizingLanguageCommunity);

        final Pattern ipv4Part1Pattern = new PatternImpl.Builder(new IRI(REF_BASE, uid()))
                .member__Of(ordinalOne)
                .consists__Of_By_Class(asciiString1to3NumberChars)
                .build();
        ipv4Part1Pattern.addStringValue(HQDM.ENTITY_NAME, "IPv4_ADDRESS_FIRST_OCTET");

        final Pattern ipv4Part2Pattern = new PatternImpl.Builder(new IRI(REF_BASE, uid()))
                .member__Of(ordinalTwo)
                .consists__Of_By_Class(asciiString1to3NumberChars)
                .build();
        ipv4Part2Pattern.addStringValue(HQDM.ENTITY_NAME, "IPv4_ADDRESS_SECOND_OCTET");

        final Pattern ipv4Part3Pattern = new PatternImpl.Builder(new IRI(REF_BASE, uid()))
                .member__Of(ordinalThree)
                .consists__Of_By_Class(asciiString1to3NumberChars)  
                .build();
        ipv4Part3Pattern.addStringValue(HQDM.ENTITY_NAME, "IPv4_ADDRESS_THIRD_OCTET");

        final Pattern ipv4Part4Pattern = new PatternImpl.Builder(new IRI(REF_BASE, uid()))
                .member__Of(ordinalFour)
                .consists__Of_By_Class(asciiString1to3NumberChars)  
                .build();
        ipv4Part4Pattern.addStringValue(HQDM.ENTITY_NAME, "IPv4_ADDRESS_FOURTH_OCTET");

        // This pattern is the overall one that specifies a IPv4 Address without CIDR notation
        final Pattern ipv4FullAddressOnlyPattern1 = new PatternImpl.Builder(new IRI(REF_BASE, uid()))
                .part__Of_By_Class(ipv4Part1Pattern)
                .part__Of_By_Class(ipv4Part2Pattern)
                .part__Of_By_Class(ipv4Part3Pattern)
                .part__Of_By_Class(ipv4Part4Pattern)
                .build();
        ipv4FullAddressOnlyPattern1.addStringValue(HQDM.ENTITY_NAME, "FULL_IPv4_ADDRESS_IN_DOT-DECIMAL_NOTATION_WITHOUT_CIDR_PART");
        things.add(ipv4FullAddressOnlyPattern1);

        ipv4Part1Pattern.addValue(HQDM.CONSISTS__OF_BY_CLASS, ipv4FullAddressOnlyPattern1.getIri());
        things.add(ipv4Part1Pattern);
        ipv4Part2Pattern.addValue(HQDM.CONSISTS__OF_BY_CLASS, ipv4FullAddressOnlyPattern1.getIri());
        things.add(ipv4Part2Pattern);
        ipv4Part3Pattern.addValue(HQDM.CONSISTS__OF_BY_CLASS, ipv4FullAddressOnlyPattern1.getIri());
        things.add(ipv4Part3Pattern);
        ipv4Part4Pattern.addValue(HQDM.CONSISTS__OF_BY_CLASS, ipv4FullAddressOnlyPattern1.getIri());
        things.add(ipv4Part4Pattern);
                 
        final Identification ipv4IdentificationOfNetworkHost = new IdentificationImpl.Builder(new IRI(REF_BASE, uid()))
                .represented_M(classOfStateOfFunctionalObjectIPv4NetworkHost)
                .consists_Of_In_Members_M(rfc791RecognizingLanguageCommunity)
                .consists_Of_By_Class_M(ipv4FullAddressOnlyPattern1)
                .build();
        ipv4IdentificationOfNetworkHost.addStringValue(HQDM.ENTITY_NAME, "IPv4_IDENTIFICATION_OF_A_NETWORK_HOST");
        things.add(ipv4IdentificationOfNetworkHost);

        //////// 'MALWARE' TYPE ASSOCIATION ///////

        // Malware
        final Role softwareRole = new RoleImpl.Builder(new IRI(REF_BASE, uid()))
                .build();
        softwareRole.addStringValue(HQDM.ENTITY_NAME, "SOFTWARE_ROLE");
        things.add(softwareRole);

        final KindOfOrdinaryFunctionalObject kindOfFunctionalObjectSoftware = 
                new KindOfOrdinaryFunctionalObjectImpl.Builder(new IRI(REF_BASE, uid()))
                        .intended_Role_By_Class_M(softwareRole)
                        .member__Of(viewable)
                        .build();
        kindOfFunctionalObjectSoftware.addStringValue(HQDM.ENTITY_NAME, "KIND_OF_FUNCTIONAL_OBJECT_SOFTWARE");
        things.add(kindOfFunctionalObjectSoftware);

        final ClassOfStateOfFunctionalObject classOfStateOfFunctionalObjectSoftware =
                new ClassOfStateOfFunctionalObjectImpl.Builder(new IRI(REF_BASE, uid()))
                        .member__Of(viewable)
                        .build();
        classOfStateOfFunctionalObjectSoftware.addStringValue(HQDM.ENTITY_NAME, "CLASS_OF_STATE_OF_FUNCTIONAL_OBJECT_SOFTWARE");
        things.add(classOfStateOfFunctionalObjectSoftware);

        final Role malwareRole = new RoleImpl.Builder(new IRI(REF_BASE, uid()))
                .has_Superclass(softwareRole)
                .build();
        malwareRole.addStringValue(HQDM.ENTITY_NAME, "SOFTWARE_AS_MALWARE_ROLE");
        things.add(malwareRole);

        final KindOfOrdinaryFunctionalObject kindOfFunctionalObjectMalware =
                new KindOfOrdinaryFunctionalObjectImpl.Builder(new IRI(REF_BASE, uid()))
                        .has_Superclass(kindOfFunctionalObjectSoftware)
                        .intended_Role_By_Class_M(malwareRole)
                        .member__Of(viewable)
                        .build();
        kindOfFunctionalObjectMalware.addStringValue(HQDM.ENTITY_NAME, "KIND_OF_FUNCTIONAL_OBJECT_MALWARE");
        things.add(kindOfFunctionalObjectMalware);

        final ClassOfStateOfFunctionalObject classOfStateOfFunctionalObjectMalware =
                new ClassOfStateOfFunctionalObjectImpl.Builder(new IRI(REF_BASE, uid()))
                        .has_Superclass(classOfStateOfFunctionalObjectSoftware)
                        .member__Of(viewable)
                        .build();
        classOfStateOfFunctionalObjectMalware.addStringValue(HQDM.ENTITY_NAME, "CLASS_OF_STATE_OF_FUNCTIONAL_OBJECT_MALWARE");
        things.add(classOfStateOfFunctionalObjectMalware);


        final Role indicatorOfCompromiseSignRole = new RoleImpl.Builder(new IRI(REF_BASE, uid())).build();
        indicatorOfCompromiseSignRole.addStringValue(HQDM.ENTITY_NAME, "INDICATOR_OF_COMPROMISE_SIGN_ROLE");
        things.add(indicatorOfCompromiseSignRole);

        final Role stateOfFunctionalObjectCompromisingMalwareRole = new RoleImpl.Builder(new IRI(REF_BASE, uid()))
                .build();
        stateOfFunctionalObjectCompromisingMalwareRole.addStringValue(HQDM.ENTITY_NAME, "POSSIBLE_COMPROMISING_MALWARE_ROLE");
        things.add(stateOfFunctionalObjectCompromisingMalwareRole);

        final KindOfAssociation possibleIndicatorOfCompromiseKindOfAssociation =
                new KindOfAssociationImpl.Builder(new IRI(REF_BASE, uid()))
                        .member__Of(viewableClassOfActivityOrAssociation)
                        .consists_Of_By_Class(stateOfFunctionalObjectCompromisingMalwareRole)
                        .consists_Of_By_Class(indicatorOfCompromiseSignRole)
                        .build();
        possibleIndicatorOfCompromiseKindOfAssociation.addStringValue(HQDM.ENTITY_NAME,
                "POSSIBLE_INDICATOR_OF_COMPROMISE_KIND_OF_ASSOCIATION");
        things.add(possibleIndicatorOfCompromiseKindOfAssociation);

        //////////////////////////// Malware Family Signs Representation Classes ///////////////////////////////
        final ClassOfSign signRepresentingMalwareFamilyNameClassOfSign = new ClassOfSignImpl.Builder(new IRI(REF_BASE, uid()))
                .build();
        signRepresentingMalwareFamilyNameClassOfSign.addStringValue(HQDM.ENTITY_NAME, "CLASS_OF_SIGN_REPRESENTING_MALWARE_FAMILY");
        things.add(signRepresentingMalwareFamilyNameClassOfSign);

        final Role malwareInvestigationCommunityRole = new RoleImpl.Builder(new IRI(REF_BASE, uid()))
                .build();
        malwareInvestigationCommunityRole.addStringValue(HQDM.ENTITY_NAME, "MALWARE_INVESTIGATION_COMMUNITY_ROLE");
        things.add(malwareInvestigationCommunityRole);

        // I have chosen this time almost arbitrarily but it corresponds to the approx time that the Farooq Alvi brothers developed the 'first' PC malware
        final Event malwareCommunityEvent = eventWithClassMembership(
                "1986-12-31T00:00:00",
                possibleWorld,
                REF_BASE,
                classOfPointInTimeAsXmlDateTimeDatatype
        );
        things.add(malwareCommunityEvent);

        final RecognizingLanguageCommunity malwareInvestigationRecognizingLanguageCommunity = 
                new RecognizingLanguageCommunityImpl.Builder(new IRI(USER_BASE, uid()))
                        .member_Of_Kind_M(malwareInvestigationCommunityRole)
                        .part_Of_Possible_World_M(possibleWorld)
                        .beginning(malwareCommunityEvent) // These events are the bounding events for the association that this community belongs to
                        .build();
        malwareInvestigationRecognizingLanguageCommunity.addStringValue(HQDM.ENTITY_NAME, "MALWARE_INVESTIGATION_RECOGNIZING_LANGUAGE_COMMUNITY");
        things.add(malwareInvestigationRecognizingLanguageCommunity);


        // Organisation behind Malware
        final Event groupStart = eventWithClassMembership(
                "2019-07-09T12:00:00",
                possibleWorld,
                USER_BASE,
                classOfPointInTimeAsXmlDateTimeDatatype
        );
        things.add(groupStart);  // Source Mitre Website

        final Organization organizationResponsibleForMalware = new OrganizationImpl.Builder(new IRI(USER_BASE, uid()))
                .member_Of_Kind(kindOfOrganization)
                .part_Of_Possible_World_M(possibleWorld)
                .member__Of(viewableObject)
                .beginning(groupStart)
                .build();
        organizationResponsibleForMalware.addStringValue(HQDM.ENTITY_NAME, "Organization_with_an_informal_name_UNC215");
        things.add(organizationResponsibleForMalware);

        // Placeholder to indicate how to create states of this group... if there is evidence supporting it.  The table003 itself doesn't do that.
        /*final StateOfOrganization organizationResponsibleForMalwares1 = new StateOfOrganizationImpl.Builder(new IRI(USER_BASE, uid()))
                .member_Of(classOfStateOfOrganization)
                .part_Of_Possible_World_M(possibleWorld)
                .temporal_Part_Of(organizationResponsibleForMalware)
                .beginning(groupStart)
                .ending(e3)
                .build();
        things.add(organizationResponsibleForMalwares1);

        final Role organisationResponsibleForMalwareRole = new RoleImpl.Builder(new IRI(REF_BASE, uid()))
                .build();
        organisationResponsibleForMalwareRole.addStringValue(HQDM.ENTITY_NAME, "ORGANIZATION_RESPONSIBLE_FOR_MALWARE_ROLE");
        things.add(organisationResponsibleForMalwareRole);

        final Participant organizationResponsibleForMalwares1p1 = new ParticipantImpl.Builder(new IRI(USER_BASE, uid()))
                .member_Of_Kind_M(organisationResponsibleForMalwareRole)
                .part_Of_Possible_World_M(possibleWorld)
                .temporal__Part_Of(organizationResponsibleForMalware)
                .beginning(groupStart)
                .ending(e3)
                .build();
        organizationResponsibleForMalwares1p1.addStringValue(HQDM.ENTITY_NAME, "State_of_this_malware_organization_participating_in_association_with_malware");
        // Don't add to things until Activity created */

        // Malware
        final OrdinaryFunctionalObject functionalObjectPossibleMalware = 
                new OrdinaryFunctionalObjectImpl.Builder(new IRI(REF_BASE, uid()))
                        .member__Of(viewableObject)
                        .member_Of_Kind(kindOfFunctionalObjectMalware)
                        .part_Of_Possible_World_M(possibleWorld)
                        .intended_Role_M(malwareRole)
                        .beginning(groupStart) // This is an analysis short-cut!
                        .build();
        functionalObjectPossibleMalware.addStringValue(HQDM.ENTITY_NAME, "InformalName_Possible_Malware_Related_To_" + "Hyperbro");
        things.add(functionalObjectPossibleMalware);
        
        //////////////////////////////// SIGNS IN THE TABLE ////////////////////////////////
        /// First create the classes for the signs that represent the terms
        final Role stixAgreedSignsCommunityRole = new RoleImpl.Builder(new IRI(REF_BASE, uid()))
                .build();
        stixAgreedSignsCommunityRole.addStringValue(HQDM.ENTITY_NAME, "STIX_AGREED_SIGNS_COMMUNITY_ROLE");
        things.add(stixAgreedSignsCommunityRole);

        // Taken as the release date of the STIX V1.2 specifications (a bit arbitrary, but not too far out!!)
        final Event stixFormationEvent = eventWithClassMembership(
                "2015-05-15T9:00:00",
                possibleWorld,
                REF_BASE,
                classOfPointInTimeAsXmlDateTimeDatatype
        );
        things.add(stixFormationEvent);

        final RecognizingLanguageCommunity stixCommunity =
                new RecognizingLanguageCommunityImpl.Builder(new IRI(REF_BASE, uid()))
                        .part_Of_Possible_World_M(possibleWorld)
                        .member_Of_Kind_M(stixAgreedSignsCommunityRole)
                        .beginning(stixFormationEvent) // These events are the bounding events for the formation of the community
                        .build();
        stixCommunity.addStringValue(HQDM.ENTITY_NAME, "STIX_RECOGNIZING_LANGUAGE_COMMUNITY");
        things.add(stixCommunity);

        final Pattern stixInformalIOCTypePattern = new PatternImpl.Builder(new IRI(REF_BASE, uid()))
                .build();
        stixInformalIOCTypePattern.addStringValue(HQDM.ENTITY_NAME, "STIX_INFORMAL_IOC_TYPE_PATTERN");
        things.add(stixInformalIOCTypePattern);

        final EnumeratedClass stixIOCAllowedTypes = new EnumeratedClassImpl.Builder(new IRI(REF_BASE, uid()))
                .build();
        stixIOCAllowedTypes.addStringValue(HQDM.ENTITY_NAME, "ENUMERATED_SET_OF_ALLOWED_SIGNS_FOR_STIX_IOC_TYPES");
        things.add(stixIOCAllowedTypes);

        final EnumeratedClass stixIpAddressIOCAllowedTypes = new EnumeratedClassImpl.Builder(new IRI(REF_BASE, uid()))
                .has_Superclass(stixIOCAllowedTypes)
                .build();
        stixIpAddressIOCAllowedTypes.addStringValue(HQDM.ENTITY_NAME, "ENUMERATED_SET_OF_ALLOWED_SIGNS_FOR_STIX_IP_ADDRESS_IOC_TYPES");
        things.add(stixIpAddressIOCAllowedTypes);

        final ClassOfSign stixClassOfSignsForAllowedIpAddressIOCTypes = new ClassOfSignImpl.Builder(new IRI(REF_BASE, uid()))
                .member__Of(stixIpAddressIOCAllowedTypes)
                .build();
        stixClassOfSignsForAllowedIpAddressIOCTypes.addStringValue(HQDM.ENTITY_NAME, "ENUMERATED_SET_OF_ALLOWED_SIGNS_FOR_STIX_IP_ADDRESS_IOC_TYPES_INCLUDING_THE_STRING_'IP'");
        things.add(stixClassOfSignsForAllowedIpAddressIOCTypes);

        final Pattern stixInformalIpIOCTypePattern = new PatternImpl.Builder(new IRI(REF_BASE, uid()))
                .consists__Of_By_Class(stixClassOfSignsForAllowedIpAddressIOCTypes)
                .build();
        stixInformalIpIOCTypePattern.addStringValue(HQDM.ENTITY_NAME, "STIX_INFORMAL_IP_ADDRESS_IOC_TYPE_PATTERN");
        things.add(stixInformalIpIOCTypePattern);

        final Pattern stixInformalIOCDescriptionPattern = new PatternImpl.Builder(new IRI(REF_BASE, uid()))
                .member__Of(asciiString)    // Shortcut - should use consists_of_by_class and generate a class_of_sign that represents the set of allowable ascii strings
                .build();
        stixInformalIOCDescriptionPattern.addStringValue(HQDM.ENTITY_NAME, "STIX_INFORMAL_IOC_DESCRIPTION_PATTERN");
        things.add(stixInformalIOCDescriptionPattern);

        final Description stixIPAddressHostIOCDescription = new DescriptionImpl.Builder(new IRI(REF_BASE, uid()))
                .represented_M(kindOfFunctionalObjectIPv4NetworkHost)
                .consists_Of_In_Members_M(stixCommunity)
                .consists_Of_By_Class_M(stixInformalIOCDescriptionPattern)
                .build();
        stixIPAddressHostIOCDescription.addStringValue(HQDM.ENTITY_NAME, "STIX_INFORMAL_IPHOST_IOC_DESCRIPTION");
        things.add(stixIPAddressHostIOCDescription);

        final Identification stixIpIOCTypeIdentification = new IdentificationImpl.Builder(new IRI(REF_BASE, uid()))
                .represented_M(kindOfFunctionalObjectIPv4NetworkHost)
                .consists_Of_In_Members_M(stixCommunity)
                .consists_Of_By_Class_M(stixInformalIpIOCTypePattern)
                .build();
        stixIpIOCTypeIdentification.addStringValue(HQDM.ENTITY_NAME, "STIX_INFORMAL_IP_ADDRESS_IOC_TYPE_IDENTIFICATION");
        things.add(stixIpIOCTypeIdentification);

        final Role stixInformalIOCTypeRole = new RoleImpl.Builder(new IRI(REF_BASE, uid()))
                .build();
        stixInformalIOCTypeRole.addStringValue(HQDM.ENTITY_NAME, "STIX_INFORMAL_IOC_TYPE_ROLE");
        things.add(stixInformalIOCTypeRole);

        final Role stixInformalIOCRole = new RoleImpl.Builder(new IRI(REF_BASE, uid()))
                .build();
        stixInformalIOCRole.addStringValue(HQDM.ENTITY_NAME, "STIX_INFORMAL_IOC_ROLE");
        things.add(stixInformalIOCRole);

        final Role stixInformalIOCDescriptionRole = new RoleImpl.Builder(new IRI(REF_BASE, uid()))
                .build();
        stixInformalIOCDescriptionRole.addStringValue(HQDM.ENTITY_NAME, "STIX_INFORMAL_IOC_DESCRIPTION_ROLE");
        things.add(stixInformalIOCDescriptionRole);

        final Role dataFromTableRole = new RoleImpl.Builder(new IRI(REF_BASE, uid()))
                .build();
        dataFromTableRole.addStringValue(HQDM.ENTITY_NAME, "DATA_EXTRACTED_FROM_TABLE_ROLE");
        things.add(dataFromTableRole);

        // These next three classes are examples of what we have to create to get round not being able to flow multiple
        // inheritance down the HQDM model as it is extended
        final KindOfAssociation stixIOCTypeAndIOCSignKindOfAssociation =
                new KindOfAssociationImpl.Builder(new IRI(REF_BASE, uid()))
                        .member__Of(viewableClassOfActivityOrAssociation)
                        .consists_Of_By_Class(stixInformalIOCTypeRole)
                        .consists_Of_By_Class(stixInformalIOCRole)
                        .build();
        stixIOCTypeAndIOCSignKindOfAssociation.addStringValue(HQDM.ENTITY_NAME,
                "STIX_IOC_TYPE_AND_IOC_SIGN_KIND_OF_ASSOCIATION");
        things.add(stixIOCTypeAndIOCSignKindOfAssociation);

        final KindOfAssociation stixIpAddressIOCAndDescriptionSignKindOfAssociation =
                new KindOfAssociationImpl.Builder(new IRI(REF_BASE, uid()))
                        .member__Of(viewableClassOfActivityOrAssociation)
                        .consists_Of_By_Class(stixInformalIOCTypeRole)
                        .consists_Of_By_Class(stixInformalIOCRole)
                        .build();
        stixIOCTypeAndIOCSignKindOfAssociation.addStringValue(HQDM.ENTITY_NAME,
                "STIX_IP_ADDRESS_IOC_AND_DESCRIPTION_SIGN_KIND_OF_ASSOCIATION");
        things.add(stixIOCTypeAndIOCSignKindOfAssociation);

        final KindOfAssociation tableAndDataExtractedFromItKindOfAssociation =
                new KindOfAssociationImpl.Builder(new IRI(REF_BASE, uid()))
                        .member__Of(viewableClassOfActivityOrAssociation)
                        .consists_Of_By_Class(tableInDocumentRole)
                        .consists_Of_By_Class(dataFromTableRole)
                        .build();
        tableAndDataExtractedFromItKindOfAssociation.addStringValue(HQDM.ENTITY_NAME,
                "TABLE_AND_DATA_EXTRACTED_FROM_IT_KIND_OF_ASSOCIATION");
        things.add(tableAndDataExtractedFromItKindOfAssociation);


        int rowCount = 0;
        // Generate the source data from an input file... or whatever source you want!!  Hard coded for now.
        List<List<String>> tableRecordsList = new ArrayList<>();
        tableRecordsList.add(Arrays.asList("Type","Value","Description"));
        tableRecordsList.add(Arrays.asList("IP","85.204.74.143","HYPERBRO C2"));
        tableRecordsList.add(Arrays.asList("IP","103.79.78.48","HYPERBRO C2" ));
        tableRecordsList.add(Arrays.asList("IP","89.35.178.105","HYPERBRO C2"));

        // Create the table records (hard-coded with knowledge of the table)
        // Firstly, generate a beginning event at which the data in the table was deemed to be true.  Now, this is really important for analysis but can be a
        // trickier question than it initially may appear.  Websites can change.... and this has happened since you sent me the test tables(with no change
        // history on the website - original date Aug 10!!  It is a fabulous example of why stateful records are far better.
        final Event tableDataCorrectBeginning = eventWithClassMembership(
                "2021-08-10T00:00:00",
                possibleWorld,
                USER_BASE,
                classOfPointInTimeAsXmlDateTimeDatatype
        );
        things.add(tableDataCorrectBeginning);

        // CREATE DOCUMENT & TABLE IN IT.  Associate records with the Table
        final OrdinaryFunctionalObject table003Document = new OrdinaryFunctionalObjectImpl.Builder(new IRI(USER_BASE, uid()))
                .part_Of_Possible_World_M(possibleWorld)
                .member__Of(viewableObject)
                .member_Of_Kind(kindOfDocument)
                .intended_Role_M(documentRole)
                .beginning(tableDataCorrectBeginning) // This is an analysis short-cut! Perhaps the document existed before this time!?!
                .build();
        table003Document.addStringValue(HQDM.ENTITY_NAME, "The physical object that is Table003.pdf");
        things.add(table003Document);

        final OrdinaryFunctionalObject table003DocumentTable = new OrdinaryFunctionalObjectImpl.Builder(new IRI(USER_BASE, uid()))
                .part_Of_Possible_World_M(possibleWorld)
                .member__Of(viewableObject)
                .intended_Role_M(tableInDocumentRole)
                .member_Of_Kind(kindOfTableInDocument)
                .beginning(tableDataCorrectBeginning) // This is an analysis short-cut! Perhaps the document existed before this time!?!
                .part__Of(table003Document)
                .build();
        table003DocumentTable.addStringValue(HQDM.ENTITY_NAME, "The physical object that is the table in Table003.pdf");
        things.add(table003DocumentTable);


        // COLUMN1 data generation prior to parsing table.  This simulates data that is likely created in advance &/or should be de-duped on generation
        // Create the signs that represent the column 1 entried (this should be done by query but we are forcing the example here)
        final RecognizingLanguageCommunity stixCommunityStateIPType =
                new RecognizingLanguageCommunityImpl.Builder(new IRI(USER_BASE, uid()))
                    .part_Of_Possible_World_M(possibleWorld)
                    .member_Of_Kind_M(stixInformalIOCTypeRole)
                    .temporal__Part_Of(stixCommunity)
                    .beginning(tableDataCorrectBeginning)
                    .build();
        stixCommunityStateIPType.addStringValue(HQDM.ENTITY_NAME, "StateOfRLCForIPSignId_" + "IP");
        // Don't add to things until ASSOCIATION created

        // Create the IP Type RBS Association
        final RepresentationBySign ipTypeRepresentationBySign =
                new RepresentationBySignImpl.Builder(new IRI(USER_BASE, uid()))
                    .part_Of_Possible_World_M(possibleWorld)
                    .member_Of__M(ipv4IdentificationOfNetworkHost)
                    .member_Of_Kind_M(stixIOCTypeAndIOCSignKindOfAssociation)
                    .represents_M(ipv4FullAddressOnlyPattern1)
                    .beginning(tableDataCorrectBeginning)
                    .consists_Of_(stixCommunityStateIPType)
                    .build();
        // Don't add to things until ASSOCIATION participants created

        // Create the signs for the First and Third Columns (this is a kludge to ensure that they are de-duped)
        final Sign stixInformalIpTypeSign = new SignImpl.Builder(new IRI(USER_BASE, uid()))
                .part_Of_Possible_World_M(possibleWorld)
                .member__Of(viewableObject)
                .member__Of(asciiString)
                .member_Of__M(stixInformalIOCTypePattern)
                .participant_In_M(ipTypeRepresentationBySign)
                .beginning(tableDataCorrectBeginning)
                .build();
        stixInformalIpTypeSign.addStringValue(HQDM.ENTITY_NAME, "IP");
        // Don't commit object until other participants added in the table processing

        // COLUMN3 data generation prior to parsing table.  This simulates data that is likely created in advance &/or should be de-duped on generation
        // Create the signs that represent the column 1 entried (this should be done by query but we are forcing the example here)
        final RecognizingLanguageCommunity stixIOCDescriptionCommunityState =
                new RecognizingLanguageCommunityImpl.Builder(new IRI(USER_BASE, uid()))
                        .part_Of_Possible_World_M(possibleWorld)
                        .temporal__Part_Of(stixCommunity)
                        .member_Of_Kind_M(stixInformalIOCDescriptionRole)
                        .beginning(tableDataCorrectBeginning)
                        .build();
        stixIOCDescriptionCommunityState.addStringValue(HQDM.ENTITY_NAME, "StateOfRLCForIOCDescriptionSignId_" + "HYPERBRO C2");
        // Don't add to things until ASSOCIATION created

        // Create the HYPERBRO C2 Description RBS Association
        final RepresentationBySign iocDescriptionRepresentationBySign =
                new RepresentationBySignImpl.Builder(new IRI(USER_BASE, uid()))
                        .part_Of_Possible_World_M(possibleWorld)
                        .member_Of__M(stixIPAddressHostIOCDescription)
                        .member_Of_Kind_M(stixIpAddressIOCAndDescriptionSignKindOfAssociation)
                        .represents_M(stateOfFunctionalObjectCompromisingMalwareRole)  // Possible kludge but ok for now
                        .consists_Of_(stixIOCDescriptionCommunityState)
                        .beginning(tableDataCorrectBeginning)
                        .build();
        // Don't add to things until ASSOCIATION participants created

        // Create the signs for the First and Third Columns (this is a kludge to ensure that they are de-duped)
        final Sign stixInformalDescriptionSign = new SignImpl.Builder(new IRI(USER_BASE, uid()))
                .part_Of_Possible_World_M(possibleWorld)
                .member__Of(viewableObject)
                .member__Of(asciiString)
                .member_Of__M(stixInformalIOCDescriptionPattern)
                .beginning(tableDataCorrectBeginning)
                .participant_In_M(iocDescriptionRepresentationBySign)
                .build();
        stixInformalDescriptionSign.addStringValue(HQDM.ENTITY_NAME, "HYPERBRO C2");
        // Don't commit object until other participants added in the table processing

        // Participant state of table that records are extracted from.
        final Participant tableP1 = new ParticipantImpl.Builder(new IRI(USER_BASE, uid()))
                .part_Of_Possible_World_M(possibleWorld)
                .member_Of_Kind_M(tableInDocumentRole)
                .temporal__Part_Of(table003DocumentTable)
                .beginning(tableDataCorrectBeginning)
                .build();
        tableP1.addStringValue(HQDM.ENTITY_NAME, "participant state of table that data is obtained from: " + "table003pdf Table");

        // First the point that is participating in the location
        final Participant signOfIOCTypeP1 = new ParticipantImpl.Builder(new IRI(USER_BASE, uid()))
                .part_Of_Possible_World_M(possibleWorld)
                .member_Of_Kind_M(stixInformalIOCTypeRole)
                .temporal__Part_Of(stixInformalIpTypeSign)
                .beginning(tableDataCorrectBeginning)
                .build();
        signOfIOCTypeP1.addStringValue(HQDM.ENTITY_NAME, "participant state of iocType " + "IP");

        //TK: Description Participant is missing. It probably should be added:
        //final Participant descriptionParticipant = new ParticipantImpl.Builder(new IRI(USER_BASE, uid()))
        //        .part_Of_Possible_World_M(possibleWorld)
        //        .member_Of_Kind_M(stixInformalIOCDescriptionRole)
        //        .temporal__Part_Of(stixInformalDescriptionSign)
        //        .beginning(tableDataCorrectBeginning)
        //        .build();
        //descriptionParticipant.addStringValue(HQDM.ENTITY_NAME, "participant state of ioc Description: " + "HYPERBRO C2");

//        Copied from above for easy reference - DO NOT UNCOMMENT
//        List<List<String>> tableRecordsList = new ArrayList<>();
//        tableRecordsList.add(Arrays.asList("Type","Value","Description"));
//        tableRecordsList.add(Arrays.asList("IP","85.204.74.143","HYPERBRO C2"));
//        tableRecordsList.add(Arrays.asList("IP","103.79.78.48","HYPERBRO C2" ));
//        tableRecordsList.add(Arrays.asList("IP","89.35.178.105","HYPERBRO C2"));

        // Process Columns
        for (List<String> tableRecord : tableRecordsList) {

                // Create functional, whole-life object for the possible Hosts indicated by the IP Addresses
                //String iocTypeRecord = tableRecord.get(0);
                String iocIPAddress = tableRecord.get(1);
                String descriptionString = tableRecord.get(2);

                final OrdinaryFunctionalObject functionalObjectIPv4Host =
                        new OrdinaryFunctionalObjectImpl.Builder(new IRI(REF_BASE, uid()))
                                .part_Of_Possible_World_M(possibleWorld)
                                .member__Of(viewableObject)
                                .intended_Role_M(ipv4NetworkHostRole)
                                .member_Of_Kind(kindOfFunctionalObjectIPv4NetworkHost)
                                .beginning(tableDataCorrectBeginning)
                                .build();
                functionalObjectIPv4Host.addStringValue(HQDM.ENTITY_NAME, "InformalName_NetworkHost_" + rowCount);
                things.add(functionalObjectIPv4Host);

                // Create the signs that represent the column entries (test if not already in database)
                final RecognizingLanguageCommunity stixCommunityStatep1 =
                        new RecognizingLanguageCommunityImpl.Builder(new IRI(USER_BASE, uid()))
                                .member_Of_Kind_M(stixInformalIOCRole)
                                .temporal__Part_Of(stixCommunity)
                                .part_Of_Possible_World_M(possibleWorld)
                                .beginning(tableDataCorrectBeginning)
                                .build();
                stixCommunityStatep1.addStringValue(HQDM.ENTITY_NAME, "StateOfRLCForIPSignId_" + iocIPAddress);
                // Don't add to things until ASSOCIATION created

                // Create the IP Address Association
                final RepresentationBySign ipv4IpAddressRepresentationBySign =
                        new RepresentationBySignImpl.Builder(new IRI(USER_BASE, uid()))
                                .part_Of_Possible_World_M(possibleWorld)
                                .member_Of__M(ipv4IdentificationOfNetworkHost)
                                .member_Of_Kind_M(stixIOCTypeAndIOCSignKindOfAssociation)
                                .beginning(tableDataCorrectBeginning)
                                .represents_M(functionalObjectIPv4Host)
                                .consists_Of_(stixCommunityStatep1)
                                .build();
                // Don't add to things until ASSOCIATION participants created

                final Sign ipv4AddressSign = new SignImpl.Builder(new IRI(USER_BASE, uid()))
                        .part_Of_Possible_World_M(possibleWorld)
                        .member__Of(asciiString)
                        .member_Of__M(stixInformalIpIOCTypePattern)
                        .beginning(tableDataCorrectBeginning)
                        .participant_In_M(ipv4IpAddressRepresentationBySign)
                        .build();
                ipv4AddressSign.addStringValue(HQDM.ENTITY_NAME, iocIPAddress);
                // Don't add to things until ASSOCIATION created

                ipv4IpAddressRepresentationBySign.addValue(HQDM.CONSISTS_OF, ipv4AddressSign.getIri());
                ipv4IpAddressRepresentationBySign.addStringValue(HQDM.ENTITY_NAME,
                        "RepresentationBySign_IPSign_Its_RLC_and_possible_host_" + iocIPAddress);
                things.add(ipv4IpAddressRepresentationBySign);

                stixCommunityStatep1.addValue(HQDM.PARTICIPANT_IN, ipv4IpAddressRepresentationBySign.getIri());
                things.add(stixCommunityStatep1);

                //TK: Has the following not already been added in the Sign constructor on line 896?
                ipv4AddressSign.addValue(HQDM.PARTICIPANT_IN, ipv4IpAddressRepresentationBySign.getIri());
                things.add(ipv4AddressSign);


                ////////////////////// ASSOCIATION OF THIS IP ADDRESS WITH THE TABLE ////////////////////////////
                // This is a short-cut over what has been previously trialled but it (arguably) allows all the extracted data to be recovered
                final Participant ipAddressFromTable = new ParticipantImpl.Builder(new IRI(USER_BASE, uid()))
                        .part_Of_Possible_World_M(possibleWorld)
                        .member_Of_Kind_M(dataFromTableRole)
                        .beginning(tableDataCorrectBeginning)
                        .temporal__Part_Of(ipv4AddressSign)
                        .build();
                ipAddressFromTable.addStringValue(HQDM.ENTITY_NAME,
                        "participant state of ip address from a table: " + iocIPAddress);

                final Association ipAddressAssociatedWithTable =
                        new AssociationImpl.Builder(new IRI(USER_BASE, uid()))
                                .part_Of_Possible_World_M(possibleWorld)
                                .member_Of_Kind_M(possibleIndicatorOfCompromiseKindOfAssociation)
                                .beginning(tableDataCorrectBeginning)
                                .consists_Of_Participant(tableP1)
                                .consists_Of_Participant(ipAddressFromTable)
                                .build();
                // Abbreviated to allow a string to be displayed against this class of 'relationship'.
                ipAddressAssociatedWithTable.addStringValue(HQDM.ENTITY_NAME,
                        "Association of this IP address and a table:" + iocIPAddress);
                things.add(ipAddressAssociatedWithTable);

                tableP1.addValue(HQDM.PARTICIPANT_IN, ipAddressAssociatedWithTable.getIri());
                // Add table object after import complete
                ipAddressFromTable.addValue(HQDM.PARTICIPANT_IN, ipAddressAssociatedWithTable.getIri());
                
                /////////////////////// ASSOCIATION OF THIS IOC WITH THE SIGN OF ITS TYPE //////////////////////
                final Association iocTypeAssociatedWithIPAddressSign =
                        new AssociationImpl.Builder(new IRI(USER_BASE, uid()))
                                .part_Of_Possible_World_M(possibleWorld)
                                .member_Of_Kind_M(possibleIndicatorOfCompromiseKindOfAssociation)
                                .beginning(tableDataCorrectBeginning)
                                .consists_Of_Participant(ipAddressFromTable)
                                .consists_Of_Participant(signOfIOCTypeP1)
                                .build();
                // Abbreviated to allow a string to be displayed against this class of 'relationship'.
                iocTypeAssociatedWithIPAddressSign.addStringValue(HQDM.ENTITY_NAME,
                        "IOC Type Associated With Ip Address " + iocIPAddress);
                things.add(iocTypeAssociatedWithIPAddressSign);

                ipAddressFromTable.addValue(HQDM.PARTICIPANT_IN, iocTypeAssociatedWithIPAddressSign.getIri());
                
                signOfIOCTypeP1.addValue(HQDM.PARTICIPANT_IN, iocTypeAssociatedWithIPAddressSign.getIri());
                things.add(signOfIOCTypeP1);
        
                /////////////////////// ASSOCIATION OF THIS IP ADDRESS IOC WITH THE SIGN OF ITS DESCRIPTION ///////////////////////
                final Association ipAddressAssociatedWithDescription =
                        new AssociationImpl.Builder(new IRI(USER_BASE, uid()))
                                .part_Of_Possible_World_M(possibleWorld)
                                .member_Of_Kind_M(stixIpAddressIOCAndDescriptionSignKindOfAssociation)
                                .beginning(tableDataCorrectBeginning)
                                .consists_Of_Participant(stixInformalDescriptionSign)
                                .consists_Of_Participant(ipAddressFromTable)
                                .build();
                // Abbreviated to allow a string to be displayed against this class of 'relationship'.
                ipAddressAssociatedWithDescription.addStringValue(HQDM.ENTITY_NAME,
                        "Association of this IP address and its description:" + descriptionString);
                things.add(ipAddressAssociatedWithDescription);

                //TK: This must be a mistake. It probably should have been:
                //stixInformalDescriptionSign.addValue(HQDM.PARTICIPANT_IN, ipAddressAssociatedWithDescription.getIri());
                stixInformalDescriptionSign.addValue(HQDM.PARTICIPANT_IN, ipAddressAssociatedWithTable.getIri());
                // Add table object after import complete

                //TK: This must be a mistake. It probably should have been:
                //ipAddressFromTable.addValue(HQDM.PARTICIPANT_IN, ipAddressAssociatedWithDescription.getIri());
                ipAddressFromTable.addValue(HQDM.PARTICIPANT_IN, ipAddressAssociatedWithTable.getIri());
                things.add(ipAddressFromTable);
                rowCount++;
        }

        things.add(tableP1);
        things.add(signOfIOCTypeP1);
        things.add(stixInformalDescriptionSign);

        ////////////////////// LEAVE EVERYTHING BELOW THIS LINE ///////////////////////////
        return things;
    }

    // A local utility function that builds HQDM Events that are members of classOfPointInTime.
    // This should be in Magma Core Utils but I have avoided change requests to it for the moment
    public static PointInTime eventWithClassMembership(
            final String eventTime,
            final PossibleWorld pw,
            final IriBase baseIri,
            final ClassOfPointInTime membership
    ) {
        final PointInTime timeEvent = new PointInTimeImpl.Builder(new IRI(baseIri, uid()))
                .part_Of_Possible_World_M(pw)
                .member_Of(membership)
                .build();
        timeEvent.addStringValue(HQDM.ENTITY_NAME, eventTime);

        return timeEvent;
    }
}