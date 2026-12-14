package ai.tambo.foundation.ngoma.models

import ai.tambo.tmodeler.field.common.*
import ai.tambo.tmodeler.field.advanced.*
import ai.tambo.tmodeler.model.TModel
import ai.tambo.tmodeler.model.TMignore
import ai.tambo.tmodeler.ms.Tms

class PostCommentModel : TModel<PostCommentModel>() {

    var post = ModelField(PostModel::class)
    var author = ModelField(UserModel::class)
    var parent = ModelField(PostCommentModel::class)
    var text = TextField().default("")
    var time = IntField().default(0)
    var edited = BoolField().default(false)
    var deleted = BoolField().default(false)

    @TMignore var post_ by post
    @TMignore var author_ by author
    @TMignore var parent_ by parent
    @TMignore var text_ by text
    @TMignore var time_ by time
    @TMignore var edited_ by edited
    @TMignore var deleted_ by deleted

    companion object {
        val tms by lazy { Tms(PostCommentModel::class) }
    }
}
