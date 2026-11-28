package com.carmaintro.app

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.util.Currency
import java.util.Locale
import java.text.DecimalFormatSymbols
import java.text.NumberFormat

fun formattedMoney(amount:BigDecimal,currency:String,locale:Locale=Locale.getDefault()):String {
    val spec=Currency.getInstance(currency)
    return NumberFormat.getCurrencyInstance(locale).apply {
        this.currency=spec
        minimumFractionDigits=spec.defaultFractionDigits.coerceAtLeast(0)
        maximumFractionDigits=minimumFractionDigits
        roundingMode=RoundingMode.HALF_UP
    }.format(amount)+" $currency"
}

fun decimalInput(text: String,locale: Locale = Locale.getDefault()): BigDecimal {
    val separator=DecimalFormatSymbols.getInstance(locale).decimalSeparator
    val normalized=text.trim().map { c -> when { c==separator -> '.'; Character.digit(c,10)>=0 -> ('0'.code+Character.digit(c,10)).toChar();else -> c } }.joinToString("")
    require(normalized.matches(Regex("[0-9]+(?:\\.[0-9]+)?")))
    return normalized.toBigDecimal()
}

enum class RecordKind { SERVICE, REPAIR, PARTS, FUEL, CHARGING, INSURANCE, TAX, OTHER, INSPECTION, TYRE, WARRANTY, QUOTE, ODOMETER }
enum class DistanceUnit { MI, KM }
data class Money(val amount: BigDecimal, val currency: String) {
    init { require(amount.signum() >= 0); Currency.getInstance(currency); require(amount.scale() <= Currency.getInstance(currency).defaultFractionDigits.coerceAtLeast(0)) }
}
object Calculations {
    val mileInKm = BigDecimal("1.609344")
    fun km(value: BigDecimal, unit: DistanceUnit) = if (unit == DistanceUnit.MI) value * mileInKm else value
    fun litres(gallons: BigDecimal, imperial: Boolean) = gallons * BigDecimal(if (imperial) "4.54609" else "3.785411784")
    fun total(records: List<LogEntry>): Map<String, BigDecimal> = records.filter { it.kind in spendingKinds && it.amount.isNotBlank() }.groupBy { it.currency }.mapValues { (_, rows) -> rows.fold(BigDecimal.ZERO) { sum, row -> sum + row.amount.toBigDecimal() } }
    val spendingKinds = setOf(RecordKind.SERVICE, RecordKind.REPAIR, RecordKind.PARTS, RecordKind.FUEL, RecordKind.CHARGING, RecordKind.INSURANCE, RecordKind.TAX, RecordKind.OTHER, RecordKind.TYRE, RecordKind.INSPECTION)
    fun perDistance(cost: BigDecimal, distance: BigDecimal): BigDecimal? = if (distance.signum() <= 0) null else cost.divide(distance, 8, RoundingMode.HALF_UP).stripTrailingZeros()
    fun annualised(monthly: BigDecimal) = monthly * BigDecimal(12)
    fun consumption(km: BigDecimal, litres: BigDecimal) = perDistance(litres * BigDecimal(100), km)
    fun chargingRate(cost: BigDecimal, kwh: BigDecimal) = perDistance(cost, kwh)
    fun depreciation(purchase: BigDecimal, estimate: BigDecimal) = purchase - estimate
    // Economic cost includes depreciation and interest; purchase price and principal are cash movements.
    fun economicCost(running: BigDecimal, interest: BigDecimal, depreciation: BigDecimal) = running + interest + depreciation
    fun due(schedule: Schedule, today: LocalDate, mileage: BigDecimal?): String = when {
        schedule.dueDate.isBlank() && schedule.dueMileage.isBlank() -> "unconfigured"
        (schedule.dueDate.isNotBlank() && !LocalDate.parse(schedule.dueDate).isAfter(today)) || (mileage != null && schedule.dueMileage.isNotBlank() && mileage >= schedule.dueMileage.toBigDecimal()) -> "overdue"
        else -> "scheduled"
    }
    fun fullToFull(rows: List<LogEntry>): List<BigDecimal> {
        var start: BigDecimal? = null
        var quantity = BigDecimal.ZERO
        val result = mutableListOf<BigDecimal>()
        rows.filter { it.kind == RecordKind.FUEL }.sortedWith(compareBy<LogEntry> { it.date }.thenBy {it.createdAt}).forEach { row ->
            val reading = row.odometer.toBigDecimalOrNull()?.let { km(it,row.unit) }
            val litres = row.quantity.toBigDecimalOrNull()?.let {when(row.volumeUnit) {"US_GAL" -> Calculations.litres(it,false);"IMP_GAL" -> Calculations.litres(it,true);else -> it}}
            if (row.correctionReason.isNotBlank() || (reading != null && start != null && reading < start)) { start=null; quantity=BigDecimal.ZERO }
            if (start != null && litres != null) quantity += litres
            if (row.fullTank && reading != null) {
                if (start != null && reading > start && quantity.signum() > 0) consumption(reading - start!!, quantity)?.let(result::add)
                start = reading; quantity = BigDecimal.ZERO
            }
        }
        return result
    }
}

data class ReportOptions(
    val sections: Set<RecordKind> = setOf(RecordKind.SERVICE,RecordKind.REPAIR,RecordKind.PARTS,RecordKind.INSPECTION,RecordKind.TYRE,RecordKind.WARRANTY,RecordKind.ODOMETER),
    val registration: Boolean = false, val vin: Boolean = false,
    val amounts: Boolean = false, val purchasePrice: Boolean = false,
    val documentIndex: Boolean = false, val schedules: Boolean = true, val photo: Boolean = false,
    val providers:Boolean=true,val invoices:Boolean=false
)
data class ReportRow(val date: String, val category: RecordKind, val title: String, val mileage: String?, val cost: Money?, val correctedOdometer: Boolean = false,
    val work:String="",val provider:String?=null,val invoice:String?=null,val evidence:List<String> = emptyList(),val details:Map<String,String> = emptyMap(),val breakdown:Map<String,Money> = emptyMap())
data class ReportSnapshot(
    val vehicle: String, val year: String, val ownership: String, val generated: String,
    val registration: String?, val vin: String?, val purchasePrice: Money?,
    val rows: List<ReportRow>, val schedules: List<Schedule>, val documentCount: Int,
    val documentTitles: List<String> = emptyList(), val photoBytes: ByteArray? = null,
    val distanceUnit:DistanceUnit=DistanceUnit.MI
) {
    // Derive summaries from included rows so filtering or copying cannot leave a stale total.
    val totals: Map<String,BigDecimal> get() = rows.filter {it.category in Calculations.spendingKinds && it.cost!=null}.groupBy {it.cost!!.currency}.mapValues {(_,rows) -> rows.sumOf {it.cost!!.amount}}
}
object ReportBuilder {
    const val disclosure = "This report contains records entered or imported by the vehicle owner. It is not an independently verified vehicle history, mechanical inspection, or roadworthiness certificate."
    fun snapshot(vehicle: Vehicle, entries: List<LogEntry>, schedules: List<Schedule>, documents: List<Attachment>, options: ReportOptions, generated: LocalDate): ReportSnapshot {
        val selected = entries.filter { it.vehicleId == vehicle.id && it.kind in options.sections }.sortedWith(compareBy<LogEntry> { it.date }.thenBy { it.createdAt }.thenBy { it.id })
        val ids=selected.map {it.id}.toSet()
        val evidence=if(options.documentIndex) documents.filter {it.vehicleId==vehicle.id && (it.entryId==null || it.entryId in ids)}.sortedWith(compareBy<Attachment> {it.name}.thenBy {it.id}) else emptyList()
        val refs=evidence.mapIndexed {index,doc -> doc.id to "D"+(index+1).toString().padStart(3,'0')}.toMap()
        return ReportSnapshot(
            vehicle = listOf(vehicle.name, vehicle.make, vehicle.model).filter { it.isNotBlank() }.joinToString(" · "),
            year = vehicle.year, ownership = vehicle.purchased.ifBlank { "—" } + " / " + vehicle.sold.ifBlank { "—" }, generated = generated.toString(),
            registration = vehicle.registration.takeIf { options.registration && it.isNotBlank() }, vin = vehicle.vin.takeIf { options.vin && it.isNotBlank() },
            purchasePrice = vehicle.purchasePrice.takeIf { options.purchasePrice && it.isNotBlank() }?.let { Money(it.toBigDecimal(), vehicle.currency) },
            rows = selected.map { row -> ReportRow(row.date, row.kind, row.title, row.odometer.takeIf(String::isNotBlank)?.let { "$it ${row.unit.name.lowercase()}" }, row.amount.takeIf { options.amounts && it.isNotBlank() }?.let { Money(it.toBigDecimal(), row.currency) },row.correctionReason.isNotBlank(),
                work=row.workDetails,provider=row.provider.takeIf {options.providers && it.isNotBlank()},invoice=row.invoice.takeIf {options.invoices && it.isNotBlank()},
                evidence=evidence.filter {it.entryId==row.id}.map {refs.getValue(it.id)},
                details=buildMap {
                    if(row.kind in setOf(RecordKind.SERVICE,RecordKind.REPAIR,RecordKind.PARTS,RecordKind.TYRE,RecordKind.QUOTE)) put("parts_description",row.partsDescription)
                    if(row.kind in setOf(RecordKind.INSURANCE,RecordKind.TAX,RecordKind.INSPECTION,RecordKind.WARRANTY)) put("expiry_date",row.expires)
                    if(row.kind==RecordKind.INSPECTION) {put("inspection_result",row.result);put("advisories",row.advisories)}
                    if(row.kind==RecordKind.TYRE) {put("tyre_position",row.position);put("tread_depth",row.tread);put("tyre_pressure",row.pressure)}
                    if(row.kind in setOf(RecordKind.WARRANTY,RecordKind.REPAIR,RecordKind.PARTS,RecordKind.TYRE,RecordKind.QUOTE)) put("warranty_terms",row.warrantyTerms)
                }.filterValues {it.isNotBlank()},
                breakdown=if(options.amounts) mapOf("labour_cost" to row.labour,"parts_cost" to row.partsCost,"tax_cost" to row.tax).filterValues {it.isNotBlank()}.mapValues {Money(it.value.toBigDecimal(),row.currency)} else emptyMap()) },
            schedules = if (options.schedules) schedules.filter { it.vehicleId == vehicle.id } else emptyList(),
            documentCount = evidence.size,
            documentTitles = evidence.map { "[${refs.getValue(it.id)}] ${it.name} · ${it.mime}" },
            distanceUnit = vehicle.unit
        )
    }
}
