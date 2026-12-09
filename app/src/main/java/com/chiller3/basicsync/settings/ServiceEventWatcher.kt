/*
 * SPDX-FileCopyrightText: 2025-2026 Andrew Gunnerson
 * SPDX-License-Identifier: GPL-3.0-only
 */

package com.chiller3.basicsync.settings

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.net.Uri
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.chiller3.basicsync.syncthing.SyncthingService

@Composable
fun rememberServiceEventWatcher(
    lifecycleOwner: LifecycleOwner = LocalLifecycleOwner.current,
    listener: ServiceEventListener,
): ServiceEventWatcher {
    val context = LocalContext.current
    val watcher = remember(lifecycleOwner) { ServiceEventWatcher(listener) }

    DisposableEffect(lifecycleOwner) {
        watcher.startWatching(context)

        onDispose {
            watcher.stopWatching(context)
        }
    }

    return watcher
}

abstract class ServiceEventListener {
    open fun onMissingStoragePermissions(
        watcher: ServiceEventWatcher,
        local: Boolean,
        saf: List<Uri>,
    ) {}

    open fun onExitRequested(watcher: ServiceEventWatcher) {}

    open fun onRunStateChanged(
        watcher: ServiceEventWatcher,
        state: SyncthingService.ServiceState,
    ) {}

    open fun onPreRunActionResult(
        watcher: ServiceEventWatcher,
        preRunAction: SyncthingService.PreRunAction,
        exception: Exception?,
    ) {}

    open fun onConflictsUpdated(
        watcher: ServiceEventWatcher,
        conflictsInfo: SyncthingService.ConflictsInfo,
    ) {}

    open fun onGuiReady(
        watcher: ServiceEventWatcher,
        address: String,
        cert: ByteArray,
    ) {}
}

class ServiceEventWatcher internal constructor(
    private val listener: ServiceEventListener,
) : ServiceConnection, SyncthingService.ServiceListener {
    private var binder: SyncthingService.ServiceBinder? = null
    private val handler = Handler(Looper.getMainLooper())
    private val onConnect = ArrayDeque<(SyncthingService.ServiceBinder) -> Unit>()

    internal fun startWatching(context: Context) {
        context.bindService(
            SyncthingService.createIntent(context, null),
            this,
            Context.BIND_AUTO_CREATE,
        )
    }

    internal fun stopWatching(context: Context) {
        onBinderGone()
        context.unbindService(this)

        handler.removeCallbacksAndMessages(null)
    }

    override fun onServiceConnected(name: ComponentName, service: IBinder) {
        val serviceBinder = (service as SyncthingService.ServiceBinder)
        serviceBinder.registerListener(this)
        binder = serviceBinder

        val iter = onConnect.iterator()
        while (iter.hasNext()) {
            val block = iter.next()
            iter.remove()

            block(serviceBinder)
        }
    }

    override fun onServiceDisconnected(name: ComponentName) {
        onBinderGone()
        listener.onExitRequested(this)
    }

    private fun onBinderGone() {
        binder?.unregisterListener(this)
        binder = null
    }

    override fun onMissingStoragePermissions(local: Boolean, saf: List<Uri>) {
        handler.post { listener.onMissingStoragePermissions(this, local, saf) }
    }

    override fun onExitRequested() {
        handler.post { listener.onExitRequested(this) }
    }

    override fun onRunStateChanged(state: SyncthingService.ServiceState) {
        handler.post { listener.onRunStateChanged(this, state) }
    }

    override fun onPreRunActionResult(
        preRunAction: SyncthingService.PreRunAction,
        exception: Exception?,
    ) {
        handler.post { listener.onPreRunActionResult(this, preRunAction, exception) }
    }

    override fun onConflictsUpdated(conflictsInfo: SyncthingService.ConflictsInfo) {
        handler.post { listener.onConflictsUpdated(this, conflictsInfo) }
    }

    override fun onGuiReady(address: String, cert: ByteArray) {
        handler.post { listener.onGuiReady(this, address, cert) }
    }

    fun runWithBinder(block: (SyncthingService.ServiceBinder) -> Unit) {
        val binder = binder

        if (binder != null) {
            block(binder)
        } else {
            onConnect.add(block)
        }
    }
}
