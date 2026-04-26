package com.princesv.learnkotlinflows.ui.theme.flowbuilders

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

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

val flowOfExampleFlow = flowOf(4,5,6)

/**
 *  <<3>> asFlow()
 *  - Similar to flowOf(), does not have any scope of async operations.
 *  - Synchronous operation. Has no coroutine scope or suspend context.
 *  - Used to emit values of a collection or array as stream of data.
 */

val asFlowExampleFlow = listOf(7,8,9).asFlow()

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

