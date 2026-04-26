package com.princesv.learnkotlinflows.ui.theme.flows

import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

/**
 * - This is a plain JVM main program/task. Dispatcher.Main is an android component and it needs a
 * UI thread. But Dispatchers.Default and IO can be used in plain JVM code.
 * - But if we simply do-
 * fun main()  {
 *     CoroutineScope(Dispatchers.IO).launch {
 *         jvmUserFlowConsumer()
 *     }
 * }
 * the main might launch coroutine and immediately after finish execution without waiting for
 * coroutine to finish execution. So program terminates with no output. To avoid this we can use run
 * Blocking.
 * - But this also fails
 * fun main() = runBlocking {
 *     CoroutineScope(Dispatchers.IO).launch {
 *         jvmUserFlowConsumer()
 *     }
 *     Unit
 * }
 * Because 'CoroutineScope(Dispatchers.IO).launch' launches a new coroutine scope that's independent
 * of parent run blocking. So again parent finishes execution and don't wait for launched coroutine
 * to execute and once program terminates, Program exits → coroutine gets killed → no output.
 *
 * - CoroutineScope(Dispatchers.IO) not a child of run blocking, No one is waiting for it
 * Fire-and-forget → JVM exits.
 *
 * - on the other hand launch inside run blocking is Child of runBlocking, runBlocking waits for it
 * Output appears. In this case launch is not even necessary but can be useful when using channels
 * where producer and consumers are both independent coroutines.
 *
 *
 */

fun main() = runBlocking {
    launch {
        jvmUserFlowConsumer()
    }
    Unit
}