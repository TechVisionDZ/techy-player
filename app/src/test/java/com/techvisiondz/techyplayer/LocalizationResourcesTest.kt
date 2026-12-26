package com.techvisiondz.techyplayer

import java.io.File
import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Guards the localized resources against the double-encoding regression that
 * turned Arabic/French/Russian text into mojibake such as "Ø§Ù„" or "Ã©":
 * UTF-8 bytes were decoded as Windows-1252 and saved back as UTF-8.
 */
class LocalizationResourcesTest {

    private val locales = listOf("ar", "fr", "ru")

    @Test
    fun everyLocaleResourceIsValidUtf8WithoutMojibake() {
        (listOf("values") + locales.map { "values-$it" }).forEach { directory ->
            val file = resourceFile(directory, "strings.xml")
            val bytes = file.readBytes()

            // A strict decoder throws on any invalid UTF-8 byte sequence.
            val text = decodeStrictUtf8(bytes)
            assertTrue("$directory/strings.xml is empty", text.isNotEmpty())

            text.forEach { character ->
                val code = character.code
                assertTrue(
                    "$directory/strings.xml contains a disallowed control character U+%04X".format(code),
                    code !in 0x80..0x9F && code != 0xFFFD
                )
            }
            MOJIBAKE_MARKERS.forEach { marker ->
                assertTrue(
                    "$directory/strings.xml contains mojibake text '$marker'",
                    !text.contains(marker)
                )
            }
        }
    }

    @Test
    fun everyLocaleDeclaresTheSameEntriesAsDefault() {
        val defaultStrings = stringEntries("values")
        val defaultPlurals = pluralEntries("values")

        locales.forEach { locale ->
            assertEquals(
                "values-$locale defines different string names than values",
                defaultStrings.keys,
                stringEntries("values-$locale").keys
            )
            assertEquals(
                "values-$locale defines different plural names than values",
                defaultPlurals.keys,
                pluralEntries("values-$locale").keys
            )
        }
    }

    @Test
    fun translatedScreensUseTheExpectedScript() {
        val arabic = stringEntries("values-ar")
        val french = stringEntries("values-fr")
        val russian = stringEntries("values-ru")

        listOf("settings_title", "settings_language", "nav_home", "nav_settings").forEach { key ->
            assertTrue("Arabic $key is not Arabic text", containsScript(arabic.getValue(key), 0x0600..0x06FF))
            assertTrue("Russian $key is not Cyrillic text", containsScript(russian.getValue(key), 0x0400..0x04FF))
            assertTrue("French $key is blank", french.getValue(key).isNotBlank())
            assertTrue(
                "French $key mixes in a non-Latin script",
                !containsScript(french.getValue(key), 0x0400..0x04FF) &&
                    !containsScript(french.getValue(key), 0x0600..0x06FF)
            )
        }
        assertTrue(
            "French accent handling was lost",
            containsScript(french.getValue("settings_title"), 0x00C0..0x017F)
        )

        assertEquals("الإعدادات", arabic.getValue("settings_title"))
        assertEquals("Paramètres", french.getValue("settings_title"))
        assertEquals("Настройки", russian.getValue("settings_title"))
    }

    @Test
    fun languageLabelsAreEndonymsEverywhere() {
        (listOf("values") + locales.map { "values-$it" }).forEach { directory ->
            val strings = stringEntries(directory)
            assertEquals("$directory language_arabic", "العربية", strings.getValue("language_arabic"))
            assertEquals("$directory language_french", "Français", strings.getValue("language_french"))
            assertEquals("$directory language_russian", "Русский", strings.getValue("language_russian"))
        }
    }

    @Test
    fun privacyDisclosuresAreConsistentAcrossAllLocales() {
        val requiredTokens = listOf(
            "Appodeal",
            "4.4.1",
            "AppLovin",
            "BidMachine",
            "Bigo Ads",
            "DT Exchange",
            "Mintegral",
            "MobileFuse",
            "Unity Ads",
            "Vungle",
            "Google",
            "UMP",
            "https://www.appodeal.com/privacy-policy"
        )
        val privacyOptionKeys = listOf(
            "privacy_options_title",
            "privacy_options_summary",
            "privacy_options_loading",
            "privacy_options_unavailable",
            "privacy_options_error"
        )

        (listOf("values") + locales.map { "values-$it" }).forEach { directory ->
            val strings = stringEntries(directory)
            val disclosures = buildString {
                appendLine(strings.getValue("privacy_advertising_body"))
                appendLine(strings.getValue("privacy_third_party_body"))
                appendLine(strings.getValue("privacy_permissions_body"))
                appendLine(strings.getValue("privacy_control_body"))
            }
            requiredTokens.forEach { token ->
                assertTrue(
                    "$directory privacy disclosures are missing '$token'",
                    disclosures.contains(token)
                )
            }
            privacyOptionKeys.forEach { key ->
                assertTrue("$directory/$key is blank", strings.getValue(key).isNotBlank())
            }
        }
    }

    @Test
    fun formatArgumentsMatchTheDefaultLocale() {
        val defaultStrings = stringEntries("values")
        val formatPattern = Regex("%(?:\\d+\\$)?[sdf]|%%")

        locales.forEach { locale ->
            val translated = stringEntries("values-$locale")
            defaultStrings.forEach { (key, defaultValue) ->
                assertEquals(
                    "values-$locale/$key has different format arguments than values",
                    formatPattern.findAll(defaultValue).map { it.value }.toList(),
                    formatPattern.findAll(translated.getValue(key)).map { it.value }.toList()
                )
            }
        }
    }

    private fun containsScript(text: String, range: IntRange): Boolean =
        text.any { it.code in range }

    private fun decodeStrictUtf8(bytes: ByteArray): String =
        Charsets.UTF_8.newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT)
            .decode(ByteBuffer.wrap(bytes))
            .toString()

    private fun stringEntries(directory: String): Map<String, String> {
        val document = parse(directory)
        val nodes = document.getElementsByTagName("string")
        return (0 until nodes.length).associate { index ->
            val node = nodes.item(index)
            node.attributes.getNamedItem("name").nodeValue to node.textContent
        }
    }

    private fun pluralEntries(directory: String): Map<String, List<String>> {
        val document = parse(directory)
        val nodes = document.getElementsByTagName("plurals")
        return (0 until nodes.length).associate { index ->
            val node = nodes.item(index)
            val items = node.childNodes
            val quantities = (0 until items.length)
                .map { items.item(it) }
                .filter { it.nodeName == "item" }
                .map { it.attributes.getNamedItem("quantity").nodeValue }
            node.attributes.getNamedItem("name").nodeValue to quantities
        }
    }

    private fun parse(directory: String): org.w3c.dom.Document =
        DocumentBuilderFactory.newInstance()
            .newDocumentBuilder()
            .parse(resourceFile(directory, "strings.xml"))

    private fun resourceFile(directory: String, name: String): File {
        val file = File(resourceDir, "$directory/$name")
        assertTrue("Missing localization resource ${file.absolutePath}", file.isFile)
        return file
    }

    private companion object {
        /** CP1252 misreadings of UTF-8 lead/continuation bytes. */
        val MOJIBAKE_MARKERS = listOf("Ã", "Â", "Ð", "Ñ", "Ø", "Ù", "â€")

        val resourceDir: File = run {
            var directory: File? = File(System.getProperty("user.dir") ?: ".").absoluteFile
            while (directory != null) {
                listOf(
                    File(directory, "src/main/res"),
                    File(directory, "app/src/main/res")
                ).firstOrNull { File(it, "values/strings.xml").isFile }?.let { return@run it }
                directory = directory.parentFile
            }
            error("Could not locate app/src/main/res from ${System.getProperty("user.dir")}")
        }
    }
}
