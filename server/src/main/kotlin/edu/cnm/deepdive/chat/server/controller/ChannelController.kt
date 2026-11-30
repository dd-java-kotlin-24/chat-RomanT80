package edu.cnm.deepdive.chat.server.controller

import edu.cnm.deepdive.chat.server.model.entity.Channel
import edu.cnm.deepdive.chat.server.service.ChannelService
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.util.UUID


@RestController
@RequestMapping("channels")
class ChannelController(private val service: ChannelService) {

    @GetMapping(path=["/{key}"], produces = [MediaType.APPLICATION_JSON_VALUE])
    open fun get(@PathVariable key: UUID) : Channel {
        return service.get(key)
    }

    @GetMapping(produces = [MediaType.APPLICATION_JSON_VALUE])
    open fun list(): List<Channel>{
        TODO("Not yet implemented")

    }

    @PostMapping(
        consumes = [MediaType.APPLICATION_JSON_VALUE],
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    open fun add(@RequestBody channel: Channel): ResponseEntity<Channel> {
        val newChannel : Channel = service.add(channel)
        val url = WebMvcLinkBuilder.linkTo(
            WebMvcLinkBuilder.methodOn(javaClass).get(newChannel.externalKey!!)
        ).toUri()
        return ResponseEntity.created(url).body(newChannel)
    }

    @PutMapping(path = ["/{key}"],
        consumes = [MediaType.APPLICATION_JSON_VALUE],
        produces = [MediaType.APPLICATION_JSON_VALUE],
    )
    open fun update(@PathVariable key: UUID, @RequestBody channel: Channel): Channel {
        return service.update(key, channel)
    }
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping(path = ["/{key}"])
    open fun delete(key: UUID){
        service.delete(key)


    }
}