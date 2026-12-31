package ai.tambo.foundation.ngoma.models

import ai.tambo.tmodeler.field.advanced.EnumField
import ai.tambo.tmodeler.field.common.*
import ai.tambo.tmodeler.field.media.*
import ai.tambo.tmodeler.model.TModel
import ai.tambo.tmodeler.model.TMignore
import ai.tambo.tmodeler.ms.Tms
enum class MediaType {IMAGE, VIDEO}
class MediaModel : TModel<MediaModel>() {

    var file = FileField()
    var type = EnumField(MediaType.values()).default(MediaType.VIDEO)
    var label = TextField().default("")

    @TMignore var file_ by file
    @TMignore var type_ by type
    @TMignore var label_ by label

    companion object {
        val tms by lazy { Tms(MediaModel::class) }
    }
}

