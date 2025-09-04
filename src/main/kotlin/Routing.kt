package id.neotica

import id.neotica.model.Animals
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.request.receive
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.util.UUID

fun Application.configureRouting() {
    val animalsDummy = mutableListOf(
        Animals(id = randomId(), "Shark")
    )
    routing {
        get("/") {
            call.respondText("Hello World!")
        }
        get("/demo") {
            call.respond("Demoing our app!")
        }
        get("/animals") {
            call.respond(animalsDummy)
        }
        post("/animals") {
            val animalName = call.receive<String>()

            if (animalName.isEmpty()) {
                call.respond(HttpStatusCode.BadRequest, "Animal name is missing!")
                return@post
            }

            val newAnimal = Animals(
                randomId(),
                animalName
            )

            animalsDummy.add(newAnimal)
            call.respond(HttpStatusCode.Created, newAnimal)
        }
        put("/animals/{id}") {
            val animalId = call.parameters["id"]
                ?: return@put call.respond(HttpStatusCode.BadRequest, "Missing ID")

            val updatedName = call.receive<String>()

            val oldAnimal = animalsDummy.find { it.id == animalId }

            if (oldAnimal == null) {
                return@put call.respond(HttpStatusCode.NotFound, "Animal not found")
            }

            val editedAnimal = Animals(
                oldAnimal.id,
                updatedName
            )

            animalsDummy.removeIf { it.id == animalId }
            animalsDummy.add(editedAnimal)

            call.respond(updatedName)
        }
        delete("/animals/{id}") {
            val animalId = call.parameters["id"]
                ?: return@delete call.respond(HttpStatusCode.BadRequest, "Missing ID")

            val oldAnimal = animalsDummy.find { it.id == animalId }

            if (oldAnimal == null) {
                return@delete call.respond(HttpStatusCode.NotFound, "Animal not found")
            }

            animalsDummy.removeIf { it.id == animalId }

            call.respond("${oldAnimal.name} is deleted.")
        }
    }
}

fun randomId(): String = UUID.randomUUID().toString()