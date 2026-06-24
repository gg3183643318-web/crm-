package com.company.crm.customer;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

class CustomerMapperCleanupTest {

    @Test
    void customerMapperDoesNotContainTemporaryMojibakeDecoder() throws Exception {
        String mapperSource = Files.readString(Path.of("src/main/java/com/company/crm/customer/CustomerMapper.java"));

        assertThat(mapperSource)
            .doesNotContain(
                "decodeMojibake",
                "toOriginalBytes",
                "toWindows1252Byte",
                "CharacterCodingException",
                "CodingErrorAction",
                "ByteArrayOutputStream",
                "ByteBuffer",
                "StandardCharsets"
            );
    }
}
