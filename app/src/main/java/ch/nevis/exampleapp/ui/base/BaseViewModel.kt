/*
 * Nevis Mobile Authentication SDK Example App
 *
 * Copyright © 2023-2026. Nevis Security AG. All rights reserved.
 */

package ch.nevis.exampleapp.ui.base

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import ch.nevis.exampleapp.ui.base.model.ViewData

/**
 * Abstract, base class for all view models implemented in this example application.
 * It provides a mechanism that ease the way how a view model may indicate to its owner view
 * that the view data was changed and the view should be updated based on the new [ViewData] object
 * that posted by the view model.
 *
 * @constructor Creates a new instance.
 */
abstract class BaseViewModel : ViewModel() {
    //region Properties

    /**
     * Private, mutable backing property of the public [LiveData] property.
     */
    private val _viewData = MutableLiveData<ViewData>()

    /**
     * The [LiveData] object the owner view observes. It holds the latest [ViewData], that is the current
     * state of the owner view:
     * - the owner view is notified when a new [ViewData] object is posted and the view is at least started,
     * - a [ViewData] object posted while the view is stopped is delivered as soon as the view is started again,
     * - a new observer (e.g.: when the view is recreated after navigating back to it) receives the latest
     * [ViewData] object as soon as it becomes active.
     *
     * As a [ViewData] object describes the whole state of the view, only the latest one is relevant: if multiple
     * objects are posted before the view could be notified, only the last one is delivered.
     */
    val viewData: LiveData<ViewData> get() = _viewData
    //endregion

    //region Public Interface

    /**
     * Requests a view update by posting a new [ViewData] object to the owner view of the view model.
     * This method can be called from any thread.
     *
     * @param viewData The new [ViewData] object that should be used to update the owner view.
     */
    fun requestViewUpdate(viewData: ViewData) {
        _viewData.postValue(viewData)
    }
    //endregion
}
