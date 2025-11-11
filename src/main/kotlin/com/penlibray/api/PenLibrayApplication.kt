package com.penlibray.api

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class PenLibrayApplication

fun main(args: Array<String>) {
    runApplication<PenLibrayApplication>(*args)
}
