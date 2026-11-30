package io.github.luchiancode.theta_drift_api

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@EnableScheduling
@SpringBootApplication
class ThetaDriftApiApplication

fun main(args: Array<String>) {
	runApplication<ThetaDriftApiApplication>(*args)
}
