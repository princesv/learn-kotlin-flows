package com.princesv.learnkotlinflows.ui.theme.channels

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.time.LocalDateTime

/**
 * - Channels are also used to handle stream of data. The difference between a channel and stream is
 * that a channel is hot stream by default and flows are cold stream.
 * - Channel producers are independent of consumers and produce values whether of not any consumer
 * is listening to the values.
 * - If consumer attaches after a delay, they might lose the values emitted by the channel earlier.
 * - If channel.close() not done, the receiver launch{} block waits for value forever.
 */
fun main() = runBlocking{
    val channel = Channel<Int>()
    launch {
        for(i in 1..5){
            println("Producing value: $i")
            channel.send(i)
            delay(1000)
        }
        channel.close()
    }

    launch {
        for(value in channel){
            println("Received value: $value")
        }
    }
    Unit
    /*
    Output-
Producing value: 1
Received value: 1
(1 second delay)

Producing value: 2
Received value: 2
(1 second delay)

Producing value: 3
Received value: 3
(1 second delay)

Producing value: 4
Received value: 4
(1 second delay)

Producing value: 5
Received value: 5
     */
}