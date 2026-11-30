package edu.cnm.deepdive.chat.server.service

import edu.cnm.deepdive.chat.server.model.entity.Channel
import edu.cnm.deepdive.chat.server.repository.ChannelRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Isolation
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class ChannelServiceImpl(private val repository: ChannelRepository) : ChannelService {

    override fun list(): List<Channel> =
        repository.getChannelsByOrderByNameAsc().sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })

    override fun add(channel: Channel): Channel = repository.save(channel)

    @Transactional(isolation = Isolation.SERIALIZABLE)
    override fun update(key: UUID, channel: Channel): Channel {
        val existing = repository.getChannelByExternalKey(key)
            ?: throw NoSuchElementException("Channel $key does not exist")
        existing.name = channel.name
        existing.description = channel.description
        return repository.save(existing)
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    override fun delete(key: UUID) {
        val existing = repository.getChannelByExternalKey(key)
            ?: throw NoSuchElementException("Channel $key does not exist")
        repository.delete(existing)
    }
}
