package com.carmaintro.app

import org.json.JSONObject

object ReportPreset {
    fun encode(value:ReportOptions)=JSONObject().apply {
        put("version",1);put("sections",value.sections.joinToString(",") {it.name})
        put("registration",value.registration);put("vin",value.vin);put("amounts",value.amounts);put("purchasePrice",value.purchasePrice)
        put("documentIndex",value.documentIndex);put("schedules",value.schedules);put("photo",value.photo);put("providers",value.providers);put("invoices",value.invoices)
    }.toString()
    fun decode(text:String):ReportOptions?=runCatching {
        val j=JSONObject(text);require(j.getInt("version")==1)
        ReportOptions(sections=j.getString("sections").split(',').filter {it.isNotBlank()}.map {RecordKind.valueOf(it)}.toSet(),registration=j.getBoolean("registration"),vin=j.getBoolean("vin"),amounts=j.getBoolean("amounts"),purchasePrice=j.getBoolean("purchasePrice"),documentIndex=j.getBoolean("documentIndex"),schedules=j.getBoolean("schedules"),photo=j.getBoolean("photo"),providers=j.getBoolean("providers"),invoices=j.getBoolean("invoices"))
    }.getOrNull()
}
