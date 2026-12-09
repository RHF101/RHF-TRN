package com.rhf.devicemanager.scanner

import org.junit.Assert.assertEquals
import org.junit.Test

class ScanReportTest {
    @Test fun defaultReportIsUnknown() {
        assertEquals("UNKNOWN", ScanReport().status)
    }

    @Test fun reportRetainsRiskClassification() {
        assertEquals("SUSPICIOUS", ScanReport(status = "SUSPICIOUS").status)
    }
}
