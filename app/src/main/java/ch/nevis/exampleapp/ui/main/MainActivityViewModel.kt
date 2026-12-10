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
 * @constructor Creates a new instance.
 * @param sdkLogger An injected instance of an implementation of [SdkLogger] interface.
 */
@HiltViewModel
class MainActivityViewModel @Inject constructor(private val sdkLogger: SdkLogger) :
    ViewModel(),
    SdkLogReceiver {
    //region Properties

    /**
     * The [LogItem] objects received so far, in the order they were logged. A new log item may be received
     * on any thread, hence this list must be accessed only in a block synchronized on the list itself.
     */
    private val logItems = ArrayList<LogItem>()

    /**
     * Private, mutable backing property of the public [LiveData] property.
     */
    private val _log = MutableLiveData<List<LogItem>>()

    /**
     * The [LiveData] object that holds the SDK event log, that is the list of all [LogItem] objects received so
     * far in the order they were logged. The observers are notified with the whole, updated list each time a
     * new log event is received. The log events received while the observer is not active (e.g.: the application
     * is in the background) are kept, and they are part of the list that is delivered when the observer becomes
     * active again.
     */
    val log: LiveData<List<LogItem>> get() = _log
    //endregion

    //region Initialization

    init {
        // At initialization time we add this view model to the [SDKLogger] as a log receiver. It must be done
        // after the initialization of the properties above, as a log item may be received right after this call.
        sdkLogger.addLogReceiver(this)
    }
    //endregion

    //region ViewModel
    override fun onCleared() {
        super.onCleared()

        // Removing this view model from log receivers of the [SDKLogger].
        sdkLogger.removeLogReceiver(this)
    }
    //endregion

    //region LogReceiver
    override fun newLogItem(logItem: LogItem) {
        synchronized(logItems) {
            logItems.add(logItem)
            // A copy of the list is posted, so the observers never see a list that is being modified.
            _log.postValue(logItems.toList())
        }
    }
    //endregion
}
