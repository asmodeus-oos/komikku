package eu.kanade.domain.extension

import eu.kanade.domain.source.service.SourcePreferences
import eu.kanade.tachiyomi.extension.ExtensionManager
import exh.log.xLogE
import exh.log.xLogI
import exh.log.xLogW
import mihon.domain.extension.interactor.AddExtensionStore
import mihon.domain.extension.interactor.GetExtensionStores

/**
 * Verified live extension store index URLs pre-shipped with KomiKuru.
 *
 * - Keiyoushi (primary Mihon v2 protobuf store): HTTP 200 verified
 * - Yūzōnō (enhanced manga store repo.json + index.min.json): HTTP 200 verified
 */
val DEFAULT_EXTENSION_STORE_URLS = listOf(
    "https://raw.githubusercontent.com/keiyoushi/extensions/repo/index.pb",
    "https://raw.githubusercontent.com/yuzono/manga-repo/repo/repo.json",
)

private object DefaultExtensionStoresLogger

/**
 * Seeds [DEFAULT_EXTENSION_STORE_URLS] on first launch (or when [force] is true) and
 * immediately triggers extension discovery so browse extensions are ready out of the box.
 *
 * If offline on first boot and no stores exist yet, the seeded flag remains false so the
 * next launch retries automatically.
 */
suspend fun seedDefaultExtensionStores(
    addExtensionStore: AddExtensionStore,
    getExtensionStores: GetExtensionStores,
    extensionManager: ExtensionManager,
    sourcePreferences: SourcePreferences,
    force: Boolean = false,
): Int {
    if (!force && sourcePreferences.defaultExtensionStoresSeeded.get()) {
        return 0
    }

    val existingUrls = runCatching { getExtensionStores.get().map { it.indexUrl }.toSet() }
        .getOrElse {
            DefaultExtensionStoresLogger.xLogE("Failed to read existing extension stores", it)
            return 0
        }

    var addedCount = 0
    for (url in DEFAULT_EXTENSION_STORE_URLS) {
        if (url in existingUrls) continue
        addExtensionStore(url)
            .onSuccess {
                addedCount++
                DefaultExtensionStoresLogger.xLogI("Seeded default extension store: $url")
            }
            .onFailure {
                DefaultExtensionStoresLogger.xLogW("Failed to seed default extension store: $url", it)
            }
    }

    val totalStores = existingUrls.size + addedCount
    if (totalStores > 0) {
        sourcePreferences.defaultExtensionStoresSeeded.set(true)
        extensionManager.findAvailableExtensions()
    }
    return addedCount
}
