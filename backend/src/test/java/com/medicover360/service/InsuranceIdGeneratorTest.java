package com.medicover360.service;

import com.medicover360.util.InsuranceIdGenerator;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class InsuranceIdGeneratorTest {

    @Test
    void shouldGenerateFormattedInsuranceId() {
        InsuranceIdGenerator generator = new InsuranceIdGenerator();
        String id = generator.generate();
        assertThat(id).matches("INS-\\d{4}-\\d{6}");
    }
}

