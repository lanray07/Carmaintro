package com.carmaintro.app

enum class PremiumAction { ADD_VEHICLE, EXPORT_REPORT, CREATE_BACKUP, RESTORE_BACKUP, ACCESS_EXISTING }
class PremiumRequiredException:IllegalStateException("Verified Premium is required")

/** Owner-approved policy v1. Never delete, truncate or lock existing records on entitlement loss. */
object PremiumPolicy {
    fun allows(action:PremiumAction,verifiedPremium:Boolean,vehicleCount:Int=0):Boolean {
        require(vehicleCount>=0)
        return when(action) {
            PremiumAction.ACCESS_EXISTING,PremiumAction.RESTORE_BACKUP -> true
            PremiumAction.ADD_VEHICLE -> verifiedPremium || vehicleCount==0
            PremiumAction.EXPORT_REPORT,PremiumAction.CREATE_BACKUP -> verifiedPremium
        }
    }
    fun requireAccess(action:PremiumAction,verifiedPremium:Boolean,vehicleCount:Int=0) {
        if(!allows(action,verifiedPremium,vehicleCount)) throw PremiumRequiredException()
    }
}
