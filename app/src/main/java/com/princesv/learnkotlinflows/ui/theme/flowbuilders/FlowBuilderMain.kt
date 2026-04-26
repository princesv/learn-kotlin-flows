package com.princesv.learnkotlinflows.ui.theme.flowbuilders

import kotlinx.coroutines.runBlocking

fun main() = runBlocking{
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
}