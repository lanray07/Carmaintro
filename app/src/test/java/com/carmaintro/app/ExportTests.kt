package com.carmaintro.app

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class ExportTests {
    @Test fun extendedCsvUsesOnlyFilteredSnapshotAndEscapesEveryPublicColumn() {
        val v=Vehicle(id="v",name="Car",vin="PRIVATE-VIN")
        val entry=LogEntry(id="e",vehicleId="v",kind=RecordKind.REPAIR,date="2026-01-01",title="Brakes",workDetails="=UNTRUSTED(1)",provider="Workshop, North",invoice="PRIVATE-INVOICE",privateNotes="SECRET NOTES")
        val snapshot=ReportBuilder.snapshot(v,listOf(entry),emptyList(),listOf(Attachment("doc","v","Receipt","application/pdf","e")),ReportOptions(documentIndex=true,providers=false),LocalDate.now())
        val csv=ReportCsv.render(snapshot,(1..10).map {"Column $it"}) {it.name}
        assertTrue(csv.contains("\"'=UNTRUSTED(1)\""));assertTrue(csv.contains("D001"))
        listOf("PRIVATE-VIN","PRIVATE-INVOICE","SECRET NOTES","Workshop").forEach {assertFalse(csv.contains(it))}
    }
}
