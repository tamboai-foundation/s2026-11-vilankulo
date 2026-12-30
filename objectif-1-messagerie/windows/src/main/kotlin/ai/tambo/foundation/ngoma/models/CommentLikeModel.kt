package ai.tambo.foundation.ngoma.models

import ai.tambo.tmodeler.field.advanced.*
import ai.tambo.tmodeler.model.TModel
import ai.tambo.tmodeler.model.TMignore
import ai.tambo.tmodeler.ms.Tms
import ai.tambo.tmodeler.field.common.*

class CommentLikeModel : TModel<CommentLikeModel>() {

    var comment = ModelField(PostCommentModel::class)
    var user = ModelField(UserModel::class)
    var pairKey = TextField().default("").unique()

    @TMignore var comment_ by comment
    @TMignore var user_ by user
    @TMignore var pairKey_ by pairKey

    companion object {
        val tms by lazy { Tms(CommentLikeModel::class) }
    }
}
