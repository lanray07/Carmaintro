package com.carmaintro.app

import android.content.Context
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import java.io.File
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.*

/** Only the explicitly filtered snapshot reaches the renderer. No DAO or private fields here. */
class ReportPdf(private val context: Context, private val locale: Locale = Locale.getDefault()) {
    private val navy = Color.rgb(23,43,66)
    private val teal = Color.rgb(28,112,96)
    private val muted = Color.rgb(80,94,108)
    private val pdf = PdfDocument()
    private var page: PdfDocument.Page? = null
    private var y = 0f
    private var number = 0
    private val pageText=mutableListOf<StringBuilder>()
    private val canvas get() = page!!.canvas
    private fun date(value: String) = runCatching { LocalDate.parse(value).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)) }.getOrDefault(value)
    private fun label(id: Int) = context.getString(id)
    private fun money(value: Money): String = formattedMoney(value.amount,value.currency,locale)
    private fun layout(text: String, size: Float, color: Int = navy, bold: Boolean = false, width: Int = 491): StaticLayout {
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { textSize = size; this.color = color; typeface = if (bold) Typeface.create("sans-serif", Typeface.BOLD) else Typeface.create("sans-serif", Typeface.NORMAL) }
        return StaticLayout.Builder.obtain(text, 0, text.length, paint, width).setAlignment(Layout.Alignment.ALIGN_NORMAL).setIncludePad(false).setLineSpacing(2f, 1f).build()
    }
    private fun newPage() {
        page?.let { finishPage() }
        number++
        pageText.add(StringBuilder())
        page = pdf.startPage(PdfDocument.PageInfo.Builder(595,842,number).create())
        canvas.drawColor(Color.WHITE)
        canvas.drawRect(0f,0f,595f,6f,Paint().apply { color = teal })
        drawAt("CARMAINTRO",52f,27f,14f,navy,true)
        drawAt(label(R.string.report_title),52f,49f,9f,muted)
        y = 88f
    }
    private fun drawAt(text: String, x: Float, top: Float, size: Float, color: Int, bold: Boolean = false, width: Int = 491) {
        pageText.last().append(text).append('\n')
        val block = layout(text,size,color,bold,width)
        canvas.save(); canvas.translate(x,top); block.draw(canvas); canvas.restore()
    }
    private fun finishPage() {
        canvas.drawLine(52f,759f,543f,759f,Paint().apply { color = Color.LTGRAY; strokeWidth = 0.5f })
        var footerSize=7.5f
        while(layout(label(R.string.report_disclosure),footerSize,width=440).height>58 && footerSize>6f) footerSize-=0.25f
        require(layout(label(R.string.report_disclosure),footerSize,width=440).height<=58)
        drawAt(label(R.string.report_disclosure),52f,768f,footerSize,muted,width=440)
        drawAt(NumberFormat.getIntegerInstance(locale).format(number),515f,810f,9f,muted,width=28)
        pdf.finishPage(page!!); page = null
    }
    private fun text(value: String, size: Float = 11f, color: Int = navy, bold: Boolean = false, gap: Float = 10f) {
        // Split by layout lines across pages, preserving arbitrary long owner-entered descriptions.
        val block = layout(value,size,color,bold)
        var firstLine = 0
        while (firstLine < block.lineCount) {
            if (y + block.getLineBottom(firstLine) - block.getLineTop(firstLine) > 735) newPage()
            var lastLine = firstLine
            val offset = block.getLineTop(firstLine)
            while (lastLine + 1 < block.lineCount && y + block.getLineBottom(lastLine + 1) - offset <= 735) lastLine++
            val height = block.getLineBottom(lastLine) - offset
            pageText.last().append(value.substring(block.getLineStart(firstLine),block.getLineEnd(lastLine))).append('\n')
            canvas.save(); canvas.clipRect(52f,y,543f,y+height); canvas.translate(52f,y-offset); block.draw(canvas); canvas.restore()
            y += height + gap
            firstLine = lastLine + 1
            if (firstLine < block.lineCount) newPage()
        }
    }
    private fun heading(value: String) {
        if (y > 655) newPage()
        y += 12
        text(value,16f,teal,true,14f)
    }
    fun generate(snapshot: ReportSnapshot, output: File): File {
        try {
            newPage()
            text(label(R.string.report_kicker),10f,teal,true,18f)
            text(snapshot.vehicle,30f,navy,true,16f)
            if (snapshot.year.isNotBlank()) text(snapshot.year,14f,muted)
            text(label(R.string.generated) + " " + date(snapshot.generated),10f,muted)
            snapshot.photoBytes?.let { bytes ->
                requireNotNull(VehicleImages.decode(bytes,1400)).let { image ->
                    if(y+200>735) newPage()
                    val scale=minOf(491f/image.width,175f/image.height)
                    canvas.drawBitmap(image,null,RectF(52f,y,52f+image.width*scale,y+image.height*scale),Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
                    y+=image.height*scale+10
                    text(label(R.string.photo_source),8f,muted)
                    image.recycle()
                }
            }
            heading(label(R.string.overview))
            text(label(R.string.ownership) + ": " + snapshot.ownership.split(" / ").joinToString(" / ",transform=::date))
            snapshot.registration?.let { text(label(R.string.registration) + ": $it") }
            snapshot.vin?.let { text(label(R.string.vin) + ": $it") }
            snapshot.purchasePrice?.let { text(label(R.string.purchase_price) + ": " + money(it)) }
            heading(label(R.string.record_summary))
            text(context.resources.getQuantityString(R.plurals.record_count,snapshot.rows.size,snapshot.rows.size),22f,navy,true)
            val dates = snapshot.rows.map { it.date }.sorted()
            if (dates.isNotEmpty()) text(date(dates.first()) + " — " + date(dates.last()),11f,muted)
            snapshot.rows.groupingBy { it.category }.eachCount().toSortedMap(compareBy { it.name }).forEach { (kind,count) ->
                text(label(kindLabel(kind))+"     "+NumberFormat.getIntegerInstance(locale).format(count),11f,navy,gap=7f)
            }
            text(context.getString(R.string.mileage_coverage,snapshot.rows.count { it.mileage!=null },snapshot.rows.size),10f,muted)
            text(label(R.string.report_source),11f,muted)
            text(label(R.string.redaction_notice),10f,muted)
            newPage()
            heading(label(R.string.timeline))
            if (snapshot.rows.isEmpty()) text(label(R.string.no_records))
            snapshot.rows.forEachIndexed { index,row ->
                if (y > 640) newPage()
                val kind = label(kindLabel(row.category))
                text("${index+1}.  ${date(row.date)}  ·  $kind",10f,teal,true,6f)
                text(row.title,13f,navy,true,6f)
                if(row.work.isNotBlank()) text(row.work,11f,navy,gap=8f)
                row.provider?.let {text(label(R.string.provider_name)+": $it",10f,muted,gap=6f)}
                row.invoice?.let {text(label(R.string.invoice_reference)+": $it",10f,muted,gap=6f)}
                row.details.forEach { (key,value) ->
                    val shown=if(key=="inspection_result") label(when(value) {"PASSED" -> R.string.result_passed;"FAILED" -> R.string.result_failed;else -> R.string.result_unrecorded}) else if(key=="expiry_date") date(value) else value
                    text(label(reportFieldLabel(key))+": $shown",10f,muted,gap=6f)
                }
                row.mileage?.let { value ->
                    val reading=value.substringBeforeLast(' ').toBigDecimalOrNull()?.let {NumberFormat.getNumberInstance(locale).format(it)} ?: value.substringBeforeLast(' ')
                    text(label(R.string.odometer) + ": $reading "+value.substringAfterLast(' '),10f,muted, gap=6f)
                }
                if (row.correctedOdometer) text(label(R.string.correction_noted),9f,muted,gap=6f)
                row.cost?.let { text(money(it),11f,navy,gap=6f) }
                row.breakdown.forEach {(key,cost) -> text(label(reportFieldLabel(key))+": "+money(cost),9f,muted,gap=4f)}
                if(row.evidence.isNotEmpty()) text(label(R.string.evidence_references)+": "+row.evidence.joinToString(", "),9f,teal,gap=6f)
                text(label(R.string.owner_recorded),8f,muted,gap=14f)
            }
            if (snapshot.schedules.isNotEmpty()) {
                heading(label(R.string.schedules))
                snapshot.schedules.forEach { schedule ->
                    text(schedule.title,12f,navy,true)
                    val mileage=schedule.dueMileage.takeIf {it.isNotBlank()}?.let {
                        label(R.string.odometer)+": "+NumberFormat.getNumberInstance(locale).format(it.toBigDecimal())+" "+snapshot.distanceUnit.name.lowercase(Locale.ROOT)
                    }
                    text(listOf(schedule.dueDate.takeIf {it.isNotBlank()}?.let(::date),mileage).filterNotNull().joinToString(" · ").ifBlank {label(R.string.unconfigured)},10f,muted)
                }
            }
            if (snapshot.totals.isNotEmpty()) {
                heading(label(R.string.recorded_costs))
                text(label(R.string.cost_scope),10f,muted)
                snapshot.totals.toSortedMap().forEach { (currency,amount) -> text(money(Money(amount,currency)),19f,navy,true) }
            }
            if (snapshot.documentCount > 0) {
                // Keep the section heading, first reference and its privacy notice together.
                if(y>560) newPage()
                heading(label(R.string.documents))
                text(context.resources.getQuantityString(R.plurals.supporting_document_count,snapshot.documentCount,snapshot.documentCount))
                snapshot.documentTitles.forEachIndexed { index,title -> text("${index+1}. $title",10f,navy) }
                text(label(R.string.document_privacy),10f,muted)
            }
            finishPage()
            output.parentFile?.mkdirs()
            output.outputStream().use(pdf::writeTo)
            ReportPageText.write(output,pageText.map {it.toString()})
            return output
        } finally { pdf.close() }
    }
}
fun reportFieldLabel(key:String):Int=when(key) {
    "parts_description" -> R.string.parts_description;"expiry_date" -> R.string.expiry_date
    "inspection_result" -> R.string.inspection_result;"advisories" -> R.string.advisories
    "tyre_position" -> R.string.tyre_position;"tread_depth" -> R.string.tread_depth
    "tyre_pressure" -> R.string.tyre_pressure;"warranty_terms" -> R.string.warranty_terms
    "labour_cost" -> R.string.labour_cost;"parts_cost" -> R.string.parts_cost;"tax_cost" -> R.string.tax_cost
    else -> R.string.work_details
}
fun kindLabel(kind: RecordKind): Int = when(kind) {
    RecordKind.SERVICE -> R.string.service; RecordKind.REPAIR -> R.string.repair
    RecordKind.PARTS -> R.string.parts
    RecordKind.FUEL -> R.string.fuel; RecordKind.CHARGING -> R.string.charging
    RecordKind.INSURANCE -> R.string.insurance; RecordKind.TAX -> R.string.tax
    RecordKind.OTHER -> R.string.other; RecordKind.INSPECTION -> R.string.inspection
    RecordKind.TYRE -> R.string.tyre; RecordKind.WARRANTY -> R.string.warranty
    RecordKind.QUOTE -> R.string.quote; RecordKind.ODOMETER -> R.string.odometer
}
