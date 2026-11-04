package com.techvisiondz.techyplayer.update

import android.app.Activity
import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class GooglePlayUpdateProvider : UpdateProvider {
    override val store: UpdateStore = UpdateStore.GOOGLE_PLAY

    override fun checkUpdate(context: Context?): Flow<UpdateState> = flow {
        emit(UpdateState.Checking)
        emit(UpdateState.Unsupported("Google Play In-App Update SDK is not integrated in this build."))
    }

    override fun startUpdate(activity: Activity?, updateState: UpdateState.UpdateAvailable): Flow<UpdateResult> = flow {
        emit(UpdateResult.Failed("Google Play In-App Update SDK is not integrated in this build."))
    }
}
