package ai.tambo.foundation.ngoma.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.SwingPanel
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import javafx.application.Platform
import javafx.embed.swing.JFXPanel
import javafx.scene.Scene
import javafx.scene.layout.StackPane
import javafx.scene.media.Media
import javafx.scene.media.MediaPlayer
import javafx.scene.media.MediaView
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import javax.swing.JPanel
import java.awt.BorderLayout

@Composable
internal fun EmbeddedVideo(path: String, modifier: Modifier = Modifier) {
    val player = remember(path) { AtomicReference<MediaPlayer?>(null) }
    val closed = remember(path) { AtomicBoolean(false) }
    var error by remember(path) { mutableStateOf<String?>(null) }
    var playing by remember(path) { mutableStateOf(false) }
    fun report(message: String) {
        javax.swing.SwingUtilities.invokeLater { if (!closed.get()) error = message }
    }
    DisposableEffect(path) {
        onDispose {
            closed.set(true)
            if (player.get() != null) Platform.runLater { player.getAndSet(null)?.dispose() }
        }
    }
    Column(modifier) {
        if (error != null) {
            Text(error.orEmpty(), color = Color.White)
        } else {
            key(path) {
                SwingPanel(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    factory = {
                        val container = JPanel(BorderLayout())
                        javax.swing.SwingUtilities.invokeLater {
                        if (!closed.get()) {
                        try {
                            val panel = JFXPanel()
                            container.add(panel, BorderLayout.CENTER)
                            Platform.setImplicitExit(false)
                            Platform.runLater {
                                if (!closed.get()) {
                                    try {
                                        val file = File(path)
                                        require(file.isFile) { "Fichier vidéo introuvable." }
                                        val media = Media(file.toURI().toASCIIString())
                                        val p = MediaPlayer(media)
                                        player.set(p)
                                        val view = MediaView(p)
                                        view.isPreserveRatio = true
                                        val root = StackPane(view)
                                        root.style = "-fx-background-color: black;"
                                        view.fitWidthProperty().bind(root.widthProperty())
                                        view.fitHeightProperty().bind(root.heightProperty())
                                        panel.scene = Scene(root)
                                        p.setOnError { report(p.error?.message ?: "Lecture impossible.") }
                                        media.setOnError { report(media.error?.message ?: "Format non pris en charge.") }
                                        p.setOnEndOfMedia {
                                            p.stop()
                                            javax.swing.SwingUtilities.invokeLater { playing = false }
                                        }
                                    } catch (e: Exception) { report(e.message ?: "Lecture impossible.") }
                                }
                            }
                        } catch (e: Exception) { report(e.message ?: "Lecteur indisponible.") }
                        }
                        container.revalidate()
                        container.repaint()
                        }
                        container
                    }
                )
            }
            Row {
                Button(onClick = {
                    player.get()?.let { p ->
                        val next = !playing
                        Platform.runLater { if (!closed.get()) { if (next) p.play() else p.pause() } }
                        playing = next
                    }
                }) { Text(if (playing) "Pause" else "Lire") }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(onClick = {
                    player.get()?.let { p -> Platform.runLater { if (!closed.get()) p.stop() } }
                    playing = false
                }) { Text("Arrêter") }
            }
        }
    }
}
