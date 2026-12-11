/*
 * Nevis Mobile Authentication SDK Example App
 *
 * Copyright © 2023-2026. Nevis Security AG. All rights reserved.
 */

package ch.nevis.exampleapp.ui.main

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import ch.nevis.exampleapp.domain.log.LogItem
import ch.nevis.exampleapp.domain.log.SdkLogReceiver
import ch.nevis.exampleapp.domain.log.SdkLogger
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * View model implementation of Main activity.
 *
 * The SDK event log is owned by the [SdkLogger], this view model does not collect the log items. It only publishes
 * the snapshot of the log it receives from the [SdkLogger] as a [LiveData], so the view can observe it.
 *
 * @constructor Creates a new instance.
 * @param sdkLogger An injected instance of an implementation of [SdkLogger] interface.
 */
@HiltViewModel
class MainActivityViewModel @Inject constructor(private val sdkLogger: SdkLogger) :
    ViewModel(),
    SdkLogReceiver {
    //region Properties

    /**
     * Private, mutable backing property of the public [LiveData] property.
     */
    private val _logItems = MutableLiveData<List<LogItem>>()

    /**
     * The [LiveData] object that holds the SDK event log, that is the list of all [LogItem] objects in the order
     * they were logged. The observers are notified with a new, immutable list when new messages are logged. The
     * messages logged while the observer is not active (e.g.: the application is in the background) are part of the
     * list that is delivered when the observer becomes active again.
     */
    val logItems: LiveData<List<LogItem>> get() = _logItems
    //endregion

    //region Initialization

    init {
        // At initialization time we add this view model to the [SdkLogger] as a log receiver. It must be done
        // after the initialization of the properties above, as the current log is received during this call.
        sdkLogger.addLogReceiver(this)
    }
    //endregion

    //region ViewModel
    override fun onCleared() {
        super.onCleared()

        // Removing this view model from log receivers of the [SdkLogger].
        sdkLogger.removeLogReceiver(this)
    }
    //endregion

    //region SdkLogReceiver
    override fun logItemsChanged(logItems: List<LogItem>) {
        // This method is called on the thread that logged the message, hence the value is posted to the main thread.
        // If more messages are logged before the main thread sets the posted value, only the latest list is
        // delivered to the observers. Nothing is lost this way, as each list contains the whole log.
        _logItems.postValue(logItems)
    }
    //endregion
}
