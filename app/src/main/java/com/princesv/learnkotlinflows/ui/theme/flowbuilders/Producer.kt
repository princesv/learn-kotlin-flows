package com.princesv.learnkotlinflows.ui.theme.flowbuilders

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import java.lang.Thread.sleep

/**
 *  Flow builders define different ways in which we can create a flow based on our use case.
 *  How do I produce stream of values?
 */

/** <<1>> flow{}
 * - The most basic way is the one we have been using. 'flow{}'
 * - Runs in a suspending context. Equivalent to suspend fun getFlowDefaultBuilder. Needs to be
 * called form another suspend function or coroutine. It can itself call other suspend functions.
 * - Emits values sequentially.
 * - IMPORTANT: We can not emit from another coroutine inside flow Because flow {} enforces
 * structured concurrency + sequential emission
 */

val flowDefaultBuilder = flow {
    emit(1)
    emit(2)
    emit(3)
}

/** <<2>> flowOf()
 * - Simplest builder used in cases where we already know the values to be emitted and no async
 * operations are required.
 * - flowOf(1,fetchAsyncResult(),2) ❌ NOT ALLOWED
 */

val flowOfExampleFlow = flowOf(4, 5, 6)

/**
 *  <<3>> asFlow()
 *  - Similar to flowOf(), does not have any scope of async operations.
 *  - Synchronous operation. Has no coroutine scope or suspend context.
 *  - Used to emit values of a collection or array as stream of data.
 */

val asFlowExampleFlow = listOf(7, 8, 9).asFlow()

/**
 * <<4>> channelFlow()
 * - Channel flow is where flows stop being a sequential stream of data and become concurrent data
 * pipeline. It allows concurrent emissions using coroutines.
 * - The core idea here is Flow+channel+ multiple Coroutines. All coroutines can emit safely and
 * the values are merged into a single flow.
 * - Even though channel used under the hood, channelFlow itself is still a cold flow. No value
 * emitted if there is no consumer requesting it.
 * - All launched coroutines are tied to flow lifecycle. When collection stops, coroutines cancel
 * automatically. Channel flow completes only when all child coroutines finish emitting data.
 * - Order across flows is not guaranteed but within a coroutine order is retained.
 */

val channelFlowExampleFlow = channelFlow {
    launch(Dispatchers.IO) {
        send("1")
        delay(1000)
        send("2")
        delay(1000)
        send("3")
    }
    /**
     *Launching a separate CoroutineScope might now work because that would be an independent scope
     *and not a child of ChannelFlow hence channelFlow will not wait for independent coroutines to
     *finish execution.
     **/
    launch(Dispatchers.IO) {
        send("a")
        delay(1500)
        send("b")
        delay(1000)
        send("c")
    }
    /*Expected- 1, a, 2, b, 3, c */
}

/**
 * <<5>> callbackFlow {}
 * - Lets see what exact type of cases this flow helps us implement with ease.
 * - Typical callback-based API looks like this:
 *
 * interval locationListener{
 *   fun onLocationUpdate(lat:Double, lng:Double)
 * }
 *
 * and is used like-
 *
 * locationManager.registerListener(listener)
 *
 * - This API pushes data whenever it updates. We don't control when it emits. This is against
 * the conventional flow patterns where we request data process and data is emitted by flow as and when
 * our request is successful. In this case the locationManager decides when to emit new data.
 *
 * - Above mechanism used to be implemented without flows but the approach had limitations. We
 * must manually manage registering listener, removing listener, thread safety, lifecycle clean up.
 * Flows come with a concept of callBack flows where we can convert call back based listener pattern
 * api values into stream of data much conveniently and handling all above mentioned limitations.
 *
 * - External system ──> callback ──> trySend() ──> Flow ──> collect()
 *
 * - If we cancel the coroutine that collects the values, the producers 'awaitClose' runs and clean up
 * happens, listener is removed and hence no leaks.
 *
 * - flow {} → I produce values
 * channelFlow {} → multiple coroutines produce values
 * callbackFlow {} → external system produces values
 */

class FakeLocationManager(){
    var listener: ((Int) -> Unit) ?= null

    fun observeLocationChange(listener: ((Int) -> Unit)){
        this.listener = listener
        CoroutineScope(Dispatchers.IO).launch {
            for(i in 1..5){
                delay(1000)
                listener(i)
            }
        }
    }

    fun stop(){
        listener = null
    }
}

fun callBackFlowExampleFlow(): Flow<Int> = callbackFlow {
    val manager = FakeLocationManager()
    manager.observeLocationChange {
        trySend(it)
        /**
         * - 'trySend' is not a suspend function where as flow's 'send' is. Because callbacks are
         * non suspend in nature. Adding coroutine and using send can lead to race conditions and
         * extra overhead.
         * - Benefits:
         * ✅ Non-blocking
         * ✅ Thread-safe
         * ✅ Works from ANY thread
         * ✅ No coroutine needed
         *
         * - trySend() is used because callbacks must be non-blocking, thread-safe, and immediate.
         *
         * - Can we check if try send was successful?
         * Yes!
         *  val result = trySend(value)
         *  if (result.isFailure) {
         *     // handle drop / retry / log
         * }
         */
    }
    awaitClose {
        manager.stop()
    }
}

/**
 * <<6>> EmptyFlow {}
 * - A flow that emit nothing. Useful in deal with real projects edge cases gracefully that expects
 * a flow but there is no data supposed to be emitted.
 *
 * - Example:
 * fun getUserFlow(isLoggedIn: Boolean): Flow<User> {
 *     return if (isLoggedIn) {
 *         userRepository.userFlow()
 *     } else {
 *         emptyFlow()
 *     }
 * }
 *
 * - null = absence of Flow
 * emptyFlow() = a real Flow with zero emissions. This distinction matters a LOT in reactive systems.
 */

val emptyFlowExampleFlow = emptyFlow<Int>()

/**
 * <<7>> Mutable state flow {}
 * - Hot Flow. Why? It holds one single state value at all point of time. Independent of any collector.
 * It will still hold its value even if there is no collector observing it.
 * - val counter = MutableStateFlow(0). It always has:
 * A current value
 * Latest state
 * Replay of latest state to new collectors. Whenever collector starts collecting its value. It
 * immediately receives its latest value.
 * - It requires an initial value.
 * - Duplicate values are ignored. if assigned same value, second emission may not trigger collectors.
 * because state didn't change.
 */

val mutableStateFlowExampleFlow = MutableStateFlow(0)

/**
 * <<8>> MutableSharedFlow {}
 * - It is a broadcast event stream. Unlike MutableStateFlow, it does not need an initial value,
 * no single 'current state', not used for state but for events.
 * - ⚡ Key difference from StateFlow
 * Feature	              |StateFlow	      |SharedFlow
 * Holds latest state     |✅ Yes	          |❌ Optional
 * Requires initial value |✅ Yes	          |❌ No
 * Emits duplicates	      |❌ Usually ignored |✅ Yes
 * Best for	              |State	          |Events
 *
 * - Why MutableStateFlow are bad for events?
 *   > val toastFlow = MutableStateFlow("Saved!")
 *   > Rotate screen
 *   > Now collector starts
 *   > Toast shows again
 *   > Why? Because StateFlow replays latest state.
 * - How MutableSharedFlow solves this problem?
 *   >Event emitted once
 *   >No replay unless configured
 * -Perfect for:
 *   >Toasts
 *   >Navigation
 *   >Snackbar
 *   >One-time events
 *  - StateFlow is basically:
 *    SharedFlow(replay = 1) + Events emitted even if the new value is a duplicate of previously
 *    emitted value. In MutableStateFlow duplicate values are ignored because its effectively same
 *    state but here they are treated as individual independent events. (State vs event)
 */
val _mutableSharedFlowExampleFlow = MutableSharedFlow<Int>()
val mutableSharedFlowExampleFlow = _mutableSharedFlowExampleFlow.asSharedFlow()

