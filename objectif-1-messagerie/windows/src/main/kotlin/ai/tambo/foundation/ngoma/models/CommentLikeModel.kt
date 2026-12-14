package ai.tambo.foundation.ngoma.models

import ai.tambo.tmodeler.field.advanced.*
import ai.tambo.tmodeler.model.TModel
import ai.tambo.tmodeler.model.TMignore
import ai.tambo.tmodeler.ms.Tms

class CommentLikeModel : TModel<CommentLikeModel>() {

    var comment = ModelField(PostCommentModel::class)
    var user = ModelField(UserModel::class)

    @TMignore var comment_ by comment
    @TMignore var user_ by user

    companion object {
        val tms by lazy { Tms(CommentLikeModel::class) }
    }
}
