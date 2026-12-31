package ai.tambo.foundation.ngoma.models

import ai.tambo.tmodeler.field.advanced.*
import ai.tambo.tmodeler.model.TModel
import ai.tambo.tmodeler.model.TMignore
import ai.tambo.tmodeler.ms.Tms
import ai.tambo.tmodeler.field.common.*

class PostLikeModel : TModel<PostLikeModel>() {

    var post = ModelField(PostModel::class)
    var user = ModelField(UserModel::class)
    var pairKey = TextField().default("").unique()

    @TMignore var post_ by post
    @TMignore var user_ by user
    @TMignore var pairKey_ by pairKey

    companion object {
        val tms by lazy { Tms(PostLikeModel::class) }
    }
}
