package ai.tambo.foundation.ngoma.models

import ai.tambo.tmodeler.field.common.*
import ai.tambo.tmodeler.field.advanced.*
import ai.tambo.tmodeler.model.TModel
import ai.tambo.tmodeler.model.TMignore
import ai.tambo.tmodeler.ms.Tms

class MessageReactionModel : TModel<MessageReactionModel>() {

    var message = ModelField(MessageModel::class)
    var user = ModelField(UserModel::class)
    var emoji = TextField().default("")

    @TMignore var message_ by message
    @TMignore var user_ by user
    @TMignore var emoji_ by emoji

    companion object {
        val tms by lazy { Tms(MessageReactionModel::class) }
    }
}
