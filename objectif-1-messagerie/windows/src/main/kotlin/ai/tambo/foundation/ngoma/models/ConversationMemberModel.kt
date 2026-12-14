package ai.tambo.foundation.ngoma.models

import ai.tambo.tmodeler.field.common.*
import ai.tambo.tmodeler.field.advanced.*
import ai.tambo.tmodeler.model.TModel
import ai.tambo.tmodeler.model.TMignore
import ai.tambo.tmodeler.ms.Tms

class ConversationMemberModel : TModel<ConversationMemberModel>() {

    var conversation = ModelField(ConversationModel::class)
    var user = ModelField(UserModel::class)
    var pinned = BoolField().default(false)
    var muted = BoolField().default(false)
    var archived = BoolField().default(false)
    var lastReadAt = IntField().default(0)

    @TMignore var conversation_ by conversation
    @TMignore var user_ by user
    @TMignore var pinned_ by pinned
    @TMignore var muted_ by muted
    @TMignore var archived_ by archived
    @TMignore var lastReadAt_ by lastReadAt

    companion object {
        val tms by lazy { Tms(ConversationMemberModel::class) }
    }
}
