package com.princesv.learnkotlinflows.ui.theme.flows

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * - Any task that we program to be executed is a sequence of operations. If a task has operation/s
 * that are long running and is executed on a separate thread and the task waits for the completion
 * if this operation to execute further then this Task is called asynchronous.
 *
 * - The operation can be network operation or it can have delay because if requires user input.
 * We have concept of coroutines to define asynchronous tasks. If we program an asynchronous task as
 * a coroutine or suspendable function, then the thread allocated to this task gets free while the
 * dependency operation is executed and freed thread can be used for any other task execution if
 * tasks available in queue. This optimises performance of the application because un necessary
 * thread blocking is avoided.
 *
 * - Limitation with suspendable  coroutines are that they only return a final/single result.
 * There could be use cases in which a task need to return multiple values or continuous stream of
 * data e.g video stream, FM radio, mobile sending audio signal via bluetooth. Coroutines are not
 * the best tool for this use case. And hence there was a need for kotlin Flows.
 *
 * - For these scenarios, we need streams. Kotlin has a synchronous stream support using channels
 * (hot stream) and Flows (Cold stream)
 *
 * - Kotlin flows are a tool to handle asynchronous stream of data that can be emitted sequentially
 * and they are implemented using coroutines.
 */

fun simpleFlow1(): Flow<Int> = flow{
    emit(1)
    emit(2)
    emit(3)
}

//<---------------Real scenario example------------------------------------------------------------>

/**
 * If flows as a concept did not exist and users were to be returned as a list using simple coroutines,
 *  the entire list would have been sent at the end of 3 seconds when all values got emitted. Using
 *  flows we can optimise the data transfer mechanism as well.
 */
suspend fun getUser(index: Int): String{
    delay(1000)
    return "User: $index"
}

suspend fun usersFlow():Flow<String> = flow {
    emit(getUser(1))
    emit(getUser(2))
    emit(getUser(3))
}