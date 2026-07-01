package com.pelaporan;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class AppTest {
    @Test
    void defaultConnectionSettingsAreConfigured() {
        App.DatabaseService service = new App.DatabaseService();
        assertNotNull(service.getConnectionUrl());
        assertTrue(service.getConnectionUrl().contains("sistem_pelaporan"));
    }
}
