package com.techvisiondz.techyplayer.update

import android.app.Activity
import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class RuStoreUpdateProvider : UpdateProvider {
    override val store: UpdateStore = UpdateStore.RUSTORE

    override fun checkUpdate(context: Context?): Flow<UpdateState> = flow {
        emit(UpdateState.Checking)
        emit(UpdateState.Unsupported("RuStore In-App Update SDK is not integrated in this build."))
    }

    override fun startUpdate(activity: Activity?, updateState: UpdateState.UpdateAvailable): Flow<UpdateResult> = flow {
        emit(UpdateResult.Failed("RuStore In-App Update SDK is not integrated in this build."))
    }
}
