package com.carmaintro.app

import org.junit.Assert.*
import org.junit.Test

class PremiumPolicyTest {
    @Test fun freeAllowsOnlyTheFirstNewVehicle() {
        assertTrue(PremiumPolicy.allows(PremiumAction.ADD_VEHICLE,false,0))
        for(count in listOf(1,2,100)) assertFalse(PremiumPolicy.allows(PremiumAction.ADD_VEHICLE,false,count))
    }
    @Test fun premiumAllowsPaidActionsAndAdditionalVehicles() {
        PremiumAction.entries.forEach {assertTrue(PremiumPolicy.allows(it,true,100))}
    }
    @Test fun unavailablePremiumDoesNotGrantExportsOrBackupCreation() {
        listOf(PremiumAction.EXPORT_REPORT,PremiumAction.CREATE_BACKUP).forEach {action ->
            assertFalse(PremiumPolicy.allows(action,false))
            try {PremiumPolicy.requireAccess(action,false);fail("Paid action granted")} catch(_:PremiumRequiredException) {}
        }
    }
    @Test fun existingDataAndBackupRestoreRemainAccessibleAboveTheFreeLimit() {
        listOf(PremiumAction.ACCESS_EXISTING,PremiumAction.RESTORE_BACKUP).forEach {action ->
            assertTrue(PremiumPolicy.allows(action,false,100))
            PremiumPolicy.requireAccess(action,false,100)
        }
    }
}
