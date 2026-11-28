package com.carmaintro.app

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class WorkflowTests {
    private fun row()=LogEntry(id="e",vehicleId="v",kind=RecordKind.SERVICE,date="2026-01-01",title="Service")
    @Test fun componentsProduceOneTotalAndReportEvidenceRespectsFilters() {
        val entry=RecordRules.normalize(row().copy(labour="60.00",partsCost="90.00",tax="30.00",invoice="PRIVATE-INVOICE",workDetails="Oil and filter replaced"))
        assertEquals("180.00",entry.amount)
        val snapshot=ReportBuilder.snapshot(Vehicle(id="v",name="Car"),listOf(entry,row().copy(id="q",kind=RecordKind.QUOTE)),emptyList(),listOf(Attachment("a","v","Receipt","application/pdf","e"),Attachment("b","v","Private quote","application/pdf","q")),ReportOptions(amounts=true,documentIndex=true),LocalDate.now())
        assertEquals(0,"180".toBigDecimal().compareTo(snapshot.totals.getValue("GBP")))
        assertEquals(listOf("D001"),snapshot.rows.single().evidence)
        assertNull(snapshot.rows.single().invoice);assertEquals(1,snapshot.documentCount)
        assertFalse(snapshot.toString().contains("Private quote"));assertFalse(snapshot.toString().contains("PRIVATE-INVOICE"))
    }
    @Test(expected=IllegalArgumentException::class) fun inconsistentItemisationRejected() {RecordRules.normalize(row().copy(amount="100",labour="70",partsCost="40"))}
    @Test fun recurringMaintenanceUsesActualCompletionAndCalendarMonths() {
        val next=MaintenanceRules.next(Schedule(vehicleId="v",title="Service",dueDate="2026-01-01",dueMileage="1000",months="1",distance="500"),row().copy(date="2026-01-31",odometer="1234"))!!
        assertEquals("2026-02-28",next.dueDate);assertEquals("1734",next.dueMileage)
        assertEquals("2026-01-31",next.lastDate)
        assertNull(MaintenanceRules.next(Schedule(vehicleId="v",title="Once"),row()))
    }
    @Test(expected=IllegalArgumentException::class) fun decreasingOdometerNeedsReason() {RecordRules.validateChronology(row().copy(date="2026-02-01",odometer="900"),listOf(row().copy(id="old",odometer="1000")))}
    @Test fun correctionReasonPreservesExplicitCorrection() {RecordRules.validateChronology(row().copy(date="2026-02-01",odometer="900",correctionReason="Meter replaced"),listOf(row().copy(id="old",odometer="1000")))}
    @Test fun mixedFuelVolumeUnitsConvertBeforeConsumption() {
        val rows=listOf(row().copy(kind=RecordKind.FUEL,odometer="0",fullTank=true,quantity="40",unit=DistanceUnit.KM),row().copy(id="b",date="2026-02-01",kind=RecordKind.FUEL,odometer="500",fullTank=true,quantity="10",volumeUnit="US_GAL",unit=DistanceUnit.KM))
        assertEquals(0,"7.57082357".toBigDecimal().compareTo(Calculations.fullToFull(rows).single()))
    }
}
