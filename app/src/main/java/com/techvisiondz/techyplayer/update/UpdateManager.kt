package com.techvisiondz.techyplayer.update

import android.app.Activity
import android.content.Context
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.data.AppPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow

class UpdateManager(
    private val appPreferences: AppPreferences,
    private val installerSourceDetector: InstallerSourceDetector = InstallerSourceDetector(),
    private val providers: Map<UpdateStore, UpdateProvider> = mapOf(
        UpdateStore.GOOGLE_PLAY to GooglePlayUpdateProvider(),
        UpdateStore.RUSTORE to RuStoreUpdateProvider(),
        UpdateStore.APK_PURE to APKPureUpdateProvider()
    )
) {
    private val _updateState = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val updateState: StateFlow<UpdateState> = _updateState.asStateFlow()

    fun getPreferredStore(): UpdateStore {
        return appPreferences.preferredUpdateStore
    }

    fun setPreferredStore(store: UpdateStore) {
        appPreferences.preferredUpdateStore = store
        _updateState.value = UpdateState.Idle
    }

    fun resolveActiveStore(context: Context?): UpdateStore {
        val preferred = getPreferredStore()
        if (preferred != UpdateStore.AUTOMATIC) {
            return preferred
        }
        val detectedPackage = installerSourceDetector.detectInstallerPackage(context)
        return installerSourceDetector.mapInstallerToStore(detectedPackage)
    }

    fun getProvider(store: UpdateStore): UpdateProvider? {
        return providers[store]
    }

    fun checkUpdate(context: Context?): Flow<UpdateState> = flow {
        _updateState.value = UpdateState.Checking
        emit(UpdateState.Checking)

        val activeStore = resolveActiveStore(context)
        if (activeStore == UpdateStore.UNKNOWN) {
            val message = runCatching { context?.getString(R.string.update_source_unknown) }.getOrNull()
                ?: "Installation source unknown. Please select your preferred update store above to check for updates."
            val unknownState = UpdateState.Unsupported(message)
            _updateState.value = unknownState
            emit(unknownState)
            return@flow
        }

        val provider = getProvider(activeStore)

        if (provider == null) {
            val unsupported = UpdateState.Unsupported("No provider registered for ${activeStore.name}")
            _updateState.value = unsupported
            emit(unsupported)
        } else {
            val providerFlow = provider.checkUpdate(context)
            providerFlow.collect { state ->
                _updateState.value = state
                emit(state)
            }
        }
    }

    fun startUpdate(activity: Activity?): Flow<UpdateResult> = flow {
        val currentState = _updateState.value
        if (currentState !is UpdateState.UpdateAvailable) {
            emit(UpdateResult.Failed("No update available to start."))
            return@flow
        }

        val activeStore = resolveActiveStore(activity)
        val provider = getProvider(activeStore)

        if (provider == null) {
            emit(ResultFailed("No update provider available for $activeStore"))
        } else {
            emitAll(provider.startUpdate(activity, currentState))
        }
    }

    private fun ResultFailed(reason: String) = UpdateResult.Failed(reason)
}
