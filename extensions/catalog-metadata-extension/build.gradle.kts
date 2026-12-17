/*
 *  Copyright (c) 2025 Metaform Systems, Inc.
 *
 *  This program and the accompanying materials are made available under the
 *  terms of the Apache License, Version 2.0 which is available at
 *  https://www.apache.org/licenses/LICENSE-2.0
 *
 *  SPDX-License-Identifier: Apache-2.0
 *
 *  Contributors:
 *       Metaform Systems, Inc. - initial API and implementation
 *
 */

plugins {
    `java-library`
}

dependencies {
    api(libs.edc.spi.boot)
    api(libs.edc.spi.catalog)
    api(libs.edc.spi.transform)
    api(libs.edc.ext.jsonld)
    api(libs.edc.controlplane.catalog)
    api(libs.edc.controlplane.core)
    api(libs.edc.controlplane.transaction.spi)
    api(libs.commons.lang3)
    api(libs.edc.controlplane.transform)

    api(libs.apache.httpclient5)

    implementation(project(":extensions:europeana-dsp-common"))
    implementation(project(":extensions:sql-schema-extension"))
    implementation("com.github.ben-manes.caffeine:caffeine:3.3.1") // for caching

}