package com.carmaintro.app

object ReportCsv {
    private fun cell(value:String):String {
        val safe=if(value.trimStart().firstOrNull() in listOf('=','+','-','@','\t','\r','\n')) "'"+value else value
        return "\""+safe.replace("\"","\"\"")+"\""
    }
    fun render(snapshot:ReportSnapshot,headers:List<String>,category:(RecordKind)->String):String = buildString {
        require(headers.size==6 || headers.size==10)
        appendLine(headers.joinToString(",",transform=::cell))
        snapshot.rows.forEach { row ->
            val fields=listOf(row.date,category(row.category),row.title,row.mileage.orEmpty(),row.cost?.amount?.toPlainString().orEmpty(),row.cost?.currency.orEmpty())
            val publicDetails=if(headers.size==10) listOf(row.work,row.provider.orEmpty(),row.invoice.orEmpty(),row.evidence.joinToString("; ")) else emptyList()
            appendLine((fields+publicDetails).joinToString(",",transform=::cell))
        }
    }
}
