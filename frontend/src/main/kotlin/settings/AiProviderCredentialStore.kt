package cg.creamgod45.settings

import com.intellij.credentialStore.CredentialAttributes
import com.intellij.ide.passwordSafe.PasswordSafe
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.application.ModalityState
import com.intellij.openapi.diagnostic.logger
import org.jetbrains.annotations.TestOnly

/**
 * Keeps the AI token in the IDE password safe. Native keychains (notably macOS) can block for many
 * seconds, so the EDT must only use [cachedToken], [loadTokenAsync] and [setTokenAsync].
 */
internal object AiProviderCredentialStore {
    private val LOG = logger<AiProviderCredentialStore>()
    private val attributes = CredentialAttributes("LanguageManager AI Provider API Token")

    @Volatile
    private var cached: String? = null

    /** Token already read in this session, or null when it was not loaded yet. Never touches the keychain. */
    fun cachedToken(): String? = cached

    /** Blocking read; call from a background thread only. */
    fun getToken(): String =
        PasswordSafe.instance
            .getPassword(attributes)
            .orEmpty()
            .also { cached = it }

    /** Reads the token on a pooled thread and delivers it on the EDT. */
    fun loadTokenAsync(onLoaded: (String) -> Unit) {
        ApplicationManager.getApplication().executeOnPooledThread {
            val token = runCatching { getToken() }.getOrDefault("")
            ApplicationManager.getApplication().invokeLater({ onLoaded(token) }, ModalityState.any())
        }
    }

    /** Updates the cache immediately and persists to the keychain on a pooled thread. */
    fun setTokenAsync(token: String) {
        cached = token
        ApplicationManager.getApplication().executeOnPooledThread {
            runCatching { PasswordSafe.instance.setPassword(attributes, token.ifBlank { null }) }
                .onFailure { LOG.warn("Could not save the AI provider token to the credential store", it) }
        }
    }

    @TestOnly
    internal fun resetCacheForTest() {
        cached = null
    }
}
