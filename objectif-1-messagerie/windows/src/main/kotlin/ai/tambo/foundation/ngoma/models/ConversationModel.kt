package ai.tambo.foundation.ngoma.models

import ai.tambo.tmodeler.field.common.*
import ai.tambo.tmodeler.model.TModel
import ai.tambo.tmodeler.model.TMignore
import ai.tambo.tmodeler.ms.Tms

class ConversationModel : TModel<ConversationModel>() {

    var title = TextField().default("")
    var createdAt = IntField().default(0)

    @TMignore var title_ by title
    @TMignore var createdAt_ by createdAt

    companion object {
        val tms by lazy { Tms(ConversationModel::class) }
    }
}
