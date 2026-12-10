/*
 * Nevis Mobile Authentication SDK Example App
 *
 * Copyright © 2023-2026. Nevis Security AG. All rights reserved.
 */

package ch.nevis.exampleapp.ui.navigation

import android.os.Handler
import android.os.Looper
import androidx.lifecycle.LifecycleOwner
import androidx.navigation.NavDirections

/**
 * Default implementation of [NavigationDispatcher] interface.
 *
 * A navigation request is a one-off event, it must be handled exactly once. This implementation keeps the
 * requests in a queue and dispatches them to the current subscriber in the order they were requested:
 * - if there is a subscriber, a request is dispatched immediately,
 * - if there is no subscriber (e.g.: the application is in the background, or the previous view has
 * already unsubscribed but the next one has not subscribed yet), the requests are kept and dispatched as soon
 * as a [LifecycleOwner] subscribes.
 *
 * This way neither a request is lost nor a later request overwrites an earlier one.
 *
 * @constructor Creates a new instance.
 */
class NavigationDispatcherImpl : NavigationDispatcher {
    //region Properties

    /**
     * A [Handler] of the main thread. A navigation request received on another thread is posted to the main
     * thread, all other members of this class are accessed only from the main thread.
     */
    private val mainHandler = Handler(Looper.getMainLooper())

    /**
     * The navigation requests those are not dispatched yet, in the order they were requested.
     */
    private val pendingNavigations = ArrayDeque<NavDirections>()

    /**
     * The current subscriber, or `null` if no [LifecycleOwner] is subscribed.
     */
    private var subscriber: Subscriber? = null

    /**
     * A flag that tells whether the dispatching of the pending navigation requests is in progress.
     */
    private var isDispatching = false
    //endregion

    //region NavigationDispatcher
    override fun requestNavigation(navDirections: NavDirections) {
        if (!Looper.getMainLooper().isCurrentThread) {
            mainHandler.post { requestNavigation(navDirections) }
            return
        }

        pendingNavigations.addLast(navDirections)
        dispatchPendingNavigations()
    }

    override fun subscribe(viewLifecycleOwner: LifecycleOwner, block: (NavDirections) -> Unit) {
        subscriber = Subscriber(viewLifecycleOwner, block)
        dispatchPendingNavigations()
    }

    override fun unsubscribe(viewLifecycleOwner: LifecycleOwner) {
        // Only the current subscriber can unsubscribe, a subscriber that was already replaced by another one
        // must not remove its successor.
        if (subscriber?.viewLifecycleOwner === viewLifecycleOwner) {
            subscriber = null
        }
    }
    //endregion

    //region Private Interface

    /**
     * Dispatches the pending navigation requests to the current subscriber in the order they were requested.
     * The dispatching stops if there is no subscriber (anymore), the remaining requests are kept for the
     * next subscriber.
     */
    private fun dispatchPendingNavigations() {
        if (isDispatching) {
            // A navigation was requested while a previous one is being dispatched. The new request is already
            // in the queue, it will be dispatched by the loop below that is already running.
            return
        }

        isDispatching = true
        try {
            while (true) {
                val currentSubscriber = subscriber ?: break
                val navDirections = pendingNavigations.removeFirstOrNull() ?: break
                currentSubscriber.block(navDirections)
            }
        } finally {
            isDispatching = false
        }
    }
    //endregion

    //region Subscriber

    /**
     * Represents a subscriber of this [NavigationDispatcher].
     *
     * @constructor Creates a new instance.
     * @param viewLifecycleOwner The [LifecycleOwner] that subscribed, it identifies the subscriber.
     * @param block The lambda block that is called with the dispatched [NavDirections] objects.
     */
    private class Subscriber(val viewLifecycleOwner: LifecycleOwner, val block: (NavDirections) -> Unit)
    //endregion
}
