package ai.tambo.foundation.ngoma.bridge

import ai.tambo.foundation.ngoma.models.*
import ai.tambo.tmodeler.scheduler.TGate
import ai.tambo.tmodeler.ms.ext.*
import ai.tambo.tmodeler.field.operation.*
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class MessagingBridgeTm(
    private val account: AccountBridge
) : MessagingBridge {

    private val conversationState =
        MutableStateFlow<List<Conversation>>(emptyList())

    override val conversations: StateFlow<List<Conversation>> =
        conversationState

    private val messageStates =
        java.util.concurrent.ConcurrentHashMap<Long, MutableStateFlow<List<Message>>>()

    private fun currentUserId(): Int? = account.user.value?.id

    private fun MessageModel.toMessage(
        reactions: Map<String, Int>
    ): Message {
        return Message(
            id = _id_.toLong(),
            conversationId = conversation_._id_.toLong(),
            authorId = author_._id_.toInt(),
            text = text_,
            time = time_,
            replyToId = if (replyTo.available())
                replyTo_._id_.toLong() else null,
            edited = edited_,
            deleted = deleted_,
            reactions = reactions
        )
    }

    fun refresh() {
        val userId = currentUserId()

        if (userId == null) {
            conversationState.value = emptyList()
            messageStates.values.forEach {
                it.value = emptyList()
            }
            return
        }

        TGate.data {
            val allMembers = ConversationMemberModel.tms.all()
            val memberships = allMembers
                .filter {
                    it.user.available() &&
                    it.conversation.available() &&
                    it.user_._id_.toInt() == userId
                }

            val allMessages = MessageModel.tms.all()

            conversationState.value = memberships.map { member ->
                val conv = member.conversation_
                val convId = conv._id_.toLong()

                val unread = allMessages.count {
                    it.conversation.available() &&
                    it.author.available() &&
                    it.conversation_._id_.toLong() == convId &&
                    it.author_._id_.toInt() != userId &&
                    it.time_ > member.lastReadAt_ &&
                    !it.deleted_
                }

                Conversation(
                    id = convId,
                    title = allMembers.filter { it.user.available() && it.conversation.available() && it.conversation_._id_.toLong() == convId && it.user_._id_.toInt() != userId }.map { it.user_.name_ }.distinct().joinToString(", ").ifBlank { conv.title_ },
                    unread = unread,
                    pinned = member.pinned_,
                    muted = member.muted_,
                    archived = member.archived_
                )
            }

            val allowedIds = conversationState.value
                .map { it.id }.toSet()

            val allReactions = MessageReactionModel.tms.all()

            messageStates.forEach { (convId, flow) ->
                flow.value = if (convId !in allowedIds) {
                    emptyList()
                } else {
                    allMessages.filter {
                        it.conversation.available() &&
                        it.author.available() &&
                        it.conversation_._id_.toLong() == convId
                    }.sortedBy { it.time_ }.map { model ->
                        val reactions = allReactions.filter {
                            it.message.available() &&
                            it.message_._id_ == model._id_
                        }.groupingBy { it.emoji_ }.eachCount()

                        model.toMessage(reactions)
                    }
                }
            }
        }
    }

    override fun messages(
        conversationId: Long
    ): StateFlow<List<Message>> {
        return messageStates.getOrPut(conversationId) {
            MutableStateFlow<List<Message>>(emptyList()).also {
                refresh()
            }
        }
    }

    override fun lastMessage(
        conversationId: Long
    ): Message? {
        return messages(conversationId).value.lastOrNull()
    }

    override fun createConversation(title: String): Long {
        val matches = account.users.value.filter {
            it.id != currentUserId() && it.name.equals(title.trim(), ignoreCase = true)
        }
        return if (matches.size == 1) createDirectConversation(matches.single().id) else 0L
    }

    fun createDirectConversation(recipientId: Int): Long = runBlocking {
        val userId = currentUserId() ?: return@runBlocking 0L
        if (recipientId == userId) return@runBlocking 0L
        val result = TGate.dataResult(0L) {
            val users = UserModel.tms.all()
            val owner = users.firstOrNull { it._id_.toInt() == userId } ?: return@dataResult 0L
            val recipient = users.firstOrNull { it._id_.toInt() == recipientId } ?: return@dataResult 0L
            val existing = ConversationMemberModel.tms.all()
                .filter { it.user.available() && it.conversation.available() }
                .groupBy { it.conversation_._id_.toLong() }
                .entries.firstOrNull { (_, members) ->
                    members.map { it.user_._id_.toInt() }.toSet() == setOf(userId, recipientId)
                }
            if (existing != null) return@dataResult existing.key
            val conv = ConversationModel().apply {
                title_ = recipient.name_
                createdAt_ = System.currentTimeMillis()
            }
            conv.save()
            ConversationMemberModel().apply {
                conversation_ = conv
                user_ = owner
                lastReadAt_ = System.currentTimeMillis()
            }.save()
            ConversationMemberModel().apply {
                conversation_ = conv
                user_ = recipient
            }.save()
            conv._id_.toLong()
        }
        refresh()
        result
    }

    override fun send(
        conversationId: Long,
        text: String,
        replyToId: Long?
    ) {
        val userId = currentUserId() ?: return
        if (text.isBlank()) return

        TGate.data {
            val member = ConversationMemberModel.tms.all()
                .firstOrNull {
                    it.user.available() &&
                    it.conversation.available() &&
                    it.user_._id_.toInt() == userId &&
                    it.conversation_._id_.toLong() == conversationId
                } ?: return@data

            val message = MessageModel().apply {
                conversation_ = member.conversation_
                author_ = member.user_
                text_ = text.trim()
                time_ = System.currentTimeMillis()
            }

            if (replyToId != null) {
                val parent = MessageModel.tms.all().firstOrNull {
                    it._id_.toLong() == replyToId &&
                    it.conversation.available() &&
                    it.conversation_._id_.toLong() == conversationId
                }

                if (parent != null) {
                    message.replyTo_ = parent
                }
            }

            message.save()
            refresh()
        }
    }

    override fun edit(messageId: Long, text: String) {
        val userId = currentUserId() ?: return
        if (text.isBlank()) return

        TGate.data {
            val message = MessageModel.tms.all().firstOrNull {
                it._id_.toLong() == messageId &&
                it.author.available() &&
                it.author_._id_.toInt() == userId &&
                !it.deleted_
            } ?: return@data

            message.text_ = text.trim()
            message.edited_ = true
            message.update()

            refresh()
        }
    }

    override fun delete(messageId: Long) {
        val userId = currentUserId() ?: return

        TGate.data {
            val message = MessageModel.tms.all().firstOrNull {
                it._id_.toLong() == messageId &&
                it.author.available() &&
                it.author_._id_.toInt() == userId
            } ?: return@data

            message.text_ = ""
            message.deleted_ = true
            message.update()

            refresh()
        }
    }

    override fun react(messageId: Long, emoji: String) {
        val userId = currentUserId() ?: return

        TGate.data {
            val message = MessageModel.tms.all().firstOrNull {
                it._id_.toLong() == messageId &&
                !it.deleted_
            } ?: return@data

            if (!message.conversation.available()) return@data

            val member = ConversationMemberModel.tms.all()
                .firstOrNull {
                    it.user.available() &&
                    it.conversation.available() &&
                    it.user_._id_.toInt() == userId &&
                    it.conversation_._id_ ==
                        message.conversation_._id_
                } ?: return@data

            val existing = MessageReactionModel.tms.all()
                .firstOrNull {
                    it.message.available() &&
                    it.user.available() &&
                    it.message_._id_.toLong() == messageId &&
                    it.user_._id_.toInt() == userId &&
                    it.emoji_ == emoji
                }

            if (existing != null) {
                existing.delete()
            } else {
                MessageReactionModel().apply {
                    message_ = message
                    user_ = member.user_
                    emoji_ = emoji
                }.save()
            }

            refresh()
        }
    }

    private fun updateMembership(
        conversationId: Long,
        change: (ConversationMemberModel) -> Unit
    ) {
        val userId = currentUserId() ?: return

        TGate.data {
            val member = ConversationMemberModel.tms.all()
                .firstOrNull {
                    it.user.available() &&
                    it.conversation.available() &&
                    it.user_._id_.toInt() == userId &&
                    it.conversation_._id_.toLong() == conversationId
                } ?: return@data

            change(member)
            member.update()
            refresh()
        }
    }

    override fun markRead(conversationId: Long) {
        updateMembership(conversationId) {
            it.lastReadAt_ = System.currentTimeMillis()
        }
    }

    override fun setPinned(conversationId: Long, value: Boolean) {
        updateMembership(conversationId) {
            it.pinned_ = value
        }
    }

    override fun setMuted(conversationId: Long, value: Boolean) {
        updateMembership(conversationId) {
            it.muted_ = value
        }
    }

    override fun setArchived(conversationId: Long, value: Boolean) {
        updateMembership(conversationId) {
            it.archived_ = value
        }
    }
}

fun MessagingBridge.createDirectConversation(recipientId: Int): Long =
    (this as? MessagingBridgeTm)?.createDirectConversation(recipientId) ?: 0L
