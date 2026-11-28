package com.carmaintro.app

import java.util.Locale

object AppLocales {
    // Labels are autonyms so users can recover from an accidental language choice.
    val choices=listOf("en-GB" to "English (UK)","en-US" to "English (US)","en-AU" to "English (Australia)","fr-FR" to "Français (France)","fr-CA" to "Français (Canada)","es-ES" to "Español (España)","es-419" to "Español (Latinoamérica)","de-DE" to "Deutsch","it-IT" to "Italiano","pt-BR" to "Português (Brasil)","pt-PT" to "Português (Portugal)","nl-NL" to "Nederlands","pl-PL" to "Polski","ar" to "العربية","hi-IN" to "हिन्दी","ja-JP" to "日本語","ko-KR" to "한국어","zh-Hans" to "简体中文","zh-Hant" to "繁體中文","tr-TR" to "Türkçe","id-ID" to "Bahasa Indonesia","sv-SE" to "Svenska")
    val availableChoices get()=choices.filter {it.first in setOf("en-GB","en-US","en-AU","fr-FR","fr-CA","es-ES","es-419","de-DE","it-IT","pt-BR","pt-PT","nl-NL","sv-SE")}
    fun locale(tag:String):Locale=Locale.forLanguageTag(tag)
}
