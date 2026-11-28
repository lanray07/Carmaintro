package com.carmaintro.app

import org.junit.Assert.*
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate

class CalculationsTest {
    @Test fun localizedDecimalInput() { assertEquals(BigDecimal("180.50"),decimalInput("180,50",java.util.Locale.FRANCE)); assertEquals(BigDecimal("180.50"),decimalInput("180.50",java.util.Locale.UK)) }
    @Test(expected=IllegalArgumentException::class) fun ambiguousGroupingIsRejected() {decimalInput("1,23",java.util.Locale.UK)}
    @Test fun currencyFormattingUsesCurrencyPrecisionRatherThanDeviceCurrency() {
        assertTrue(formattedMoney(BigDecimal("1.234"),"KWD",java.util.Locale.US).contains("1.234"))
        assertFalse(formattedMoney(BigDecimal("1200"),"JPY",java.util.Locale.US).contains(".00"))
        assertTrue(formattedMoney(BigDecimal("0.30725"),"GBP",java.util.Locale.UK).contains("0.31"))
        assertTrue(formattedMoney(BigDecimal("0.305"),"GBP",java.util.Locale.UK).contains("0.31"))
    }
    private fun dec(value: String) = BigDecimal(value)
    private fun same(expected: String,actual: BigDecimal?) { assertNotNull(actual);assertEquals(0,dec(expected).compareTo(actual)) }
    private val vehicle=Vehicle(id="v",name="Family car",make="Example",model="Tourer",year="2020",registration="PRIVATE-REG",vin="PRIVATE-VIN",purchasePrice="12000.00",purchased="2023-01-01")
    private fun row(kind:RecordKind=RecordKind.SERVICE,amount:String="",date:String="2026-01-01",reading:String="",quantity:String="",full:Boolean=false) = LogEntry(vehicleId="v",kind=kind,date=date,title="Recorded work",amount=amount,odometer=reading,quantity=quantity,fullTank=full,privateNotes="SECRET NOTES")
    @Test fun runningCostAnnualisationAndPerMile() {
        val rows=listOf(row(RecordKind.FUEL,"120"),row(RecordKind.INSURANCE,"65"),row(amount="35"),row(RecordKind.TAX,"16"),row(RecordKind.OTHER,"9.80"))
        val total=Calculations.total(rows).getValue("GBP")
        same("245.80",total);same("2949.60",Calculations.annualised(total));same("0.30725",Calculations.perDistance(total,dec("800")))
    }
    @Test fun currenciesRemainSeparateAndQuotesAreNotExpenses() {
        val rows=listOf(row(amount="300"),row(amount="450").copy(currency="EUR"),row(RecordKind.QUOTE,"999"))
        val totals=Calculations.total(rows);assertEquals(2,totals.size);same("300",totals["GBP"]);same("450",totals["EUR"])
    }
    @Test fun zeroDistanceAndCharging() { assertNull(Calculations.perDistance(dec("120"),BigDecimal.ZERO));same("0.3",Calculations.chargingRate(dec("10.50"),dec("35")));same("8",Calculations.consumption(dec("500"),dec("40"))) }
    @Test fun fullToFullIncludesPartialFillAndExcludesOpeningTank() {
        val rows=listOf(row(RecordKind.FUEL,date="2026-01-01",reading="1000",quantity="50",full=true),row(RecordKind.FUEL,date="2026-01-02",reading="1200",quantity="15"),row(RecordKind.FUEL,date="2026-01-03",reading="1500",quantity="25",full=true)).map {it.copy(unit=DistanceUnit.KM)}
        same("8",Calculations.fullToFull(rows).single());assertTrue(Calculations.fullToFull(rows.take(2)).isEmpty())
    }
    @Test fun exactConversionsAndDepreciation() { same("1.609344",Calculations.km(BigDecimal.ONE,DistanceUnit.MI));same("4.54609",Calculations.litres(BigDecimal.ONE,true));same("3.785411784",Calculations.litres(BigDecimal.ONE,false));same("3000",Calculations.depreciation(dec("12000"),dec("9000")));same("3300",Calculations.economicCost(dec("200"),dec("100"),dec("3000"))) }
    @Test fun dateOrMileageUsesEitherThresholdWithoutInventingIntervals() {
        val schedule=Schedule(vehicleId="v",title="Service",dueDate="2026-12-01",dueMileage="50000")
        assertEquals("overdue",Calculations.due(schedule,LocalDate.parse("2026-11-27"),dec("50000")))
        assertEquals("overdue",Calculations.due(schedule,LocalDate.parse("2026-12-01"),dec("48250")))
        assertEquals("scheduled",Calculations.due(schedule,LocalDate.parse("2026-11-27"),dec("48250")))
        same("1750",dec(schedule.dueMileage)-dec("48250"))
        assertEquals("unconfigured",Calculations.due(schedule.copy(dueDate="",dueMileage=""),LocalDate.now(),null))
    }
    @Test fun defaultReportNeverContainsSensitiveFieldsOrOtherVehicles() {
        val snapshot=ReportBuilder.snapshot(vehicle,listOf(row(amount="180"),row(amount="999").copy(vehicleId="other"),row(RecordKind.INSURANCE,"65")),emptyList(),emptyList(),ReportOptions(),LocalDate.parse("2026-11-27"))
        assertNull(snapshot.registration);assertNull(snapshot.vin);assertNull(snapshot.purchasePrice);assertTrue(snapshot.totals.isEmpty());assertEquals(1,snapshot.rows.size);assertNull(snapshot.rows.single().cost)
        assertFalse(snapshot.toString().contains("SECRET"));assertFalse(snapshot.toString().contains("PRIVATE"));assertTrue(ReportBuilder.disclosure.contains("not an independently verified"))
    }
    @Test fun reportOptionsApplyBeforeRendererAndRespectSectionFilters() {
        val rows=listOf(row(RecordKind.REPAIR,"50",date="2026-02-01"),row(amount="180"))
        val snapshot=ReportBuilder.snapshot(vehicle,rows,emptyList(),emptyList(),ReportOptions(sections=setOf(RecordKind.SERVICE),amounts=true,registration=true),LocalDate.now())
        assertEquals("PRIVATE-REG",snapshot.registration);assertNull(snapshot.vin);assertEquals(1,snapshot.rows.size);same("180",snapshot.totals["GBP"])
    }
    @Test fun archivedVehiclesRetainReportHistoryAndChronology() {
        val snapshot=ReportBuilder.snapshot(vehicle.copy(archived=true,sold="2026-10-01"),listOf(row(date="2026-04-01"),row(date="2025-01-01")),emptyList(),emptyList(),ReportOptions(),LocalDate.now())
        assertEquals("2025-01-01",snapshot.rows.first().date);assertTrue(snapshot.ownership.endsWith("2026-10-01"))
    }
    @Test(expected=IllegalArgumentException::class) fun rejectsNegativeMoney() {Money(dec("-1"),"GBP")}
    @Test(expected=IllegalArgumentException::class) fun rejectsFractionalYen() {Money(dec("1.25"),"JPY")}
    @Test fun csvEscapesQuotesAndSpreadsheetFormulasFromFilteredSnapshot() {
        val snapshot=ReportBuilder.snapshot(vehicle,listOf(row().copy(title="=HYPERLINK(\"example\")")),emptyList(),listOf(Attachment("d","v","SECRET-INVOICE","application/pdf")),ReportOptions(),LocalDate.now())
        val csv=ReportCsv.render(snapshot,listOf("date","type","description","odometer","amount","currency")) {it.name}
        assertTrue(csv.contains("\"'=HYPERLINK(\"\"example\"\")\""));assertFalse(csv.contains("PRIVATE-VIN"));assertFalse(csv.contains("SECRET-INVOICE"));assertFalse(csv.contains("SECRET NOTES"))
    }
    @Test fun reportTotalsAlwaysMatchIncludedRowsAfterFiltering() {
        val snapshot=ReportBuilder.snapshot(vehicle,listOf(row(amount="180"),row(amount="50")),emptyList(),emptyList(),ReportOptions(amounts=true),LocalDate.now())
        same("230",snapshot.totals["GBP"])
        same("50",snapshot.copy(rows=snapshot.rows.filter {it.cost!!.amount.compareTo(dec("50"))==0}).totals["GBP"])
    }
}
