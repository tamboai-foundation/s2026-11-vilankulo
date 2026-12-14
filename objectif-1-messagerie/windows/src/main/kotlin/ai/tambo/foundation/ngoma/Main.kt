package ai.tambo.foundation.ngoma

import ai.tambo.foundation.ngoma.bridge.*
import ai.tambo.foundation.ngoma.ui.NGomaApp
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import javafx.application.Platform
import java.util.concurrent.CountDownLatch

object Bridges {
    val account: AccountBridge = AccountBridgeTm()
    val messaging = MessagingBridgeTm(account)
    val video = VideoBridgeTm(account)
}

fun main() {
    val ready = CountDownLatch(1)

    Platform.startup {
        Platform.setImplicitExit(false)
        ready.countDown()
    }

    ready.await()

    NGomaTm.start()

    try {
        application {
            Window(
                onCloseRequest = ::exitApplication,
                title = "NGoma",
                icon = painterResource("ngoma.png"),
                state = rememberWindowState(
                    size = DpSize(1100.dp, 720.dp)
                )
            ) {
                LaunchedEffect(Unit) {
                    Bridges.account.user.collect {
                        Bridges.messaging.refresh()
                        Bridges.video.refresh()
                    }
                }

                NGomaApp(
                    Bridges.account,
                    Bridges.messaging,
                    Bridges.video
                )
            }
        }
    } finally {
        Platform.exit()
    }
}
