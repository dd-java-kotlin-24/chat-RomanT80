package edu.cnm.deepdive.chat.server.service

import edu.cnm.deepdive.chat.server.model.entity.Channel
import edu.cnm.deepdive.chat.server.repository.ChannelRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoMoreInteractions
import org.mockito.Mockito.`when`
import java.util.UUID

class ChannelServiceImplTest {

    private val repository = mock(ChannelRepository::class.java)
    private val service = ChannelServiceImpl(repository)
    private val key = UUID.randomUUID()

    @Test
    fun `get returns the channel with the requested key`() {
        val channel = Channel("General")
        `when`(repository.getChannelByExternalKey(key)).thenReturn(channel)

        assertSame(channel, service.get(key))
        verify(repository).getChannelByExternalKey(key)
        verifyNoMoreInteractions(repository)
    }

    @Test
    fun `get throws when the key is missing`() {
        assertThrows(NoSuchElementException::class.java) { service.get(key) }

        verify(repository).getChannelByExternalKey(key)
        verifyNoMoreInteractions(repository)
    }

    @Test
    fun `list orders channels by name ignoring case`() {
        val alpha = Channel("alpha")
        val beta = Channel("Beta")
        `when`(repository.getChannelsByOrderByNameAsc()).thenReturn(listOf(beta, alpha))

        assertEquals(listOf(alpha, beta), service.list())
    }

    @Test
    fun `add returns the channel saved by the repository`() {
        val input = Channel("General", "Discussion")
        val saved = Channel(input.name, input.description).apply { externalKey = key }
        `when`(repository.save(input)).thenReturn(saved)

        assertSame(saved, service.add(input))
    }

    @Test
    fun `update saves the existing channel with the new name and description`() {
        val existing = Channel("Old", "Old description").apply {
            id = 42L
            externalKey = key
        }
        `when`(repository.getChannelByExternalKey(key)).thenReturn(existing)
        `when`(repository.save(existing)).thenReturn(existing)

        val updated = service.update(key, Channel("New"))

        assertSame(existing, updated)
        assertEquals("New", updated.name)
        assertNull(updated.description)
        assertEquals(42L, updated.id)
        assertEquals(key, updated.externalKey)
        verify(repository).save(existing)
    }

    @Test
    fun `update throws when the key is missing`() {
        assertThrows(NoSuchElementException::class.java) { service.update(key, Channel("New")) }

        verify(repository).getChannelByExternalKey(key)
        verifyNoMoreInteractions(repository)
    }

    @Test
    fun `delete removes the channel with the requested key`() {
        val existing = Channel("General")
        `when`(repository.getChannelByExternalKey(key)).thenReturn(existing)

        service.delete(key)

        verify(repository).delete(existing)
    }

    @Test
    fun `delete throws when the key is missing`() {
        assertThrows(NoSuchElementException::class.java) { service.delete(key) }

        verify(repository).getChannelByExternalKey(key)
        verifyNoMoreInteractions(repository)
    }
}
