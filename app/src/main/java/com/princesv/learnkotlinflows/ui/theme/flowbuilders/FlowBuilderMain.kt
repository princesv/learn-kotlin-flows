package com.princesv.learnkotlinflows.ui.theme.flowbuilders

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

fun main() = runBlocking {
    flowDefaultBuilder.collect {
        println("flowDefaultBuilder: $it")
    }

    flowOfExampleFlow.collect {
        println("flowOfExampleFlow: $it")
    }

    asFlowExampleFlow.collect {
        println("asFlowExampleFlow: $it")
    }
    channelFlowExampleFlow.collect {
        println("channelFlowExampleFlow: $it")
        /*
        Actual output-
channelFlowExampleFlow: 1
channelFlowExampleFlow: a
channelFlowExampleFlow: 2
channelFlowExampleFlow: b
channelFlowExampleFlow: 3
channelFlowExampleFlow: c
         */
    }

    //<----- CallbackFlow ------------------------------------------------------------------------>
    val job = launch {
        callBackFlowExampleFlow().collect {
            println("callBackFlowExampleFlow: $it")
        }
    }
    delay(2500)
    job.cancel()
    //Call back flows are cancelable and 'awaitCall' executes and all resources freed safely.

    //<----- CallbackFlow ------------------------------------------------------------------------>

    emptyFlowExampleFlow.collect {
        //never executed
    }

    /**
     * IMPORTANT: Why take(3)? If removed, we get compilating error because Unit is expected to be
     * returned by main.
     * - mutableStateFlow is an indefinite collector that's effectively equivalent to while(true){...}
     * It represents an ongoing state and there's always a possibility of future updates.
     * - mutableStateFlow is normally launched in-
     * lifecycleScope
     * viewModelScope
     * These scopes cancel automatically.
     * - All the other flows above are cold and main pauses while their collection happens.
     * after all value emissions are done for a flow, collection finishes and main starts execution again.
     * mutableStateFlow.collect() keeps waiting forever for future updates.
     * - fun main() = runBlocking { }
     * blocks the entire program until everything inside finishes.
     * If one collection never finishes:
     * runBlocking never finishes
     * main() never exits
     * program keeps running
     * - In Android this is normal:
     * lifecycleScope.launch {
     *     stateFlow.collect { }
     * }
     * is expected to stay alive.
     * Why?
     * Because UI state should continuously update.
     * The app lifecycle eventually cancels it.
     *
     * But CLI main() is different
     * Console apps usually:
     * run tasks
     * finish
     * exit
     * Infinite flows prevent exit.
     * - if take(3) and one value emitted, program waits indefinitely for 2 more values.
     */
    mutableStateFlowExampleFlow.take(1).collect {
        println("mutableStateFlowExampleFlow 1: $it")
    }
    //Alternate method. We can launch another independent coroutine. Same as callback method.
    val job2 = launch {
        mutableStateFlowExampleFlow.collect {
            println("mutableStateFlowExampleFlow 2: $it")
        }
    }
    delay(3000)
    // also If I don't cancel job2, program runs indefinitely to collect values.
    job2.cancel()

    //<----MutableSharedFlow----------------------------------------------------------------------->
    /*
    We launch collector on a separate independent coroutine so collector is registered and main is
    freed so delay(3000) is executed followed by emit statement. if collecting on main thread then
    it is blocked until value is emitted (take(1) needed in that case) and there would be no way to
    emit  in that case after initializing collector.
     */
    launch {
        mutableSharedFlowExampleFlow.collect {
            println("mutableSharedFlowExampleFlow: $it")
        }
    }
    delay(3000)
    _mutableSharedFlowExampleFlow.emit(5)
    //<----MutableSharedFlow----------------------------------------------------------------------->
}