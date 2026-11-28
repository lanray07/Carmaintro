package com.carmaintro.app

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource as s
import androidx.compose.ui.unit.dp
import java.math.BigDecimal
import java.time.LocalDate

object MaintenanceRules {
    fun next(schedule:Schedule,entry:LogEntry):Schedule? {
        val months=schedule.months.toIntOrNull()
        val distance=schedule.distance.toBigDecimalOrNull()
        require(months==null || months in 1..120)
        require(distance==null || distance.signum()>0)
        if(months==null && distance==null) return null
        require(distance==null || entry.odometer.isNotBlank())
        return schedule.copy(lastDate=entry.date,lastMileage=entry.odometer,
            dueDate=months?.let {LocalDate.parse(entry.date).plusMonths(it.toLong()).toString()}.orEmpty(),
            dueMileage=distance?.let {(entry.odometer.toBigDecimal()+it).toPlainString()}.orEmpty())
    }
}
object RecordRules {
    fun validateChronology(entry:LogEntry,others:List<LogEntry>) {
        require(entry.title.isNotBlank() && !LocalDate.parse(entry.date).isAfter(LocalDate.now()))
        if(entry.amount.isNotBlank()) Money(entry.amount.toBigDecimal(),entry.currency)
        if(entry.odometer.isNotBlank()) {
            val reading=Calculations.km(entry.odometer.toBigDecimal(),entry.unit);require(reading.signum()>=0)
            val mismatch=others.filter {it.id!=entry.id && it.odometer.isNotBlank() && it.correctionReason.isBlank()}.any {
                val previous=it.date<entry.date || (it.date==entry.date && it.createdAt<entry.createdAt)
                val value=Calculations.km(it.odometer.toBigDecimal(),it.unit)
                (previous && value>reading) || (!previous && value<reading)
            }
            require(!mismatch || entry.correctionReason.isNotBlank())
        } else require(entry.kind!=RecordKind.ODOMETER)
        if(entry.kind in setOf(RecordKind.FUEL,RecordKind.CHARGING)) require(entry.quantity.toBigDecimalOrNull()?.signum()==1)
    }
    fun normalize(entry:LogEntry):LogEntry {
        require(entry.workDetails.length<=12000 && entry.provider.length<=200 && entry.invoice.length<=200)
        fun amount(text:String)=if(text.isBlank()) "" else decimalInput(text).toPlainString().also {Money(it.toBigDecimal(),entry.currency)}
        val labour=amount(entry.labour);val parts=amount(entry.partsCost);val tax=amount(entry.tax)
        val components=listOf(labour,parts,tax)
        val total=if(components.any {it.isNotBlank()}) components.filter {it.isNotBlank()}.sumOf {it.toBigDecimal()}.toPlainString() else entry.amount
        require(entry.amount.isBlank() || components.all {it.isBlank()} || entry.amount.toBigDecimal().compareTo(total.toBigDecimal())==0)
        if(entry.expires.isNotBlank()) require(!LocalDate.parse(entry.expires).isBefore(LocalDate.parse(entry.date)))
        if(entry.tread.isNotBlank()) require(decimalInput(entry.tread).signum()>=0)
        if(entry.pressure.isNotBlank()) require(decimalInput(entry.pressure).signum()>0)
        return entry.copy(labour=labour,partsCost=parts,tax=tax,amount=total,
            tread=entry.tread.takeIf {it.isNotBlank()}?.let {decimalInput(it).toPlainString()}.orEmpty(),
            pressure=entry.pressure.takeIf {it.isNotBlank()}?.let {decimalInput(it).toPlainString()}.orEmpty())
    }
}
@Composable internal fun WorkflowField(label:Int,value:String,onChange:(String)->Unit,multiline:Boolean=false) {
    OutlinedTextField(value,onValueChange=onChange,label={Text(s(label))},modifier=Modifier.fillMaxWidth(),singleLine=!multiline,minLines=if(multiline) 3 else 1)
}
@Composable internal fun EntryDetailsEditor(kind:RecordKind,value:LogEntry,change:(LogEntry)->Unit) {
    WorkflowField(R.string.work_details,value.workDetails,{change(value.copy(workDetails=it))},true)
    if(kind!=RecordKind.ODOMETER) {
        WorkflowField(R.string.provider_name,value.provider,{change(value.copy(provider=it))})
        WorkflowField(R.string.invoice_reference,value.invoice,{change(value.copy(invoice=it))})
    }
    if(kind in setOf(RecordKind.SERVICE,RecordKind.REPAIR,RecordKind.PARTS,RecordKind.TYRE,RecordKind.QUOTE)) {
        WorkflowField(R.string.parts_description,value.partsDescription,{change(value.copy(partsDescription=it))},true)
        WorkflowField(R.string.labour_cost,value.labour,{change(value.copy(labour=it))})
        WorkflowField(R.string.parts_cost,value.partsCost,{change(value.copy(partsCost=it))})
        WorkflowField(R.string.tax_cost,value.tax,{change(value.copy(tax=it))})
        Text(s(R.string.component_total_note),style=MaterialTheme.typography.bodySmall)
    }
    if(kind in setOf(RecordKind.INSURANCE,RecordKind.TAX,RecordKind.INSPECTION,RecordKind.WARRANTY)) WorkflowField(R.string.expiry_date,value.expires,{change(value.copy(expires=it))})
    if(kind==RecordKind.INSPECTION) {
        var menu by remember {mutableStateOf(false)}
        OutlinedButton(onClick={menu=true}) {Text(s(when(value.result) {"PASSED" -> R.string.result_passed;"FAILED" -> R.string.result_failed;else -> R.string.result_unrecorded}))}
        DropdownMenu(expanded=menu,onDismissRequest={menu=false}) {listOf("" to R.string.result_unrecorded,"PASSED" to R.string.result_passed,"FAILED" to R.string.result_failed).forEach { (result,label) -> DropdownMenuItem(text={Text(s(label))},onClick={change(value.copy(result=result));menu=false})}}
        WorkflowField(R.string.advisories,value.advisories,{change(value.copy(advisories=it))},true)
    }
    if(kind==RecordKind.TYRE) {
        WorkflowField(R.string.tyre_position,value.position,{change(value.copy(position=it))})
        WorkflowField(R.string.tread_depth,value.tread,{change(value.copy(tread=it))})
        WorkflowField(R.string.tyre_pressure,value.pressure,{change(value.copy(pressure=it))})
        Text(s(R.string.tyre_observation_note),style=MaterialTheme.typography.bodySmall)
    }
    if(kind in setOf(RecordKind.WARRANTY,RecordKind.REPAIR,RecordKind.PARTS,RecordKind.TYRE,RecordKind.QUOTE)) WorkflowField(R.string.warranty_terms,value.warrantyTerms,{change(value.copy(warrantyTerms=it))},true)
}

@Composable internal fun QuoteComparison(entries:List<LogEntry>) {
    val context=androidx.compose.ui.platform.LocalContext.current
    entries.filter {it.kind==RecordKind.QUOTE && it.amount.isNotBlank()}.groupBy {it.currency}.forEach { (currency,quotes) ->
        if(quotes.size>=2) {
            val sorted=quotes.sortedBy {it.amount.toBigDecimal()}
            Card(Modifier.fillMaxWidth()) {Column(Modifier.padding(20.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                Text(s(R.string.quote_price_difference)+": "+formattedMoney(sorted.last().amount.toBigDecimal()-sorted.first().amount.toBigDecimal(),currency),style=MaterialTheme.typography.titleLarge)
                sorted.forEach { row -> Text(row.provider.ifBlank {row.title},style=MaterialTheme.typography.titleMedium);Text(formattedMoney(row.amount.toBigDecimal(),currency));Text(row.workDetails.ifBlank {context.getString(R.string.scope_missing)});if(row.partsDescription.isNotBlank()) Text(row.partsDescription);Text(row.warrantyTerms.ifBlank {context.getString(R.string.warranty_missing)} ) }
                Text(s(R.string.quote_note),style=MaterialTheme.typography.bodySmall)
            }}
        }
    }
}
@Composable internal fun OwnershipSummary(vehicle:Vehicle,entries:List<LogEntry>) {
    if(vehicle.purchasePrice.isNotBlank() && vehicle.estimatedValue.isNotBlank()) {
        val running=Calculations.total(entries)[vehicle.currency] ?: BigDecimal.ZERO
        val depreciation=Calculations.depreciation(vehicle.purchasePrice.toBigDecimal(),vehicle.estimatedValue.toBigDecimal())
        val interest=vehicle.financeInterest.toBigDecimalOrNull() ?: BigDecimal.ZERO
        Card(Modifier.fillMaxWidth()) {Column(Modifier.padding(20.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Text(s(R.string.ownership_estimate),style=MaterialTheme.typography.titleLarge)
            Text(s(R.string.depreciation_estimate)+": "+formattedMoney(depreciation,vehicle.currency))
            Text(s(R.string.finance_interest)+": "+formattedMoney(interest,vehicle.currency))
            Text(s(R.string.economic_cost)+": "+formattedMoney(Calculations.economicCost(running,interest,depreciation),vehicle.currency))
            Text(s(R.string.ownership_estimate_note),style=MaterialTheme.typography.bodySmall)
        }}
    }
}
@Composable internal fun DocumentMetadataDialog(item:Attachment,entries:List<LogEntry>,onDismiss:()->Unit,onSave:(Attachment)->Unit) {
    var name by remember {mutableStateOf(item.name)}
    var linked by remember {mutableStateOf(item.entryId)}
    var expanded by remember {mutableStateOf(false)}
    val rows=entries.filter {it.vehicleId==item.vehicleId}
    AlertDialog(onDismissRequest=onDismiss,title={Text(s(R.string.document_details))},text={Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
        WorkflowField(R.string.document_name,name,{name=it})
        OutlinedButton(onClick={expanded=true}) {Text(rows.find {it.id==linked}?.title ?: s(R.string.unlinked_document))}
        DropdownMenu(expanded=expanded,onDismissRequest={expanded=false}) {
            DropdownMenuItem(text={Text(s(R.string.unlinked_document))},onClick={linked=null;expanded=false})
            rows.forEach {row -> DropdownMenuItem(text={Text(row.date+" · "+row.title)},onClick={linked=row.id;expanded=false})}
        }
        Text(s(R.string.evidence_privacy_note),style=MaterialTheme.typography.bodySmall)
    }},confirmButton={Button(enabled=name.isNotBlank() && name.length<=200,onClick={onSave(item.copy(name=name.trim(),entryId=linked))}) {Text(s(R.string.save))}},dismissButton={TextButton(onClick=onDismiss) {Text(s(R.string.cancel))}})
}
