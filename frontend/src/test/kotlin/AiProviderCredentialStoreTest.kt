package cg.creamgod45.settings

import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AiProviderCredentialStoreTest {
    @Test
    fun `cached token never touches the keychain and is empty before the first load`() {
        assertNull(AiProviderCredentialStore.cachedToken())
    }

    @Test
    fun `settings page does not read the keychain synchronously on the EDT`() {
        val root = Path.of("src/main/kotlin")
        val configurable = Files.readString(root.resolve("settings/LanguageManagerSettingsConfigurable.kt"))
        val panel = Files.readString(root.resolve("localization/LocalizationManagerPanel.kt"))

        assertFalse(configurable.contains("AiProviderCredentialStore.getToken()"))
        assertFalse(configurable.contains("AiProviderCredentialStore.setToken("))
        assertFalse(panel.contains("AiProviderCredentialStore.getToken()"))
        assertTrue(configurable.contains("loadTokenAsync"))
        assertEquals(1, Regex("cachedToken\\(\\)").findAll(panel).count())
    }
}
