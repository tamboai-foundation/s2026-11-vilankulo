package ai.tambo.foundation.ngoma.models

import ai.tambo.tmodeler.field.common.*
import ai.tambo.tmodeler.field.advanced.*
import ai.tambo.tmodeler.model.TModel
import ai.tambo.tmodeler.model.TMignore
import ai.tambo.tmodeler.ms.Tms

class PostModel : TModel<PostModel>() {

    var author = ModelField(UserModel::class)
    var caption = TextField().default("")
    var medias = ListField(MediaModel::class)
    var time = IntField().default(0)
    var edited = BoolField().default(false)

    @TMignore var author_ by author
    @TMignore var caption_ by caption
    @TMignore var medias_ by medias
    @TMignore var time_ by time
    @TMignore var edited_ by edited

    companion object {
        val tms by lazy { Tms(PostModel::class) }
    }
}
