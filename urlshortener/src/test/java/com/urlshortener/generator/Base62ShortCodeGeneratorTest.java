package com.urlshortener.generator;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class Base62ShortCodeGeneratorTest {

    private final Base62ShortCodeGenerator generator = new Base62ShortCodeGenerator();

    @Test
    void generatedCodeHasExactlySevenCharacters() {
        assertThat(generator.generate()).hasSize(Base62ShortCodeGenerator.CODE_LENGTH);
    }

    @Test
    void generatedCharactersBelongToBase62Alphabet() {
        for (int sample = 0; sample < 200; sample++) {
            String code = generator.generate();

            for (char character : code.toCharArray()) {
                assertThat(Base62ShortCodeGenerator.ALPHABET).contains(String.valueOf(character));
            }
        }
    }

    @Test
    void generationDoesNotReturnOneConstantValue() {
        Set<String> generatedCodes = new HashSet<>();

        for (int sample = 0; sample < 50; sample++) {
            generatedCodes.add(generator.generate());
        }

        assertThat(generatedCodes).hasSizeGreaterThan(1);
    }
}
