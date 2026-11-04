package com.techvisiondz.techyplayer.update

import android.app.Activity
import android.content.Context
import kotlinx.coroutines.flow.Flow

interface UpdateProvider {
    val store: UpdateStore
    fun checkUpdate(context: Context?): Flow<UpdateState>
    fun startUpdate(activity: Activity?, updateState: UpdateState.UpdateAvailable): Flow<UpdateResult>
}
