package edu.cnm.deepdive.chat.server.controller

import edu.cnm.deepdive.chat.server.model.entity.Channel
import edu.cnm.deepdive.chat.server.service.ChannelService
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID


@RestController
@RequestMapping("channels")
class ChannelController(private val service: ChannelService) {

    @GetMapping(produces = [MediaType.APPLICATION_JSON_VALUE])
    open fun get(key: UUID) : Channel {

    }

    @GetMapping(produces = [MediaType.APPLICATION_JSON_VALUE])
    open fun list(): List<Channel>{
        TODO("Not yet implemented")

    }

    @PostMapping(
        consumes = [MediaType.APPLICATION_JSON_VALUE],
        produces = [MediaType.APPLICATION_JSON_VALUE])
    open fun add(@RequestBody channel: Channel): ResponseEntity<Channel> {
        TODO("Not yet implemented")
    }

    @PutMapping(path = ["/{key}"],
        consumes = [MediaType.APPLICATION_JSON_VALUE],
        produces = [MediaType.APPLICATION_JSON_VALUE],
    )
    open fun update(@PathVariable key: UUID, @RequestBody channel: Channel): Channel {
        TODO("Not yet implemented")
    }
    @DeleteMapping(path = ["/{key}"])
    open fun delete(key: UUID){
        TODO("Not yet implemented")

    }
}