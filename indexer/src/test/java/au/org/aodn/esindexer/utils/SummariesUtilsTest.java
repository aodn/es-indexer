package au.org.aodn.esindexer.utils;

import au.org.aodn.metadata.iso19115_3_2018.MDMetadataType;
import jakarta.xml.bind.JAXBException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SummariesUtilsTest {
    private static JaxbUtils<MDMetadataType> jaxb;

    @BeforeAll
    static void setUp() throws JAXBException {
        jaxb = new JaxbUtils<>(MDMetadataType.class);
    }

    static Stream<Arguments> statements() {
        return Stream.of(
                Arguments.of(List.of(), null),
                Arguments.of(List.of("A"), "A"),
                Arguments.of(List.of("A", "B", "C"), "A\n\n\nB\n\n\nC"),
                Arguments.of(List.of("A", "", "C"), "A\n\n\nC"),
                Arguments.of(List.of("A", "A"), "A")
        );
    }

    @ParameterizedTest
    @MethodSource("statements")
    void joinsUniqueStatementsInOrder(List<String> statements, String expected) throws JAXBException {
        String lineages = statements.stream().map(statement -> """
                <mdb:resourceLineage>
                    <mrl:LI_Lineage>
                        <mrl:statement><gco:CharacterString>%s</gco:CharacterString></mrl:statement>
                    </mrl:LI_Lineage>
                </mdb:resourceLineage>
                """.formatted(statement)).collect(Collectors.joining());
        var metadata = jaxb.unmarshal("""
                <mdb:MD_Metadata xmlns:mdb="http://standards.iso.org/iso/19115/-3/mdb/2.0"
                                 xmlns:mrl="http://standards.iso.org/iso/19115/-3/mrl/2.0"
                                 xmlns:gco="http://standards.iso.org/iso/19115/-3/gco/1.0">
                    %s
                </mdb:MD_Metadata>
                """.formatted(lineages));

        assertEquals(expected, SummariesUtils.getStatement(metadata));
    }
}
