package com.princesv.learnkotlinflows.ui.theme.flows

import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.forEach
import kotlinx.coroutines.launch
import kotlin.math.log

/**
 * - Flows are cold streams. Whether the producer will produce data or not depends on if there is a
 * consumer requesting for data. An instance of producer is created only when there is a legit
 * consumer requesting for it.
 */

fun consumer1() {
    CoroutineScope(Dispatchers.Main).launch {
        simpleFlow1().collect {
            Log.d("Value emitted by simpleFlow1", it.toString())
        }
    }
    /*
Output- ( All values emitted instantaneously )

2026-04-25 22:02:08.110 11857-11857 Value emit...impleFlow1 com.princesv.learnkotlinflows        D  1
2026-04-25 22:02:08.111 11857-11857 Value emit...impleFlow1 com.princesv.learnkotlinflows        D  2
2026-04-25 22:02:08.111 11857-11857 Value emit...impleFlow1 com.princesv.learnkotlinflows        D  3
 */
}

fun userFlowConsumer() {
    CoroutineScope(Dispatchers.Main).launch {
        usersFlow().collect {
            Log.d("Values emitted by usersFlow", it)
        }
    }
    /*
    Output- ( Values emitted at 1 second intervals)
2026-04-25 22:18:56.796 12258-12258 Values emi... usersFlow com.princesv.learnkotlinflows        D  User: 1
2026-04-25 22:18:57.799 12258-12258 Values emi... usersFlow com.princesv.learnkotlinflows        D  User: 2
2026-04-25 22:18:58.803 12258-12258 Values emi... usersFlow com.princesv.learnkotlinflows        D  User: 3
     */
}