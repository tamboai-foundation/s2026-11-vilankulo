package ai.tambo.foundation.ngoma.bridge

import ai.tambo.foundation.ngoma.models.*
import ai.tambo.tmodeler.scheduler.TGate
import ai.tambo.tmodeler.ms.ext.*
import ai.tambo.tmodeler.field.operation.*
import ai.tambo.tmodeler.field.media.utils.TFile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.runBlocking
import java.io.File
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class VideoBridgeTm(
    private val account: AccountBridge
) : VideoBridge {

    private val postState =
        MutableStateFlow<List<Post>>(emptyList())

    override val posts: StateFlow<List<Post>> = postState

    private val commentStates =
        ConcurrentHashMap<Long, MutableStateFlow<List<PostComment>>>()

    private fun currentUserId(): Int? =
        account.user.value?.id

    private fun PostModel.toPost(likes: Set<Int>): Post {
        return Post(
            id = _id_.toLong(),
            authorId = author_._id_.toInt(),
            caption = caption_,
            mediaPath = medias_.firstOrNull()?.file_?.path() ?: "",
            time = time_,
            edited = edited_,
            likes = likes
        )
    }

    fun refresh() {
        if (currentUserId() == null) {
            postState.value = emptyList()
            commentStates.values.forEach {
                it.value = emptyList()
            }
            return
        }

        TGate.data {
            val allLikes = PostLikeModel.tms.all()
            val allComments = PostCommentModel.tms.all()
            val allCommentLikes = CommentLikeModel.tms.all()

            postState.value = PostModel.tms.all()
                .filter { it.author.available() }
                .sortedByDescending { it.time_ }
                .map { model ->
                    val likes = allLikes.filter {
                        it.post.available() &&
                        it.user.available() &&
                        it.post_._id_ == model._id_
                    }.map {
                        it.user_._id_.toInt()
                    }.toSet()

                    model.toPost(likes)
                }

            commentStates.forEach { (postId, flow) ->
                flow.value = allComments.filter {
                    it.post.available() &&
                    it.author.available() &&
                    it.post_._id_.toLong() == postId
                }.sortedBy { it.time_ }.map { model ->

                    val likes = allCommentLikes.filter {
                        it.comment.available() &&
                        it.user.available() &&
                        it.comment_._id_ == model._id_
                    }.map {
                        it.user_._id_.toInt()
                    }.toSet()

                    PostComment(
                        id = model._id_.toLong(),
                        postId = postId,
                        authorId = model.author_._id_.toInt(),
                        text = model.text_,
                        time = model.time_,
                        parentId = if (model.parent.available())
                            model.parent_._id_.toLong()
                        else null,
                        edited = model.edited_,
                        deleted = model.deleted_,
                        likes = likes
                    )
                }
            }
        }
    }

    override fun comments(
        postId: Long
    ): StateFlow<List<PostComment>> {
        val flow = commentStates.computeIfAbsent(postId) {
            MutableStateFlow<List<PostComment>>(emptyList())
        }
        refresh()
        return flow
    }

    override fun publish(
        caption: String,
        mediaPath: String?
    ): Post = runBlocking {

        val userId = currentUserId()
            ?: error("Connexion requise.")

        val result = TGate.dataResult<Post?>(null) {
            val author = UserModel.tms.all().firstOrNull {
                it._id_.toInt() == userId
            } ?: return@dataResult null

            val model = PostModel().apply {
                author_ = author
                caption_ = caption.trim()
                time_ = System.currentTimeMillis()
            }

            if (!mediaPath.isNullOrBlank()) {
                val source = File(mediaPath)
                require(source.isFile) {
                    "Fichier introuvable."
                }

                val directory = File("./data/media")
                directory.mkdirs()

                val destination = File(
                    directory,
                    UUID.randomUUID().toString() +
                        "-" + source.name
                )

                source.copyTo(destination)

                val media = MediaModel().apply {
                    file_ = TFile.fromPath(destination.absolutePath)
                    type_ = if (source.extension.lowercase() in listOf("png", "jpg", "jpeg", "webp"))
                        MediaType.IMAGE else MediaType.VIDEO
                    label_ = source.name
                }

                media.save()
                model.medias_ = listOf(media)
            }

            model.save()
            model.toPost(emptySet())

        } ?: error("Impossible de publier.")

        refresh()
        result
    }

    override fun editPost(postId: Long, caption: String) {
        val userId = currentUserId() ?: return

        TGate.data {
            val post = PostModel.tms.all().firstOrNull {
                it._id_.toLong() == postId &&
                it.author.available() &&
                it.author_._id_.toInt() == userId
            } ?: return@data

            post.caption_ = caption.trim()
            post.edited_ = true
            post.update()

            refresh()
        }
    }

    override fun removePost(postId: Long) {
        val userId = currentUserId() ?: return

        TGate.data {
            val post = PostModel.tms.all().firstOrNull {
                it._id_.toLong() == postId &&
                it.author.available() &&
                it.author_._id_.toInt() == userId
            } ?: return@data

            val comments = PostCommentModel.tms.all().filter {
                it.post.available() &&
                it.post_._id_.toLong() == postId
            }

            val commentIds = comments.map {
                it._id_
            }.toSet()

            CommentLikeModel.tms.all().filter {
                it.comment.available() &&
                it.comment_._id_ in commentIds
            }.forEach { it.delete() }

            comments.sortedByDescending {
                it.time_
            }.forEach { it.delete() }

            PostLikeModel.tms.all().filter {
                it.post.available() &&
                it.post_._id_.toLong() == postId
            }.forEach { it.delete() }

            val medias = post.medias_.toList()

            post.delete()

            medias.forEach { it.delete() }

            refresh()
        }
    }

    override fun toggleLike(postId: Long) {
        val userId = currentUserId() ?: return

        TGate.data {
            val post = PostModel.tms.all().firstOrNull {
                it._id_.toLong() == postId
            } ?: return@data

            val user = UserModel.tms.all().firstOrNull {
                it._id_.toInt() == userId
            } ?: return@data

            val existing = PostLikeModel.tms.all().firstOrNull {
                it.post.available() &&
                it.user.available() &&
                it.post_._id_.toLong() == postId &&
                it.user_._id_.toInt() == userId
            }

            if (existing != null) {
                existing.delete()
            } else {
                PostLikeModel().apply {
                    post_ = post
                    user_ = user
                    pairKey_ = "${post.id}-${user.id}"
                }.save()
            }

            refresh()
        }
    }

    override fun addComment(
        postId: Long,
        text: String,
        parentId: Long?
    ) {
        val userId = currentUserId() ?: return
        if (text.isBlank()) return

        TGate.data {
            val post = PostModel.tms.all().firstOrNull {
                it._id_.toLong() == postId
            } ?: return@data

            val author = UserModel.tms.all().firstOrNull {
                it._id_.toInt() == userId
            } ?: return@data

            val comment = PostCommentModel().apply {
                post_ = post
                author_ = author
                text_ = text.trim()
                time_ = System.currentTimeMillis()
            }

            if (parentId != null) {
                val parent = PostCommentModel.tms.all()
                    .firstOrNull {
                        it._id_.toLong() == parentId &&
                        it.post.available() &&
                        it.post_._id_.toLong() == postId &&
                        !it.deleted_
                    } ?: return@data

                comment.parent_ = parent
            }

            comment.save()
            refresh()
        }
    }

    override fun editComment(commentId: Long, text: String) {
        val userId = currentUserId() ?: return
        if (text.isBlank()) return

        TGate.data {
            val comment = PostCommentModel.tms.all()
                .firstOrNull {
                    it._id_.toLong() == commentId &&
                    it.author.available() &&
                    it.author_._id_.toInt() == userId &&
                    !it.deleted_
                } ?: return@data

            comment.text_ = text.trim()
            comment.edited_ = true
            comment.update()

            refresh()
        }
    }

    override fun removeComment(commentId: Long) {
        val userId = currentUserId() ?: return

        TGate.data {
            val comment = PostCommentModel.tms.all()
                .firstOrNull {
                    it._id_.toLong() == commentId &&
                    it.author.available() &&
                    it.author_._id_.toInt() == userId
                } ?: return@data

            comment.text_ = ""
            comment.deleted_ = true
            comment.update()

            refresh()
        }
    }

    override fun toggleCommentLike(commentId: Long) {
        val userId = currentUserId() ?: return

        TGate.data {
            val comment = PostCommentModel.tms.all()
                .firstOrNull {
                    it._id_.toLong() == commentId &&
                    !it.deleted_
                } ?: return@data

            val user = UserModel.tms.all().firstOrNull {
                it._id_.toInt() == userId
            } ?: return@data

            val existing = CommentLikeModel.tms.all()
                .firstOrNull {
                    it.comment.available() &&
                    it.user.available() &&
                    it.comment_._id_.toLong() == commentId &&
                    it.user_._id_.toInt() == userId
                }

            if (existing != null) {
                existing.delete()
            } else {
                CommentLikeModel().apply {
                    comment_ = comment
                    user_ = user
                    pairKey_ = "${comment.id}-${user.id}"
                }.save()
            }

            refresh()
        }
    }
}

