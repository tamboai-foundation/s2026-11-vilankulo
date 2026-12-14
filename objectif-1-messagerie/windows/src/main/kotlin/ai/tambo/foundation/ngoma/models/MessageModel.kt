package ai.tambo.foundation.ngoma.models

import ai.tambo.tmodeler.field.common.*
import ai.tambo.tmodeler.field.advanced.*
import ai.tambo.tmodeler.model.TModel
import ai.tambo.tmodeler.model.TMignore
import ai.tambo.tmodeler.ms.Tms

class MessageModel : TModel<MessageModel>() {

    var conversation = ModelField(ConversationModel::class)
    var author = ModelField(UserModel::class)
    var text = TextField().default("")
    var time = IntField().default(0)
    var replyTo = ModelField(MessageModel::class)
    var edited = BoolField().default(false)
    var deleted = BoolField().default(false)

    @TMignore var conversation_ by conversation
    @TMignore var author_ by author
    @TMignore var text_ by text
    @TMignore var time_ by time
    @TMignore var replyTo_ by replyTo
    @TMignore var edited_ by edited
    @TMignore var deleted_ by deleted

    companion object {
        val tms by lazy { Tms(MessageModel::class) }
    }
}
