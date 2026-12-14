package ai.tambo.foundation.ngoma.models

import ai.tambo.tmodeler.field.common.*
import ai.tambo.tmodeler.field.media.*
import ai.tambo.tmodeler.model.TModel
import ai.tambo.tmodeler.model.TMignore
import ai.tambo.tmodeler.ms.Tms

class MediaModel : TModel<MediaModel>() {

    var file = FileField()
    var type = TextField().default("")
    var label = TextField().default("")

    @TMignore var file_ by file
    @TMignore var type_ by type
    @TMignore var label_ by label

    companion object {
        val tms by lazy { Tms(MediaModel::class) }
    }
}
