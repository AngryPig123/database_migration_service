package com.dms.domain.migration.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
class MigrationMappingRepositoryTest {

    @Autowired
    private MigrationMappingRepository migrationMappingRepository;

    @Test
    void repositoryContextLoads() {
        assertThat(migrationMappingRepository).isNotNull();
    }
}
