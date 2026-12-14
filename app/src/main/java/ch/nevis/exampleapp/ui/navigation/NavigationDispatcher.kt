/*
 * Nevis Mobile Authentication SDK Example App
 *
 * Copyright © 2023-2026. Nevis Security AG. All rights reserved.
 */

package ch.nevis.exampleapp.ui.navigation

import androidx.annotation.MainThread
import androidx.lifecycle.LifecycleOwner
import androidx.navigation.NavDirections

/**
 * Interface declaration of a navigation dispatcher. The purpose of this interface and its implementation
 * is to provide a possibility for [LifecycleOwner] instances, typically [androidx.fragment.app.Fragment]
 * instances to receive navigation requests from outside their scope. Once a [LifecycleOwner] subscribes,
 * it will receive the [NavDirections] objects requested using the [NavigationDispatcher.requestNavigation]
 * by any object that has the instance of the implementation of [NavigationDispatcher]. Of course the navigation
 * must be requested from the same [NavigationDispatcher] the [LifecycleOwner] object subscribed for.
 *
 * **IMPORTANT:** It is strongly suggested:
 * - The implementation of [NavigationDispatcher] interface is injected as a singleton everywhere it intended to be used.
 * - Only one, the visible [LifecycleOwner], [androidx.fragment.app.Fragment] should be subscribed at a time.
 *
 * This is the way this example application is designed, implemented. The [NavigationDispatcherImpl] is injected as a
 * singleton by Dagger Hilt, each view implements the [ch.nevis.exampleapp.ui.base.BaseFragment] and the
 * [ch.nevis.exampleapp.ui.base.BaseFragment] subscribes to [NavigationDispatcher] in the [androidx.fragment.app.Fragment.onResume]
 * method and unsubscribes in [androidx.fragment.app.Fragment.onPause] method.
 *
 * A navigation request is a one-off event: each requested [NavDirections] object is dispatched exactly once. The requests
 * made while no [LifecycleOwner] is subscribed (e.g.: the application is in the background) are not lost, they are dispatched
 * in the order they were requested as soon as a [LifecycleOwner] subscribes.
 */
interface NavigationDispatcher {
    /**
     * Subscribes for [NavDirections] objects dispatched by this [NavigationDispatcher]. The [NavDirections] objects
     * requested while there was no subscriber are dispatched to the new subscriber immediately. Must be called from the
     * main thread.
     *
     * @param viewLifecycleOwner The [LifecycleOwner] that subscribes for [NavDirections] objects.
     * @param block The lambda block that will be called with the [NavDirections] objects.
     */
    @MainThread
    fun subscribe(viewLifecycleOwner: LifecycleOwner, block: (NavDirections) -> Unit)

    /**
     * Unsubscribes from this [NavigationDispatcher] instance. Must be called from the main thread.
     *
     * @param viewLifecycleOwner The [LifecycleOwner] that unsubscribes from this [NavigationDispatcher] instance.
     */
    @MainThread
    fun unsubscribe(viewLifecycleOwner: LifecycleOwner)

    /**
     * Request a navigation. The requested [NavDirections] will be dispatched to the subscribed [LifecycleOwner] instance,
     * or to the next one that subscribes if there is no subscriber at the moment. Can be called from any thread, the
     * [NavDirections] object is always dispatched on the main thread.
     *
     * @param navDirections The requested [NavDirections] object.
     */
    fun requestNavigation(navDirections: NavDirections)
}
