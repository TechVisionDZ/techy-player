package com.techvisiondz.techyplayer.update

sealed interface UpdateState {
    object Idle : UpdateState
    object Checking : UpdateState
    data class UpdateAvailable(
        val latestVersionName: String,
        val latestVersionCode: Long,
        val releaseNotes: String? = null,
        val canUpdateInApp: Boolean = false,
        val updateInfo: Any? = null
    ) : UpdateState
    object UpToDate : UpdateState
    data class Unsupported(val reason: String) : UpdateState
    data class Failed(val message: String) : UpdateState
}

sealed interface UpdateResult {
    object Success : UpdateResult
    object Cancelled : UpdateResult
    data class Failed(val reason: String) : UpdateResult
}
