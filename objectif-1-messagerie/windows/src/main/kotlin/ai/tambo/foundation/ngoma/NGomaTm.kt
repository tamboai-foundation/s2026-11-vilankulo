package ai.tambo.foundation.ngoma

import ai.tambo.foundation.ngoma.models.*
import ai.tambo.tmodeler.db.Tdb
import ai.tambo.tmodeler.extension.synchronization.core.TServerConfigBase
import ai.tambo.tmodeler.modeler.TModeler
import java.io.File

object NGomaTm {

    const val DB_VERSION = 2

    fun start() {
        File("./data/").mkdirs()

        TModeler.start().connect(
            Tdb.Builder()
                .type(Tdb.Type.SQLITE)
                .dbDir("./data/")
                .dbName("ngoma-$DB_VERSION")
                .server(TServerConfigBase())
                .accept(Note().clazz().getPackage())
                .start()!!
        )

        // Initial model
        Note.tms.commit()

        // Module 1 - Users
        UserModel.tms.commit()

        // Module 2 - Messaging
        ConversationModel.tms.commit()
        ConversationMemberModel.tms.commit()
        MessageModel.tms.commit()
        MessageReactionModel.tms.commit()

        // Module 3 - Publications
        MediaModel.tms.commit()
        PostModel.tms.commit()
        PostCommentModel.tms.commit()
        PostLikeModel.tms.commit()
        CommentLikeModel.tms.commit()
    }
}
