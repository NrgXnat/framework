/*
 * framework: org.nrg.framework.orm.pacs.PacsEntityServiceTest
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.framework.orm.pacs;

import com.google.common.collect.ImmutableMap;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import javax.inject.Inject;
import javax.validation.ConstraintViolationException;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = PacsEntityServiceTestConfiguration.class)
@Transactional
@Slf4j
public class PacsEntityServiceTest {
    public static final String AE_TITLE            = "TIP-DEV-PACS";
    public static final String HOST                = "10.28.16.215";
    public static final int    STORAGE_PORT        = 11112;
    public static final int    QUERY_RETRIEVE_PORT = 11112;
    public static final String DICOM_ORM_STRATEGY  = "dicomOrmStrategy";

    @Test
    public void testNullPacs() {
        assertThrows(ConstraintViolationException.class, () -> {
            final Pacs entity = pacsEntityService.newEntity();
            entity.setAeTitle("testNullPacs");
            pacsEntityService.create(entity);
            final Pacs retrieved = pacsEntityService.findByAeTitle("testNullPacs");
            log.info("Retrieved PACS entry with ID {}, AE title {}, storage port {}, and Q/R port {}", retrieved.getId(), retrieved.getAeTitle(), retrieved.getStoragePort(), retrieved.getQueryRetrievePort());
        });
    }

    @Test
    public void testAllServiceMethods() {
        assertThat(pacsEntityService.getAll()).isNotNull().isEmpty();

        final Pacs pacs1 = buildTestPacs();
        pacsEntityService.create(pacs1);
        assertThat(pacsEntityService.getAll()).isNotNull().hasSize(1);

        final Pacs pacs2 = pacsEntityService.findByAeTitle("TIP-DEV-PACS");
        assertThat(pacs2).isNotNull().hasFieldOrPropertyWithValue("aeTitle", "TIP-DEV-PACS");
        pacs2.setAeTitle("FOO");
        pacsEntityService.update(pacs2);

        final Pacs pacs3 = pacsEntityService.retrieve(pacs2.getId());
        assertThat(pacs3).isNotNull().hasFieldOrPropertyWithValue("aeTitle", "FOO");
        pacsEntityService.delete(pacs3);
        assertThat(pacsEntityService.getAll()).isNotNull().isEmpty();
    }

    @Test
    public void testQueries() {
        final Pacs pacs1 = buildTestPacs();
        pacsEntityService.create(pacs1);
        assertThat(pacsEntityService.getAll()).isNotNull().hasSize(1);

        assertThat(pacsEntityService.exists("host", HOST)).isTrue();
        assertThat(pacsEntityService.exists(ImmutableMap.of("aeTitle", AE_TITLE, "host", HOST, "storagePort", STORAGE_PORT))).isTrue();
        assertThat(pacsEntityService.exists(ImmutableMap.of("aeTitle", "garbage", "host", HOST, "storagePort", STORAGE_PORT))).isFalse();
    }

    private Pacs buildTestPacs() {
        Pacs pacs = new Pacs();
        pacs.setAeTitle(AE_TITLE);
        pacs.setHost(HOST);
        pacs.setStoragePort(STORAGE_PORT);
        pacs.setQueryRetrievePort(QUERY_RETRIEVE_PORT);
        pacs.setOrmStrategySpringBeanId(DICOM_ORM_STRATEGY);
        return pacs;
    }

    @Inject
    private PacsEntityService pacsEntityService;
}
