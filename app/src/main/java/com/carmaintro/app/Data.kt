package com.carmaintro.app

import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow
import java.util.UUID

@Entity data class Vehicle(
    @PrimaryKey val id: String = UUID.randomUUID().toString(), val name: String,
    val make: String = "", val model: String = "", val year: String = "",
    val registration: String = "", val vin: String = "", val currency: String = "GBP",
    val unit: DistanceUnit = DistanceUnit.MI, val purchased: String = "", val purchasePrice: String = "",
    val sold: String = "", val archived: Boolean = false, val photoAttachmentId: String = "",
    @ColumnInfo(defaultValue="''") val vehicleType:String="",
    @ColumnInfo(defaultValue="''") val fuelType:String="",
    @ColumnInfo(defaultValue="''") val transmission:String="",
    @ColumnInfo(defaultValue="''") val country:String="",
    @ColumnInfo(defaultValue="''") val estimatedValue:String="",
    @ColumnInfo(defaultValue="''") val financeInterest:String="",
    @ColumnInfo(defaultValue="''") val financePrincipal:String=""
)
@Entity(foreignKeys = [ForeignKey(entity = Vehicle::class, parentColumns = ["id"], childColumns = ["vehicleId"], onDelete = ForeignKey.CASCADE)], indices = [Index("vehicleId")])
data class LogEntry(
    @PrimaryKey val id: String = UUID.randomUUID().toString(), val vehicleId: String,
    val kind: RecordKind, val date: String, val title: String, val odometer: String = "",
    val unit: DistanceUnit = DistanceUnit.MI, val amount: String = "", val currency: String = "GBP",
    val quantity: String = "", val fullTank: Boolean = false, val privateNotes: String = "",
    val correctionReason: String = "", val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue="''") val workDetails:String="",
    @ColumnInfo(defaultValue="''") val provider:String="",
    @ColumnInfo(defaultValue="''") val invoice:String="",
    @ColumnInfo(defaultValue="''") val partsDescription:String="",
    @ColumnInfo(defaultValue="''") val labour:String="",
    @ColumnInfo(defaultValue="''") val partsCost:String="",
    @ColumnInfo(defaultValue="''") val tax:String="",
    @ColumnInfo(defaultValue="''") val expires:String="",
    @ColumnInfo(defaultValue="''") val result:String="",
    @ColumnInfo(defaultValue="''") val advisories:String="",
    @ColumnInfo(defaultValue="''") val position:String="",
    @ColumnInfo(defaultValue="''") val tread:String="",
    @ColumnInfo(defaultValue="''") val pressure:String="",
    @ColumnInfo(defaultValue="''") val warrantyTerms:String="",
    @ColumnInfo(defaultValue="''") val volumeUnit:String="L"
)
@Entity(foreignKeys = [ForeignKey(entity = Vehicle::class, parentColumns = ["id"], childColumns = ["vehicleId"], onDelete = ForeignKey.CASCADE)], indices = [Index("vehicleId")])
data class Schedule(@PrimaryKey val id: String = UUID.randomUUID().toString(), val vehicleId: String, val title: String, val dueDate: String = "", val dueMileage: String = "", val source: String = "",
    @ColumnInfo(defaultValue="''") val months:String="", @ColumnInfo(defaultValue="''") val distance:String="",
    @ColumnInfo(defaultValue="''") val lastDate:String="", @ColumnInfo(defaultValue="''") val lastMileage:String="",
    @ColumnInfo(defaultValue="''") val sourceEntryId:String="")
@Entity(foreignKeys = [ForeignKey(entity = Vehicle::class, parentColumns = ["id"], childColumns = ["vehicleId"], onDelete = ForeignKey.CASCADE),ForeignKey(entity=LogEntry::class,parentColumns=["id"],childColumns=["entryId"],onDelete=ForeignKey.SET_NULL)], indices = [Index("vehicleId"),Index("entryId")])
data class Attachment(@PrimaryKey val id: String, val vehicleId: String, val name: String, val mime: String, val entryId:String?=null)
class Converters {
    @TypeConverter fun kind(value: String): RecordKind = RecordKind.valueOf(value)
    @TypeConverter fun kind(value: RecordKind): String = value.name
    @TypeConverter fun unit(value: String): DistanceUnit = DistanceUnit.valueOf(value)
    @TypeConverter fun unit(value: DistanceUnit): String = value.name
}
@Dao interface GarageDao {
    @Query("SELECT * FROM Vehicle ORDER BY archived, name") fun vehicles(): Flow<List<Vehicle>>
    @Query("SELECT * FROM LogEntry ORDER BY date DESC, createdAt DESC, id") fun entries(): Flow<List<LogEntry>>
    @Query("SELECT * FROM Schedule ORDER BY dueDate") fun schedules(): Flow<List<Schedule>>
    @Query("SELECT * FROM Attachment ORDER BY name") fun attachments(): Flow<List<Attachment>>
    @Upsert suspend fun save(vehicle: Vehicle)
    @Query("SELECT COUNT(*) FROM Vehicle") suspend fun vehicleCount():Int
    @Transaction suspend fun saveVehicleWithPolicy(vehicle:Vehicle,verifiedPremium:Boolean) {
        if(vehicleById(vehicle.id)==null) PremiumPolicy.requireAccess(PremiumAction.ADD_VEHICLE,verifiedPremium,vehicleCount())
        save(vehicle)
    }
    @Upsert suspend fun upsertEntry(entry: LogEntry)
    @Upsert suspend fun save(schedule: Schedule)
    @Upsert suspend fun upsertAttachment(attachment: Attachment)
    @Query("SELECT * FROM LogEntry WHERE id=:id") suspend fun entryById(id:String):LogEntry?
    @Query("SELECT * FROM Vehicle WHERE id=:id") suspend fun vehicleById(id:String):Vehicle?
    @Query("SELECT * FROM Attachment WHERE id=:id") suspend fun attachmentById(id:String):Attachment?
    @Transaction suspend fun savePhoto(item:Attachment) {
        val vehicle=requireNotNull(vehicleById(item.vehicleId))
        require(item.mime.startsWith("image/"));save(item);save(vehicle.copy(photoAttachmentId=item.id))
    }
    @Transaction suspend fun replaceDocument(old:Attachment,replacement:Attachment) {
        require(attachmentById(old.id)==old && replacement.vehicleId==old.vehicleId && replacement.id!=old.id)
        save(replacement.copy(name=old.name,entryId=old.entryId))
        val vehicle=requireNotNull(vehicleById(old.vehicleId))
        if(vehicle.photoAttachmentId==old.id) {require(replacement.mime.startsWith("image/"));save(vehicle.copy(photoAttachmentId=replacement.id))}
        delete(old)
    }
    @Query("SELECT * FROM LogEntry WHERE vehicleId=:id") suspend fun vehicleEntries(id:String):List<LogEntry>
    @Query("DELETE FROM Schedule WHERE sourceEntryId=:id") suspend fun removeRenewal(id:String)
    @Transaction suspend fun save(entry:LogEntry) {
        requireNotNull(vehicleById(entry.vehicleId))
        val normalized=RecordRules.normalize(entry)
        RecordRules.validateChronology(normalized,vehicleEntries(entry.vehicleId))
        upsertEntry(normalized)
        removeRenewal(entry.id)
        if(entry.expires.isNotBlank() && entry.kind in setOf(RecordKind.INSURANCE,RecordKind.TAX,RecordKind.INSPECTION,RecordKind.WARRANTY)) save(Schedule(id="renewal:${entry.id}",vehicleId=entry.vehicleId,title=entry.title,dueDate=entry.expires,sourceEntryId=entry.id))
    }
    @Transaction suspend fun save(attachment:Attachment) {
        require(attachment.entryId==null || entryById(attachment.entryId)?.vehicleId==attachment.vehicleId)
        upsertAttachment(attachment)
    }
    @Delete suspend fun delete(vehicle: Vehicle)
    @Delete suspend fun deleteEntryRow(entry: LogEntry)
    @Transaction suspend fun delete(entry:LogEntry) {removeRenewal(entry.id);deleteEntryRow(entry)}
    @Delete suspend fun delete(schedule: Schedule)
    @Delete suspend fun delete(attachment: Attachment)
    @Query("DELETE FROM Vehicle") suspend fun clearVehicles()
    @Transaction suspend fun complete(schedule:Schedule,entry:LogEntry) {
        require(schedule.vehicleId==entry.vehicleId)
        save(entry)
        val next=MaintenanceRules.next(schedule,entry)
        if(next==null) delete(schedule) else save(next)
    }
}
@Database(entities = [Vehicle::class, LogEntry::class, Schedule::class, Attachment::class], version = 2, exportSchema = true)
@TypeConverters(Converters::class)
abstract class GarageDatabase : RoomDatabase() {
    abstract fun dao(): GarageDao
    companion object {
        @Volatile private var instance: GarageDatabase? = null
        fun get(context: Context): GarageDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, GarageDatabase::class.java, "carmaintro.db").addMigrations(MIGRATION_1_2).build().also { instance = it }
        }
        val MIGRATION_1_2=object:Migration(1,2) {
            override fun migrate(db:SupportSQLiteDatabase) {
                mapOf("Vehicle" to listOf("vehicleType","fuelType","transmission","country","estimatedValue","financeInterest","financePrincipal"),"LogEntry" to listOf("workDetails","provider","invoice","partsDescription","labour","partsCost","tax","expires","result","advisories","position","tread","pressure","warrantyTerms","volumeUnit"),"Schedule" to listOf("months","distance","lastDate","lastMileage","sourceEntryId")).forEach { (table,columns) -> columns.forEach { db.execSQL("ALTER TABLE `$table` ADD COLUMN `$it` TEXT NOT NULL DEFAULT ''") } }
                db.execSQL("ALTER TABLE Attachment ADD COLUMN entryId TEXT REFERENCES LogEntry(id) ON DELETE SET NULL")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_Attachment_entryId ON Attachment(entryId)")
            }
        }
    }
}
