package com.techvisiondz.techyplayer.update

import android.app.Activity
import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class APKPureUpdateProvider : UpdateProvider {
    override val store: UpdateStore = UpdateStore.APK_PURE

    override fun checkUpdate(context: Context?): Flow<UpdateState> = flow {
        emit(UpdateState.Checking)
        emit(UpdateState.Unsupported("APKPure does not offer an in-app update SDK. Updates must be managed via APKPure."))
    }

    override fun startUpdate(activity: Activity?, updateState: UpdateState.UpdateAvailable): Flow<UpdateResult> = flow {
        emit(UpdateResult.Failed("APKPure does not support in-app updates."))
    }
}
