package com.carmaintro.app

import android.app.Application
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.Saver
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource as s
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.math.BigDecimal
import java.text.NumberFormat
import java.time.LocalDate
import java.util.*

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(base:Context) {
        val prefs = base.getSharedPreferences("preferences",MODE_PRIVATE)
        val language = prefs.getString("language","").orEmpty()
        val locale=if(language.isNotEmpty()) Locale.forLanguageTag(language) else android.content.res.Resources.getSystem().configuration.locales[0]
        Locale.setDefault(locale)
        val config = android.content.res.Configuration(base.resources.configuration)
        config.setLocale(locale); config.setLayoutDirection(locale)
        super.attachBaseContext(base.createConfigurationContext(config))
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AmazonPurchases.get(applicationContext).start()
        // Remove expired exports and any decrypted document cache left by an interrupted preview.
        File(cacheDir,"reports").listFiles()?.filter { it.name.startsWith("document-") || System.currentTimeMillis()-it.lastModified()>24*60*60*1000 }?.forEach { it.delete() }
        cacheDir.listFiles()?.filter {it.name.startsWith("restore-")}?.forEach {it.delete()}
        setContent { Carmaintro() }
    }
    override fun onResume() {super.onResume();AmazonPurchases.get(applicationContext).refresh()}
}
data class GarageState(val vehicles: List<Vehicle> = emptyList(), val entries: List<LogEntry> = emptyList(), val schedules: List<Schedule> = emptyList(), val documents: List<Attachment> = emptyList())
class GarageModel(app: Application) : AndroidViewModel(app) {
    val dao = GarageDatabase.get(app).dao()
    val state = combine(dao.vehicles(),dao.entries(),dao.schedules(),dao.attachments()) { vehicles,entries,schedules,documents -> GarageState(vehicles,entries,schedules,documents) }.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),GarageState())
    var error by mutableStateOf(false)
    fun run(action: suspend () -> Unit) { viewModelScope.launch { try { action() } catch(_: Exception) { error = true } } }
}
private val Navy = Color(0xFF172B42)
private val Teal = Color(0xFF196E60)
private val Ivory = Color(0xFFFAF8F3)
private fun money(amount: BigDecimal, currency: String): String = formattedMoney(amount,currency)
private fun displayDate(value:String)=runCatching {LocalDate.parse(value).format(java.time.format.DateTimeFormatter.ofLocalizedDate(java.time.format.FormatStyle.MEDIUM))}.getOrDefault(value)
private fun latestReading(entries:List<LogEntry>)=entries.filter {it.odometer.isNotBlank()}.maxWithOrNull(compareBy<LogEntry> {it.date}.thenBy {it.createdAt})

@Composable fun Carmaintro(model: GarageModel = viewModel()) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("preferences",0) }
    val purchases=remember(context) {AmazonPurchases.get(context)}
    var premiumRequired by rememberSaveable {mutableStateOf(false)}
    var dark by remember { mutableStateOf(prefs.getBoolean("dark",false)) }
    var reminders by remember {mutableStateOf(prefs.getBoolean("reminders",false))}
    val notificationPermission=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted -> reminders=granted;Reminders.configure(context,granted) }
    val state by model.state.collectAsState()
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    val vehicle = state.vehicles.find { it.id == selectedId } ?: state.vehicles.firstOrNull()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var expensePeriod by remember {mutableIntStateOf(0)}
    var vehicleForm by remember { mutableStateOf(false) }
    var vehicleSaving by remember {mutableStateOf(false)}
    var editingVehicle by remember { mutableStateOf<Vehicle?>(null) }
    var entryForm by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<LogEntry?>(null) }
    var scheduleForm by remember { mutableStateOf(false) }
    var editingSchedule by remember {mutableStateOf<Schedule?>(null)}
    var completing by remember {mutableStateOf<Schedule?>(null)}
    var saleForm by remember {mutableStateOf(false)}
    var reportOptions by rememberSaveable { mutableStateOf(false) }
    var previewName by rememberSaveable { mutableStateOf<String?>(null) }
    // Save only a generated basename; never restore an arbitrary path or decrypted document.
    val preview=previewName?.takeIf {it.matches(Regex("[0-9a-fA-F-]{36}\\.pdf"))}?.let {File(context.cacheDir,"reports/$it")}?.takeIf {it.isFile}
    var busy by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val backupOperation=remember {BackupOperationState()}
    val entries = state.entries.filter { it.vehicleId == vehicle?.id }
    val today=LocalDate.now()
    val periodStart=when(expensePeriod) {1 -> today.withDayOfMonth(1);2 -> today.minusMonths(1).withDayOfMonth(1);3 -> today.withDayOfYear(1);else -> LocalDate.MIN}
    val periodEnd=if(expensePeriod==2) today.withDayOfMonth(1).minusDays(1) else today
    val expenseEntries=entries.filter {LocalDate.parse(it.date) in periodStart..periodEnd}
    val schedules = state.schedules.filter { it.vehicleId == vehicle?.id }
    val labels = listOf(R.string.dashboard,R.string.maintenance,R.string.expenses,R.string.garage,R.string.more)
    val icons = listOf(AppIcons.Dashboard,Icons.Outlined.Build,AppIcons.Cost,AppIcons.Car,Icons.Outlined.MoreVert)
    MaterialTheme(colorScheme = if (dark) darkColorScheme(primary=Color(0xFF83D5C3),secondary=Color(0xFFDBC28B),secondaryContainer=Color(0xFF244C43),surfaceContainerHighest=Color(0xFF25333B)) else lightColorScheme(primary=Teal,secondary=Navy,secondaryContainer=Color(0xFFE1F4ED),onSecondaryContainer=Navy,background=Ivory,surface=Ivory,surfaceContainer=Color(0xFFF1F1EB),surfaceContainerHigh=Color(0xFFECEFE9),surfaceContainerHighest=Color(0xFFECEFE9),surfaceVariant=Color(0xFFECEFE9),onSurfaceVariant=Color(0xFF4C5B61)), typography=Typography()) {
        Surface(Modifier.fillMaxSize()) {
            BoxWithConstraints {
                val wide = maxWidth >= 700.dp
                Row(Modifier.fillMaxSize()) {
                    if(wide) NavigationRail(modifier=Modifier.width(112.dp)) {
                        Spacer(Modifier.height(24.dp))
                        Icon(AppIcons.Car,contentDescription=s(R.string.app_name),tint=MaterialTheme.colorScheme.primary,modifier=Modifier.size(36.dp))
                        Spacer(Modifier.height(32.dp))
                        labels.forEachIndexed { index,label -> NavigationRailItem(selected=tab==index,onClick={tab=index},icon={Icon(icons[index],null)},label={Text(s(label),modifier=Modifier.width(100.dp),maxLines=3,textAlign=androidx.compose.ui.text.style.TextAlign.Center)}) }
                    }
                    Scaffold(bottomBar = { if(!wide) NavigationBar { labels.forEachIndexed { index,label -> NavigationBarItem(selected=tab==index,onClick={tab=index},icon={Icon(icons[index],null)},label={Text(s(label),maxLines=2,textAlign=androidx.compose.ui.text.style.TextAlign.Center)}) } } }) { padding ->
                        LazyColumn(Modifier.padding(padding).fillMaxSize(),contentPadding=PaddingValues(if(wide) 32.dp else 20.dp),verticalArrangement=Arrangement.spacedBy(18.dp)) {
                            item {
                                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween) {
                                    Column { Text("CARMAINTRO",style=MaterialTheme.typography.labelLarge,color=MaterialTheme.colorScheme.primary,letterSpacing=androidx.compose.ui.unit.TextUnit.Unspecified); Text(s(labels[tab]),style=MaterialTheme.typography.headlineLarge,fontWeight=FontWeight.SemiBold) }
                                    FilledTonalIconButton(onClick={if(PremiumPolicy.allows(PremiumAction.ADD_VEHICLE,purchases.state.value.premium,state.vehicles.size)) {editingVehicle=null;vehicleForm=true} else premiumRequired=true}) { Icon(Icons.Outlined.Add, s(R.string.add_vehicle)) }
                                }
                            }
                            if(state.vehicles.isEmpty()) item {
                                FeatureCard(s(R.string.welcome),s(R.string.welcome_body),AppIcons.Car)
                                Spacer(Modifier.height(20.dp))
                                Button(onClick={editingVehicle=null;vehicleForm=true}) { Text(s(R.string.add_vehicle)) }
                            }
                            if(vehicle != null && tab != 4) item {
                                var expanded by remember { mutableStateOf(false) }
                                Box(Modifier.fillMaxWidth()) {
                                OutlinedButton(onClick={expanded=true},modifier=Modifier.fillMaxWidth()) { Icon(AppIcons.Car,null); Spacer(Modifier.width(12.dp)); Text(vehicle.name + if(vehicle.archived) " · " + s(R.string.archived) else ""); Icon(Icons.Outlined.KeyboardArrowDown,null) }
                                DropdownMenu(expanded=expanded,onDismissRequest={expanded=false}) { state.vehicles.forEach { v -> DropdownMenuItem(text={Text(v.name)},onClick={selectedId=v.id; expanded=false}) } }
                                }
                            }
                            when(tab) {
                                0 -> if(vehicle != null) {
                                    item {
                                        Row(horizontalArrangement=Arrangement.spacedBy(20.dp)) {
                                        Card(modifier=if(wide) Modifier.weight(1f) else Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=if(dark) Color(0xFF203E39) else Color(0xFFE1F4ED)),shape=RoundedCornerShape(24.dp)) {
                                            Column(Modifier.padding(24.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                                                Text(s(R.string.report_kicker),style=MaterialTheme.typography.labelSmall)
                                                Text(s(R.string.resale_intro),style=MaterialTheme.typography.headlineMedium,fontWeight=FontWeight.Medium)
                                                Button(onClick={reportOptions=true}) { Icon(AppIcons.Document,null); Spacer(Modifier.width(8.dp)); Text(s(R.string.report_cta)) }
                                            }
                                        }
                                        if(wide) Column(Modifier.weight(0.8f)) { CostSummary(entries) }
                                        }
                                    }
                                    item {
                                        val latest=latestReading(entries)
                                        Metric(s(R.string.latest_mileage),latest?.let { "${it.odometer.toBigDecimalOrNull()?.let { reading -> NumberFormat.getNumberInstance().format(reading) } ?: it.odometer} ${it.unit.name.lowercase()}" } ?: s(R.string.unknown))
                                        Spacer(Modifier.height(16.dp))
                                        val overdue=schedules.count { Calculations.due(it,LocalDate.now(),latest?.odometer?.toBigDecimalOrNull())=="overdue" }
                                        Metric(s(R.string.maintenance),if(schedules.isEmpty()) s(R.string.no_schedule) else "$overdue ${s(R.string.overdue)} · ${schedules.size} ${s(R.string.scheduled)}")
                                        Text(s(R.string.status_note),style=MaterialTheme.typography.bodySmall,modifier=Modifier.padding(top=8.dp))
                                    }
                                    if(!wide) item { CostSummary(entries) }
                                    item { Button(onClick={editingEntry=null;entryForm=true},modifier=Modifier.fillMaxWidth()) { Icon(Icons.Outlined.Add,null); Text(s(R.string.add_record)) } }
                                    items(entries.take(5),key={it.id}) { row -> EntryCard(row) { editingEntry=row;entryForm=true } }
                                }
                                1 -> if(vehicle != null) {
                                    item { Row(horizontalArrangement=Arrangement.spacedBy(12.dp)) { Button(onClick={editingEntry=null;entryForm=true}) { Text(s(R.string.add_record)) }; OutlinedButton(onClick={editingSchedule=null;scheduleForm=true}) { Text(s(R.string.add_schedule)) } } }
                                    items(schedules,key={it.id}) { schedule ->
                                        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(18.dp)) { Text(schedule.title,fontWeight=FontWeight.Bold); Text(listOf(schedule.dueDate,schedule.dueMileage).filter { it.isNotBlank() }.joinToString(" · ")); Text(schedule.source,style=MaterialTheme.typography.bodySmall)
                                            TextButton(onClick={if(schedule.sourceEntryId.isNotBlank()) {editingEntry=entries.find {it.id==schedule.sourceEntryId};entryForm=true} else {editingSchedule=schedule;scheduleForm=true}}) {Text(s(R.string.edit_record))}
                                            if(schedule.sourceEntryId.isBlank()) TextButton(onClick={completing=schedule}) {Text(s(R.string.complete_maintenance))}
                                            ConfirmDelete { model.run { model.dao.delete(schedule) } }
                                        } }
                                    }
                                    items(entries.filter { it.kind !in setOf(RecordKind.FUEL,RecordKind.CHARGING,RecordKind.OTHER,RecordKind.QUOTE) },key={it.id}) { row -> EntryCard(row) { editingEntry=row;entryForm=true } }
                                    if(entries.isEmpty()) item { Text(s(R.string.no_records)) }
                                }
                                2 -> if(vehicle != null) {
                                    item {
                                        Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)) {listOf(R.string.lifetime,R.string.this_month,R.string.previous_month,R.string.this_year).forEachIndexed { index,label -> FilterChip(selected=expensePeriod==index,onClick={expensePeriod=index},label={Text(s(label))})}}
                                        CostSummary(expenseEntries,s(listOf(R.string.lifetime,R.string.this_month,R.string.previous_month,R.string.this_year)[expensePeriod]))
                                        if(expensePeriod==2) Calculations.total(expenseEntries).forEach { (currency,total) -> Text(s(R.string.annualised)+": "+money(Calculations.annualised(total),currency),modifier=Modifier.padding(top=8.dp)) }
                                        CostBreakdown(expenseEntries)
                                        OwnershipSummary(vehicle,entries)
                                    }
                                    item { Button(onClick={editingEntry=null;entryForm=true}) { Text(s(R.string.add_record)) } }
                                    item {
                                        val readings=expenseEntries.filter { it.odometer.isNotBlank() }.sortedWith(compareBy<LogEntry> {it.date}.thenBy {it.createdAt})
                                        val distanceKm=if(readings.size>=2 && readings.none { it.correctionReason.isNotBlank() }) Calculations.km(readings.last().odometer.toBigDecimal(),readings.last().unit)-Calculations.km(readings.first().odometer.toBigDecimal(),readings.first().unit) else BigDecimal.ZERO
                                        val distance=if(vehicle.unit==DistanceUnit.MI) distanceKm.divide(Calculations.mileInKm,8,java.math.RoundingMode.HALF_UP) else distanceKm
                                        Text(s(R.string.cost_per_distance),style=MaterialTheme.typography.titleMedium)
                                        if(distance.signum()<=0) Text(s(R.string.distance_unavailable)) else Calculations.total(expenseEntries.filter { it.date>=readings.first().date && it.date<=readings.last().date }).forEach { (currency,total) -> Text(money(Calculations.perDistance(total,distance)!!,currency)+" / ${vehicle.unit.name.lowercase()}");Text(readings.first().date+" — "+readings.last().date,style=MaterialTheme.typography.bodySmall) }
                                        val consumption=Calculations.fullToFull(expenseEntries)
                                        Text(s(R.string.fuel_consumption),modifier=Modifier.padding(top=16.dp),style=MaterialTheme.typography.titleMedium)
                                        Text(consumption.lastOrNull()?.let { NumberFormat.getNumberInstance().format(it) } ?: s(R.string.no_interval))
                                        expenseEntries.filter { it.kind==RecordKind.CHARGING && it.amount.isNotBlank() && it.quantity.toBigDecimalOrNull()?.signum()==1 }.groupBy { it.currency }.forEach { (currency,rows) ->
                                            val rate=Calculations.chargingRate(rows.sumOf { it.amount.toBigDecimal() },rows.sumOf { it.quantity.toBigDecimal() })
                                            if(rate!=null) Text(s(R.string.charging_rate)+": "+money(rate,currency))
                                        }
                                    }
                                    items(expenseEntries.filter { it.kind in Calculations.spendingKinds },key={it.id}) { row -> EntryCard(row) { editingEntry=row;entryForm=true } }
                                }
                                3 -> if(vehicle != null) {
                                    item { FeatureCard(vehicle.name,listOf(vehicle.make,vehicle.model,vehicle.year).filter { it.isNotBlank() }.joinToString(" · "),AppIcons.Car) }
                                    item { Row(horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                                        OutlinedButton(onClick={editingVehicle=vehicle;vehicleForm=true}) { Text(s(R.string.edit_vehicle)) }
                                        OutlinedButton(onClick={model.run { model.dao.save(vehicle.copy(archived=!vehicle.archived)) }}) { Text(s(R.string.archive)) }
                                    }; TextButton(onClick={saleForm=true}) {Text(s(R.string.record_sale))};ConfirmDelete { model.run { state.documents.filter { it.vehicleId==vehicle.id }.forEach { DocumentVault(context).delete(it.id) }; model.dao.delete(vehicle) } } }
                                    item { DocumentPanel(vehicle,state,model) { notice=it } }
                                    item { Text(s(R.string.quotes),style=MaterialTheme.typography.titleLarge); Text(s(R.string.quote_note)) }
                                    item {QuoteComparison(entries)}
                                    items(entries.filter { it.kind==RecordKind.QUOTE },key={it.id}) { row -> EntryCard(row) { editingEntry=row;entryForm=true } }
                                }
                                4 -> {
                                    item {
                                        Text(s(R.string.settings),style=MaterialTheme.typography.titleLarge)
                                        Toggle(s(R.string.dark_mode),dark) { dark=it; prefs.edit().putBoolean("dark",it).apply() }
                                        Toggle(s(R.string.enable_reminders),reminders) { enabled ->
                                            if(enabled && android.os.Build.VERSION.SDK_INT>=33) notificationPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                            else {reminders=enabled;Reminders.configure(context,enabled)}
                                        }
                                        Text(s(R.string.reminder_frequency),style=MaterialTheme.typography.bodySmall)
                                        Text(s(R.string.language),style=MaterialTheme.typography.titleMedium)
                                        var languageMenu by remember {mutableStateOf(false)}
                                        OutlinedButton(onClick={languageMenu=true}) {Text(AppLocales.choices.firstOrNull {it.first==prefs.getString("language","") }?.second ?: s(R.string.system_language))}
                                        DropdownMenu(expanded=languageMenu,onDismissRequest={languageMenu=false}) {
                                            (listOf("" to s(R.string.system_language))+AppLocales.availableChoices).forEach { (code,label) ->
                                                DropdownMenuItem(text={Text(label)},onClick={languageMenu=false;prefs.edit().putString("language",code).apply(); (context as? MainActivity)?.recreate()})
                                            }
                                        }
                                        Text(s(R.string.localisation_note),style=MaterialTheme.typography.bodySmall)
                                    }
                                    item { PremiumPanel() }
                                    item {BackupPanel(backupOperation,scope)}
                                    item { Text(s(R.string.privacy)); TextButton(onClick={if(!openPrivacyPolicy(context)) notice=context.getString(R.string.privacy_policy_unavailable,"banksmi@mail.com")}) {Text(s(R.string.privacy_policy_label))}; Spacer(Modifier.height(12.dp)); Text(s(R.string.read_only_notice)); ConfirmDelete(label=R.string.delete_all,body=R.string.confirm_all) { model.run { model.dao.clearVehicles(); withContext(Dispatchers.IO) { DocumentVault(context).clear(); File(context.cacheDir,"reports").listFiles()?.forEach { it.delete() } } } } }
                                    item { Text(s(R.string.development),style=MaterialTheme.typography.labelMedium) }
                                }
                            }
                        }
                    }
                }
            }
        }
        if(vehicleForm) VehicleForm(editingVehicle,busy=vehicleSaving,unitLocked=state.entries.any { it.vehicleId==editingVehicle?.id } || state.schedules.any {it.vehicleId==editingVehicle?.id},onDismiss={vehicleForm=false},onSave={candidate ->
            vehicleSaving=true
            model.run {
                try {model.dao.saveVehicleWithPolicy(candidate,purchases.state.value.premium);selectedId=candidate.id;vehicleForm=false}
                catch(_:PremiumRequiredException) {vehicleForm=false;premiumRequired=true}
                finally {vehicleSaving=false}
            }
        })
        if(premiumRequired) PremiumRequiredDialog {premiumRequired=false}
        if(entryForm && vehicle!=null) EntryForm(vehicle,editingEntry,entries,onDismiss={entryForm=false},onSave={model.run { model.dao.save(it) };entryForm=false},onDelete={entry -> model.run { model.dao.delete(entry) };entryForm=false})
        if(scheduleForm && vehicle!=null) ScheduleForm(vehicle,editingSchedule,onDismiss={scheduleForm=false}) { model.run { model.dao.save(it) };scheduleForm=false }
        if(completing!=null && vehicle!=null) CompletionForm(vehicle,completing!!,{completing=null}) {row -> val task=completing!!;model.run {model.dao.complete(task,row)};completing=null}
        if(saleForm && vehicle!=null) SaleForm(vehicle,{saleForm=false}) {date -> model.run {model.dao.save(vehicle.copy(sold=date,archived=true))};saleForm=false}
        if(reportOptions && vehicle!=null) ReportOptionsDialog(onDismiss={reportOptions=false},busy=busy) { options,from,to ->
            busy=true
            scope.launch {
                try {
                    val snapshot=ReportBuilder.snapshot(vehicle,entries.filter { (from.isBlank() || it.date>=from) && (to.isBlank() || it.date<=to) },schedules,state.documents,options,LocalDate.now())
                    val file=withContext(Dispatchers.IO) {
                        val photo=if(options.photo && vehicle.photoAttachmentId.isNotBlank()) DocumentVault(context).read(vehicle.photoAttachmentId) else null
                        val target=File(context.cacheDir,"reports/${UUID.randomUUID()}.pdf")
                        ReportPdf(context).generate(snapshot.copy(photoBytes=photo),target)
                        File(target.parentFile,target.nameWithoutExtension+".csv").writeText(ReportCsv.render(snapshot,listOf(context.getString(R.string.date),context.getString(R.string.record_history),context.getString(R.string.title),context.getString(R.string.odometer),context.getString(R.string.amount),context.getString(R.string.currency),context.getString(R.string.work_details),context.getString(R.string.provider_name),context.getString(R.string.invoice_reference),context.getString(R.string.evidence_references))) {context.getString(kindLabel(it))})
                        target
                    }
                    previewName=file.name;reportOptions=false
                } catch(_:Exception) { notice=context.getString(R.string.report_error) } finally { busy=false }
            }
        }
        preview?.let { file -> ReportPreview(file) { previewName=null } }
        if(notice!=null || model.error) AlertDialog(onDismissRequest={notice=null;model.error=false},text={Text(notice ?: s(R.string.validation_error))},confirmButton={TextButton(onClick={notice=null;model.error=false}) { Text(s(R.string.close)) }})
    }
}

@Composable private fun FeatureCard(title: String,body: String,icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Card(Modifier.fillMaxWidth(),shape=RoundedCornerShape(22.dp)) { Column(Modifier.padding(24.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) { Icon(icon,null,modifier=Modifier.size(34.dp),tint=MaterialTheme.colorScheme.primary); Text(title,style=MaterialTheme.typography.headlineSmall); Text(body,style=MaterialTheme.typography.bodyMedium) } }
}
@Composable private fun Metric(label:String,value:String) { Column { Text(label,style=MaterialTheme.typography.labelLarge,color=MaterialTheme.colorScheme.primary); Text(value,style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Medium) } }
@Composable private fun CostSummary(entries:List<LogEntry>,scopeLabel:String?=null) {
    Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(22.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) { Text(s(R.string.running_costs),style=MaterialTheme.typography.titleLarge); Text(scopeLabel ?: s(R.string.lifetime),style=MaterialTheme.typography.labelMedium); val totals=Calculations.total(entries); if(totals.isEmpty()) Text(s(R.string.unknown)) else totals.toSortedMap().forEach { (currency,amount) -> Text(money(amount,currency),style=MaterialTheme.typography.headlineMedium) }; Text(s(R.string.cost_note),style=MaterialTheme.typography.bodySmall) } }
}
@Composable private fun CostBreakdown(entries:List<LogEntry>) {
    entries.filter {it.kind in Calculations.spendingKinds && it.amount.isNotBlank()}.groupBy {it.currency}.forEach { (currency,rows) ->
        val total=rows.sumOf {it.amount.toBigDecimal()}
        Column(Modifier.padding(vertical=16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Text(currency,style=MaterialTheme.typography.titleMedium)
            rows.groupBy {it.kind}.toSortedMap(compareBy {it.name}).forEach { (kind,items) ->
                val amount=items.sumOf {it.amount.toBigDecimal()}
                Row { Text(s(kindLabel(kind)),Modifier.weight(1f));Text(money(amount,currency)) }
                LinearProgressIndicator(progress={if(total.signum()>0) amount.divide(total,6,java.math.RoundingMode.HALF_UP).toFloat() else 0f},modifier=Modifier.fillMaxWidth())
            }
        }
    }
}
@Composable private fun EntryCard(entry:LogEntry,onClick:()->Unit) {
    OutlinedCard(onClick=onClick,modifier=Modifier.fillMaxWidth()) { Row(Modifier.padding(18.dp),horizontalArrangement=Arrangement.spacedBy(14.dp)) { Icon(if(entry.kind==RecordKind.ODOMETER) AppIcons.Speed else AppIcons.Document,null,tint=MaterialTheme.colorScheme.primary); Column(Modifier.weight(1f)) { Text(entry.title,fontWeight=FontWeight.SemiBold); Text(displayDate(entry.date)+" · "+s(kindLabel(entry.kind)),style=MaterialTheme.typography.bodySmall); if(entry.odometer.isNotBlank()) Text("${NumberFormat.getNumberInstance().format(entry.odometer.toBigDecimal())} ${entry.unit.name.lowercase()}",style=MaterialTheme.typography.bodySmall) }; if(entry.amount.isNotBlank()) Text(money(entry.amount.toBigDecimal(),entry.currency),style=MaterialTheme.typography.labelLarge) } }
}
@Composable private fun Toggle(label:String,value:Boolean,change:(Boolean)->Unit) { Row(Modifier.fillMaxWidth().defaultMinSize(minHeight=48.dp),verticalAlignment=Alignment.CenterVertically) { Text(label,Modifier.weight(1f)); Switch(checked=value,onCheckedChange=change,modifier=Modifier.semantics {contentDescription=label}) } }
@Composable private fun ConfirmDelete(label:Int=R.string.delete,body:Int=R.string.confirm_delete,action:()->Unit) {
    var show by remember { mutableStateOf(false) }
    TextButton(onClick={show=true}) { Text(s(label),color=MaterialTheme.colorScheme.error) }
    if(show) AlertDialog(onDismissRequest={show=false},text={Text(s(body))},confirmButton={TextButton(onClick={action();show=false}) { Text(s(R.string.delete)) }},dismissButton={TextButton(onClick={show=false}) { Text(s(R.string.cancel)) }})
}
@Composable private fun Field(label:Int,value:String,change:(String)->Unit) { OutlinedTextField(value,onValueChange=change,label={Text(s(label))},modifier=Modifier.fillMaxWidth(),singleLine=true) }
@Composable private fun Form(title:Int,onDismiss:()->Unit,onSave:()->Unit,busy:Boolean=false,content:@Composable ColumnScope.()->Unit) {
    AlertDialog(onDismissRequest={if(!busy) onDismiss()},title={Text(s(title))},text={Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(10.dp),content=content)},confirmButton={Button(enabled=!busy,onClick=onSave) {if(busy) CircularProgressIndicator(Modifier.size(20.dp)) else Text(s(R.string.save))}},dismissButton={TextButton(enabled=!busy,onClick=onDismiss) {Text(s(R.string.cancel))}})
}
@Composable private fun VehicleForm(existing:Vehicle?,unitLocked:Boolean,busy:Boolean=false,onDismiss:()->Unit,onSave:(Vehicle)->Unit) {
    var profile by remember {mutableStateOf(existing ?: Vehicle(name=""))}
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }; var make by remember { mutableStateOf(existing?.make.orEmpty()) }; var model by remember { mutableStateOf(existing?.model.orEmpty()) }; var year by remember { mutableStateOf(existing?.year.orEmpty()) }
    var registration by remember { mutableStateOf(existing?.registration.orEmpty()) }; var vin by remember { mutableStateOf(existing?.vin.orEmpty()) }; var currency by remember { mutableStateOf(existing?.currency ?: "GBP") }; var unit by remember { mutableStateOf(existing?.unit ?: DistanceUnit.MI) }
    var purchased by remember { mutableStateOf(existing?.purchased.orEmpty()) }; var price by remember { mutableStateOf(existing?.purchasePrice.orEmpty()) }; var error by remember { mutableStateOf(false) }
    Form(if(existing==null) R.string.add_vehicle else R.string.edit_vehicle,onDismiss,{
        try { require(name.isNotBlank()); require(year.isBlank() || year.toInt() in 1886..(LocalDate.now().year+2)); Currency.getInstance(currency); if(purchased.isNotBlank()) LocalDate.parse(purchased); val normalizedPrice=if(price.isBlank()) "" else decimalInput(price).toPlainString(); if(normalizedPrice.isNotBlank()) Money(normalizedPrice.toBigDecimal(),currency)
            fun cost(value:String)=if(value.isBlank()) "" else decimalInput(value).toPlainString().also {Money(it.toBigDecimal(),currency)}
            onSave(profile.copy(name=name.trim(),make=make,model=model,year=year,registration=registration,vin=vin,currency=currency,unit=unit,purchased=purchased,purchasePrice=normalizedPrice,estimatedValue=cost(profile.estimatedValue),financeInterest=cost(profile.financeInterest),financePrincipal=cost(profile.financePrincipal))) } catch(_:Exception) { error=true }
    },busy=busy) {
        Field(R.string.vehicle_name,name) { name=it }; Field(R.string.make,make) { make=it }; Field(R.string.model,model) { model=it }; Field(R.string.year,year) { year=it }; Field(R.string.registration,registration) { registration=it }; Field(R.string.vin,vin) { vin=it }; Field(R.string.currency,currency) { currency=it.uppercase(Locale.ROOT) }
        Row { DistanceUnit.entries.forEach { u -> FilterChip(selected=unit==u,onClick={unit=u},enabled=!unitLocked,label={Text(u.name.lowercase())},modifier=Modifier.padding(end=8.dp)) } }
        Field(R.string.purchased,purchased) { purchased=it }; Field(R.string.purchase_price,price) { price=it }
        WorkflowField(R.string.vehicle_type,profile.vehicleType,{profile=profile.copy(vehicleType=it)})
        WorkflowField(R.string.fuel_type,profile.fuelType,{profile=profile.copy(fuelType=it)})
        WorkflowField(R.string.transmission,profile.transmission,{profile=profile.copy(transmission=it)})
        WorkflowField(R.string.registration_country,profile.country,{profile=profile.copy(country=it)})
        WorkflowField(R.string.estimated_value,profile.estimatedValue,{profile=profile.copy(estimatedValue=it)})
        WorkflowField(R.string.finance_interest,profile.financeInterest,{profile=profile.copy(financeInterest=it)})
        WorkflowField(R.string.finance_principal,profile.financePrincipal,{profile=profile.copy(financePrincipal=it)})
        Text(s(R.string.ownership_estimate_note),style=MaterialTheme.typography.bodySmall)
        if(error) Text(s(R.string.validation_error),color=MaterialTheme.colorScheme.error)
    }
}

@Composable private fun EntryForm(vehicle:Vehicle,existing:LogEntry?,entries:List<LogEntry>,onDismiss:()->Unit,onSave:(LogEntry)->Unit,onDelete:(LogEntry)->Unit) {
    val context=LocalContext.current
    var details by remember {mutableStateOf(existing ?: LogEntry(vehicleId=vehicle.id,kind=RecordKind.SERVICE,date=LocalDate.now().toString(),title=""))}
    var kind by remember { mutableStateOf(existing?.kind ?: RecordKind.SERVICE) }; var title by remember { mutableStateOf(existing?.title.orEmpty()) }; var date by remember { mutableStateOf(existing?.date ?: LocalDate.now().toString()) }
    var amount by remember { mutableStateOf(existing?.amount.orEmpty()) }; var currency by remember { mutableStateOf(existing?.currency ?: vehicle.currency) }; var odometer by remember { mutableStateOf(existing?.odometer.orEmpty()) }; var quantity by remember { mutableStateOf(existing?.quantity.orEmpty()) }
    var full by remember { mutableStateOf(existing?.fullTank ?: false) }; var notes by remember { mutableStateOf(existing?.privateNotes.orEmpty()) }; var reason by remember { mutableStateOf(existing?.correctionReason.orEmpty()) }; var error by remember { mutableStateOf(false) }; var voiceError by remember { mutableStateOf(false) }
    val speech=rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result -> result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.let { title=it } }
    Form(if(existing==null) R.string.add_record else R.string.edit_record,onDismiss,{
        try {
            require(title.isNotBlank() && title.length<=2000); val parsed=LocalDate.parse(date); require(!parsed.isAfter(LocalDate.now())); Currency.getInstance(currency)
            val normalizedAmount=if(amount.isBlank()) "" else decimalInput(amount).toPlainString()
            val normalizedQuantity=if(quantity.isBlank()) "" else decimalInput(quantity).toPlainString()
            val normalizedOdometer=if(odometer.isBlank()) "" else decimalInput(odometer).toPlainString()
            if(normalizedAmount.isNotBlank()) Money(normalizedAmount.toBigDecimal(),currency)
            if(normalizedQuantity.isNotBlank()) require(normalizedQuantity.toBigDecimal().signum()>0)
            if(odometer.isNotBlank()) {
                val reading=normalizedOdometer.toBigDecimal(); require(reading.signum()>=0)
                val others=entries.filter { it.id!=existing?.id && it.odometer.isNotBlank() }
                val createdAt=existing?.createdAt ?: System.currentTimeMillis()
                val inconsistent=others.any { ((it.date<date || (it.date==date && it.createdAt<createdAt)) && it.odometer.toBigDecimal()>reading) || ((it.date>date || (it.date==date && it.createdAt>createdAt)) && it.odometer.toBigDecimal()<reading) }
                require(!inconsistent || reason.isNotBlank())
            }
            if(kind==RecordKind.ODOMETER) require(odometer.isNotBlank())
            if(kind==RecordKind.FUEL || kind==RecordKind.CHARGING) require(normalizedQuantity.toBigDecimalOrNull()?.signum()==1)
            onSave(RecordRules.normalize(details.copy(vehicleId=vehicle.id,kind=kind,date=date,title=title.trim(),odometer=normalizedOdometer,unit=vehicle.unit,amount=normalizedAmount,currency=currency,quantity=normalizedQuantity,fullTank=full,privateNotes=notes,correctionReason=reason)))
        } catch(_:Exception) { error=true }
    }) {
        var menu by remember { mutableStateOf(false) }
        OutlinedButton(onClick={menu=true}) { Text(s(kindLabel(kind))); Icon(Icons.Outlined.KeyboardArrowDown,null) }
        DropdownMenu(expanded=menu,onDismissRequest={menu=false}) { RecordKind.entries.forEach { k -> DropdownMenuItem(text={Text(s(kindLabel(k)))},onClick={kind=k;menu=false}) } }
        Field(R.string.title,title) { title=it }
        Text(s(R.string.voice_notice),style=MaterialTheme.typography.bodySmall)
        OutlinedButton(onClick={ try { speech.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM).putExtra(RecognizerIntent.EXTRA_LANGUAGE,Locale.getDefault().toLanguageTag())) } catch(_:Exception) { voiceError=true } }) { Icon(AppIcons.Mic,null); Text(s(R.string.voice_description)) }
        if(voiceError) Text(s(R.string.voice_unavailable))
        Field(R.string.date,date) { date=it }; Field(R.string.odometer,odometer) { odometer=it }; Field(R.string.amount,amount) { amount=it }; Field(R.string.currency,currency) { currency=it.uppercase(Locale.ROOT) }
        if(kind==RecordKind.FUEL || kind==RecordKind.CHARGING) Field(R.string.quantity,quantity) { quantity=it }
        if(kind==RecordKind.FUEL) Toggle(s(R.string.full_tank),full) { full=it }
        if(kind==RecordKind.FUEL) Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {listOf("L","US_GAL","IMP_GAL").forEach {unit -> FilterChip(selected=details.volumeUnit==unit,onClick={details=details.copy(volumeUnit=unit)},label={Text(s(when(unit) {"US_GAL" -> R.string.us_gallons;"IMP_GAL" -> R.string.imperial_gallons;else -> R.string.litres}))})}}
        EntryDetailsEditor(kind,details) {details=it}
        Field(R.string.private_notes,notes) { notes=it }; Field(R.string.correction,reason) { reason=it }
        if(error) Text(s(R.string.validation_error),color=MaterialTheme.colorScheme.error)
        if(existing!=null) ConfirmDelete { onDelete(existing) }
    }
}
@Composable private fun ScheduleForm(vehicle:Vehicle,existing:Schedule?,onDismiss:()->Unit,onSave:(Schedule)->Unit) {
    var task by remember {mutableStateOf(existing ?: Schedule(vehicleId=vehicle.id,title=""))};var error by remember {mutableStateOf(false)}
    Form(R.string.add_schedule,onDismiss,{
        try {require(task.title.isNotBlank());if(task.dueDate.isNotBlank()) LocalDate.parse(task.dueDate);val mileage=if(task.dueMileage.isBlank()) "" else decimalInput(task.dueMileage).toPlainString();if(task.months.isNotBlank()) require(task.months.toInt() in 1..120);val interval=if(task.distance.isBlank()) "" else decimalInput(task.distance).toPlainString();if(interval.isNotBlank()) require(interval.toBigDecimal().signum()>0);onSave(task.copy(dueMileage=mileage,distance=interval))}catch(_:Exception){error=true}
    }) {Text(s(R.string.schedule_note));Field(R.string.schedule_title,task.title){task=task.copy(title=it)};Field(R.string.due_date,task.dueDate){task=task.copy(dueDate=it)};Field(R.string.due_mileage,task.dueMileage){task=task.copy(dueMileage=it)};Field(R.string.interval_months,task.months){task=task.copy(months=it)};Field(R.string.interval_distance,task.distance){task=task.copy(distance=it)};Field(R.string.interval_source,task.source){task=task.copy(source=it)};if(error) Text(s(R.string.validation_error),color=MaterialTheme.colorScheme.error)}
}
@Composable private fun CompletionForm(vehicle:Vehicle,task:Schedule,onDismiss:()->Unit,onSave:(LogEntry)->Unit) {
    var date by remember {mutableStateOf(LocalDate.now().toString())};var mileage by remember {mutableStateOf("")};var error by remember {mutableStateOf(false)}
    Form(R.string.complete_maintenance,onDismiss,{
        try {require(!LocalDate.parse(date).isAfter(LocalDate.now()));val reading=if(mileage.isBlank()) "" else decimalInput(mileage).toPlainString();val row=LogEntry(vehicleId=vehicle.id,kind=RecordKind.SERVICE,date=date,title=task.title,odometer=reading,unit=vehicle.unit,currency=vehicle.currency);MaintenanceRules.next(task,row);onSave(row)}catch(_:Exception){error=true}
    }) {Field(R.string.date,date){date=it};Field(R.string.odometer,mileage){mileage=it};Text(s(R.string.completion_note));if(error) Text(s(R.string.validation_error),color=MaterialTheme.colorScheme.error)}
}
@Composable private fun SaleForm(vehicle:Vehicle,onDismiss:()->Unit,onSave:(String)->Unit) {
    var date by remember {mutableStateOf(vehicle.sold.ifBlank {LocalDate.now().toString()})};var error by remember {mutableStateOf(false)}
    Form(R.string.record_sale,onDismiss,{try {val parsed=LocalDate.parse(date);require(!parsed.isAfter(LocalDate.now()));require(vehicle.purchased.isBlank() || parsed>=LocalDate.parse(vehicle.purchased));onSave(date)}catch(_:Exception){error=true}}) {Field(R.string.sale_date,date){date=it};Text(s(R.string.sale_note));if(error)Text(s(R.string.validation_error),color=MaterialTheme.colorScheme.error)}
}
@Composable private fun DocumentPanel(vehicle:Vehicle,state:GarageState,model:GarageModel,notice:(String)->Unit) {
    val context=LocalContext.current
    var opened by remember { mutableStateOf<File?>(null) }
    var metadataItem by remember {mutableStateOf<Attachment?>(null)}
    var query by remember {mutableStateOf("")}
    val scope=rememberCoroutineScope()
    val photoPicker=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> if(uri!=null) model.run {
        try { val item=withContext(Dispatchers.IO) {DocumentVault(context).import(uri,vehicle.id)};try {model.dao.savePhoto(item)} catch(e:Exception) {DocumentVault(context).delete(item.id);throw e};notice(context.getString(R.string.imported)) } catch(_:Exception) {notice(context.getString(R.string.import_failed))}
    } }
    val picker=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> if(uri!=null) model.run {
        try { val item=withContext(Dispatchers.IO) { DocumentVault(context).import(uri,vehicle.id) }; try { model.dao.save(item) } catch(e:Exception) { DocumentVault(context).delete(item.id);throw e }; notice(context.getString(R.string.imported)) } catch(_:Exception) { notice(context.getString(R.string.import_failed)) }
    } }
    var replacing by remember {mutableStateOf<Attachment?>(null)}
    val replacementPicker=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) {uri ->
        val old=replacing;replacing=null
        if(uri!=null && old!=null) model.run {
            var fresh:Attachment?=null
            try {
                val imported=withContext(Dispatchers.IO) {DocumentVault(context).import(uri,vehicle.id)};fresh=imported
                model.dao.replaceDocument(old,imported);fresh=null
                withContext(Dispatchers.IO) {DocumentVault(context).delete(old.id)}
                notice(context.getString(R.string.imported))
            } catch(_:Exception) {fresh?.let {DocumentVault(context).delete(it.id)};notice(context.getString(R.string.import_failed))}
        }
    }
    Column {
        Text(s(R.string.attachments),style=MaterialTheme.typography.titleLarge)
        WorkflowField(R.string.search_documents,query,{query=it})
        OutlinedButton(onClick={photoPicker.launch(arrayOf("image/*"))}) {Text(s(R.string.add_photo))}
        OutlinedButton(onClick={picker.launch(arrayOf("application/pdf","image/*"))}) {Icon(AppIcons.Attach,null);Text(s(R.string.import_document))}
        state.documents.filter {it.vehicleId==vehicle.id && it.name.contains(query,ignoreCase=true)}.forEach {item ->
            TextButton(onClick={scope.launch {try {opened=withContext(Dispatchers.IO) {DocumentVault(context).open(item)}} catch(_:Exception) {notice(context.getString(R.string.import_failed))}}}) {Text(item.name)}
            Row(Modifier.horizontalScroll(rememberScrollState())) {
                TextButton(onClick={metadataItem=item}) {Text(s(R.string.document_details))}
                TextButton(onClick={replacing=item;replacementPicker.launch(if(vehicle.photoAttachmentId==item.id) arrayOf("image/*") else arrayOf("application/pdf","image/*"))}) {Text(s(R.string.replace_document))}
                ConfirmDelete(label=R.string.delete_document) {model.run {if(vehicle.photoAttachmentId==item.id) model.dao.save(vehicle.copy(photoAttachmentId=""));DocumentVault(context).delete(item.id);model.dao.delete(item)}}
            }
        }
    }
    metadataItem?.let {item -> DocumentMetadataDialog(item,state.entries,{metadataItem=null}) {updated -> model.run {model.dao.save(updated)};metadataItem=null}}
    opened?.let { file ->
        if(file.extension=="pdf") ReportPreview(file) { file.delete();opened=null }
        else {
            val image=remember(file) {
                VehicleImages.decode(file.readBytes())
            }
            AlertDialog(onDismissRequest={file.delete();opened=null},text={ if(image!=null) Image(image.asImageBitmap(),s(R.string.documents)) else Text(s(R.string.import_failed)) },confirmButton={TextButton(onClick={file.delete();opened=null}) {Text(s(R.string.close))}})
        }
    }
}

@Composable private fun ReportOptionsDialog(onDismiss:()->Unit,busy:Boolean,onGenerate:(ReportOptions,String,String)->Unit) {
    val prefs=LocalContext.current.getSharedPreferences("report_presets",Context.MODE_PRIVATE)
    var presetAvailable by remember {mutableStateOf(prefs.contains("choices"))}
    var options by rememberSaveable(stateSaver=Saver<ReportOptions,String>(save={ReportPreset.encode(it)},restore={ReportPreset.decode(it) ?: ReportOptions()})) { mutableStateOf(ReportOptions()) }; var from by rememberSaveable { mutableStateOf("") }; var to by rememberSaveable { mutableStateOf("") }; var error by remember { mutableStateOf(false) }
    AlertDialog(onDismissRequest={if(!busy) onDismiss()},title={Text(s(R.string.report_options))},text={Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Text(s(R.string.report_privacy),style=MaterialTheme.typography.bodySmall)
        TextButton(onClick={prefs.edit().putString("choices",ReportPreset.encode(options)).apply();presetAvailable=true}) {Text(s(R.string.save_report_settings))}
        TextButton(onClick={ReportPreset.decode(prefs.getString("choices","").orEmpty())?.let {options=it}},enabled=presetAvailable) {Text(s(R.string.load_report_settings))}
        Field(R.string.from_date,from) {from=it};Field(R.string.to_date,to) {to=it}
        RecordKind.entries.forEach { kind -> Toggle(s(kindLabel(kind)),kind in options.sections) { checked -> options=options.copy(sections=if(checked) options.sections+kind else options.sections-kind) } }
        Toggle(s(R.string.include_schedules),options.schedules) { options=options.copy(schedules=it) };Toggle(s(R.string.include_amounts),options.amounts) {options=options.copy(amounts=it)};Toggle(s(R.string.include_registration),options.registration) {options=options.copy(registration=it)};Toggle(s(R.string.include_vin),options.vin) {options=options.copy(vin=it)};Toggle(s(R.string.include_purchase),options.purchasePrice) {options=options.copy(purchasePrice=it)};Toggle(s(R.string.include_documents),options.documentIndex) {options=options.copy(documentIndex=it)}
        Toggle(s(R.string.include_photo),options.photo) {options=options.copy(photo=it)}
        Toggle(s(R.string.include_providers),options.providers) {options=options.copy(providers=it)}
        Toggle(s(R.string.include_invoices),options.invoices) {options=options.copy(invoices=it)}
        if(error) Text(s(R.string.validation_error),color=MaterialTheme.colorScheme.error)
    }},confirmButton={Button(enabled=!busy,onClick={try { if(from.isNotBlank()) LocalDate.parse(from);if(to.isNotBlank()) LocalDate.parse(to);require(from.isBlank() || to.isBlank() || from<=to);onGenerate(options,from,to) } catch(_:Exception) { error=true }}) { if(busy) CircularProgressIndicator(Modifier.size(20.dp)) else Text(s(R.string.generate_preview)) }},dismissButton={TextButton(enabled=!busy,onClick=onDismiss) {Text(s(R.string.cancel))}})
}

@OptIn(ExperimentalLayoutApi::class)
@Composable internal fun ReportPreview(file:File,modifier:Modifier=Modifier,onDismiss:()->Unit) {
    val context=LocalContext.current
    val purchases=remember(context) {AmazonPurchases.get(context)}
    var premiumRequired by remember {mutableStateOf(false)}
    fun canExport():Boolean=PremiumPolicy.allows(PremiumAction.EXPORT_REPORT,purchases.state.value.premium).also {if(!it) premiumRequired=true}
    var index by rememberSaveable(file.name) { mutableIntStateOf(0) }; var count by remember { mutableIntStateOf(0) }; var bitmap by remember { mutableStateOf<Bitmap?>(null) }; var error by remember { mutableStateOf(false) }; var saved by remember { mutableStateOf(false) };var speechError by remember {mutableStateOf(false)}
    val scope=rememberCoroutineScope()
    val export=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri -> if(uri!=null && canExport()) scope.launch { try { withContext(Dispatchers.IO) { context.contentResolver.openOutputStream(uri)?.use { output -> file.inputStream().use { it.copyTo(output) } } ?: error("No output") };saved=true } catch(_:Exception) { error=true } } }
    val csvFile=File(file.parentFile,file.nameWithoutExtension+".csv")
    val csvExport=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) {uri -> if(uri!=null && canExport()) scope.launch {try {withContext(Dispatchers.IO) {context.contentResolver.openOutputStream(uri)?.use {output -> csvFile.inputStream().use {it.copyTo(output)}} ?: error("No output")};saved=true} catch(_:Exception) {error=true}}}
    var tts by remember { mutableStateOf<TextToSpeech?>(null) };var ttsReady by remember {mutableStateOf(false)}
    var zoom by rememberSaveable(file.name) {mutableStateOf(false)}
    var renderedIndex by remember {mutableIntStateOf(-1)}
    var renderedText by remember {mutableStateOf("")}
    val pageScroll=remember(index,zoom) {ScrollState(0)}
    DisposableEffect(Unit) { val engine=TextToSpeech(context) { status -> ttsReady=status==TextToSpeech.SUCCESS };tts=engine;onDispose {engine.stop();engine.shutdown()} }
    LaunchedEffect(index,file) { val requestedIndex=index;error=false;try {
        val result=withContext(Dispatchers.IO) { ParcelFileDescriptor.open(file,ParcelFileDescriptor.MODE_READ_ONLY).use { descriptor -> PdfRenderer(descriptor).use { renderer -> renderer.openPage(requestedIndex).use { page ->
            val scale=minOf(2f,1600f/page.width.coerceAtLeast(1),2200f/page.height.coerceAtLeast(1))
            val image=Bitmap.createBitmap((page.width*scale).toInt().coerceIn(1,1600),(page.height*scale).toInt().coerceIn(1,2200),Bitmap.Config.ARGB_8888)
            page.render(image,null,null,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            Triple(renderer.pageCount,image,ReportPageText.read(file,renderer.pageCount).getOrNull(requestedIndex).orEmpty())
        } } } }
        count=result.first;bitmap=result.second;renderedText=result.third;renderedIndex=requestedIndex
    } catch(cancelled:kotlinx.coroutines.CancellationException) {throw cancelled} catch(_:Exception) { error=true } }
    androidx.compose.ui.window.Dialog(onDismissRequest=onDismiss,properties=androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth=false,decorFitsSystemWindows=false)) {
        // Target API 36 enforces edge-to-edge windows. Keep the final report
        // actions above tablet taskbars and navigation/status bars on every API.
        Surface(modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val scrollActions=maxWidth<500.dp || maxHeight<480.dp || LocalDensity.current.fontScale>1.2f
                val pageHeight=(maxHeight*0.5f).coerceAtLeast(200.dp)
                Column(Modifier.fillMaxSize().padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    // Keep Close reachable even while the page and export actions are scrolled.
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Text(s(R.string.preview),Modifier.weight(1f),style=MaterialTheme.typography.titleLarge)
                        if(!scrollActions) TextButton(onClick={zoom=!zoom}) {Text(s(if(zoom) R.string.fit_page else R.string.zoom_width))}
                        IconButton(onClick=onDismiss) {Icon(Icons.Outlined.Close,s(R.string.close))}
                    }
                    if(scrollActions) TextButton(onClick={zoom=!zoom}) {Text(s(if(zoom) R.string.fit_page else R.string.zoom_width))}
                    val body=Modifier.weight(1f).fillMaxWidth()
                    Column(if(scrollActions) body.verticalScroll(rememberScrollState()) else body,verticalArrangement=Arrangement.spacedBy(8.dp)) {
                        Text(s(R.string.share_warning),style=MaterialTheme.typography.bodySmall)
                        val pageArea=if(scrollActions) Modifier.height(pageHeight) else Modifier.weight(1f)
                        Box(pageArea.fillMaxWidth().background(Color(0xFFE1E5E8)),contentAlignment=Alignment.TopCenter) {
                            if(renderedIndex==index && bitmap!=null) {
                                val page=bitmap!!
                                val description=s(R.string.page_of,index+1,count)
                                val accessiblePage=Modifier.semantics {this[androidx.compose.ui.semantics.SemanticsProperties.ContentDescription]=listOf(description)+listOf(renderedText).filter {it.isNotBlank()}}
                                if(zoom) Box(Modifier.fillMaxSize().verticalScroll(pageScroll)) {Image(page.asImageBitmap(),null,modifier=Modifier.fillMaxWidth().then(accessiblePage),contentScale=androidx.compose.ui.layout.ContentScale.FillWidth)}
                                else Image(page.asImageBitmap(),null,modifier=Modifier.fillMaxSize().padding(8.dp).then(accessiblePage),contentScale=androidx.compose.ui.layout.ContentScale.Fit)
                            } else if(!error) Column(Modifier.align(Alignment.Center),horizontalAlignment=Alignment.CenterHorizontally) {CircularProgressIndicator();Text(s(R.string.loading_page))}
                        }
                        FlowRow(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalArrangement=Arrangement.spacedBy(4.dp)) {
                            TextButton(enabled=index>0,onClick={index--}) {Text(s(R.string.previous))}
                            Text(if(count>0) s(R.string.page_of,index+1,count) else s(R.string.loading_page),modifier=Modifier.align(Alignment.CenterVertically))
                            TextButton(enabled=index+1<count,onClick={index++}) {Text(s(R.string.next))}
                        }
                        FlowRow(horizontalArrangement=Arrangement.spacedBy(10.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                            Button(onClick={if(canExport()) export.launch("Carmaintro-history.pdf")}) {Text(s(R.string.export))}
                            OutlinedButton(onClick={if(canExport()) try {val uri=FileProvider.getUriForFile(context,"${context.packageName}.files",file);context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("application/pdf").putExtra(Intent.EXTRA_STREAM,uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION),context.getString(R.string.share)))} catch(_:Exception) {error=true}}) {Text(s(R.string.share))}
                        }
                        if(csvFile.exists()) TextButton(onClick={if(canExport()) csvExport.launch("Carmaintro-history.csv")}) {Text(s(R.string.save_csv))}
                        TextButton(onClick={val engine=tts;if(ttsReady && engine!=null && engine.setLanguage(Locale.getDefault())>=TextToSpeech.LANG_AVAILABLE) speechError=engine.speak(context.getString(R.string.report_ready),TextToSpeech.QUEUE_FLUSH,null,"report")==TextToSpeech.ERROR else speechError=true}) {Icon(AppIcons.Sound,null);Text(s(R.string.spoken_feedback))}
                        if(speechError) Text(s(R.string.tts_unavailable),color=MaterialTheme.colorScheme.error)
                        if(error) Text(s(R.string.report_error),color=MaterialTheme.colorScheme.error)
                        if(saved) Text(s(R.string.saved))
                    }
                }
            }
        }
    }
    if(premiumRequired) PremiumRequiredDialog {premiumRequired=false}
}
