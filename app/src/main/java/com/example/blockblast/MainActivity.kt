package com.example.blockblast

import android.media.AudioManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.blockblast.audio.BackgroundMusic
import com.example.blockblast.audio.SoundEffects
import com.example.blockblast.data.GameStorage
import com.example.blockblast.ui.GameScreen
import com.example.blockblast.ui.theme.BlockBlastTheme
import com.example.blockblast.ui.wardrobe.DollView
import com.example.blockblast.ui.theme.SkinId

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        SoundEffects.init(this)
        BackgroundMusic.init(this)
        volumeControlStream = AudioManager.STREAM_MUSIC

        setContent {
            var skinId by remember { mutableStateOf(SkinId.CINNAMON) }
            val cycleSkin: () -> Unit = {
                val all = SkinId.entries
                skinId = all[(all.indexOf(skinId) + 1) % all.size]
            }

            BlockBlastTheme(
                skinId = skinId,
                dynamicColor = false
            ) {
                val storage = remember { GameStorage(this) }
                var saveState by remember { mutableStateOf(storage.load()) }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        GameScreen(
                            save = saveState,
                            onSaveChanged = { updated ->
                                saveState = updated
                                storage.save(updated)
                            },
                            currentSkin = skinId,
                            onCycleSkin = cycleSkin,
                            dollContent = { currentSave, onSelectWho ->
                                DollView(
                                    save = currentSave,
                                    onSelectWho = onSelectWho
                                )
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        BackgroundMusic.resume()
    }

    override fun onPause() {
        super.onPause()
        BackgroundMusic.pause()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isFinishing) {
            BackgroundMusic.release()
        }
    }
}
