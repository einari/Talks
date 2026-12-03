package shop

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

/** Arc turns the @Command and @ReadModel types into HTTP endpoints; Chronicle stores the facts and builds the read models. */
@SpringBootApplication
class ShopApplication

fun main(args: Array<String>) {
    runApplication<ShopApplication>(*args)
}
