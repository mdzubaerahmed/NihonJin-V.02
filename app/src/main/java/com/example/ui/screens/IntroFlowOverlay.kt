package com.example.ui.screens

import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.net.Uri
import android.view.Surface
import android.view.TextureView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.model.AppLanguage
import com.example.ui.components.TactileButton3D
import com.example.ui.theme.NihonJinTheme
import kotlinx.coroutines.delay

private enum class IntroStage {
    VIDEO, WELCOME, NAME
}

@Composable
fun IntroFlowOverlay(
    initialName: String,
    language: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onFinish: (String) -> Unit
) {
    var stage by remember { mutableStateOf(IntroStage.VIDEO) }
    var nameInput by remember(initialName) { mutableStateOf(initialName) }
    val isEn = language == AppLanguage.EN

    LaunchedEffect(stage) {
        if (stage == IntroStage.VIDEO) {
            delay(9000)
            stage = IntroStage.WELCOME
        }
    }

    NihonJinTheme(darkTheme = false, isBangla = !isEn) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .safeDrawingPadding(),
            contentAlignment = Alignment.Center
        ) {
            when (stage) {
                IntroStage.VIDEO -> {
                    val context = LocalContext.current
                    val mediaPlayerHolder = remember { arrayOfNulls<MediaPlayer>(1) }

                    DisposableEffect(Unit) {
                        onDispose {
                            runCatching {
                                mediaPlayerHolder[0]?.stop()
                                mediaPlayerHolder[0]?.release()
                            }
                            mediaPlayerHolder[0] = null
                        }
                    }

                    Box(modifier = Modifier.fillMaxSize()) {
                        AndroidView(
                            factory = { ctx ->
                                TextureView(ctx).apply {
                                    val tv = this
                                    isOpaque = true
                                    surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                                        override fun onSurfaceTextureAvailable(
                                            surfaceTexture: SurfaceTexture,
                                            width: Int,
                                            height: Int
                                        ) {
                                            runCatching {
                                                val mp = MediaPlayer().apply {
                                                    setDataSource(
                                                        ctx,
                                                        Uri.parse("android.resource://${context.packageName}/${R.raw.intro_video}")
                                                    )
                                                    setSurface(Surface(surfaceTexture))
                                                    setVolume(0f, 0f)
                                                    isLooping = false
                                                    setOnVideoSizeChangedListener { _, vw, vh ->
                                                        applyContainTransform(tv, width, height, vw, vh)
                                                    }
                                                    setOnPreparedListener { player ->
                                                        applyContainTransform(
                                                            tv,
                                                            width,
                                                            height,
                                                            player.videoWidth,
                                                            player.videoHeight
                                                        )
                                                        player.start()
                                                    }
                                                    setOnCompletionListener {
                                                        stage = IntroStage.WELCOME
                                                    }
                                                    setOnErrorListener { _, _, _ ->
                                                        stage = IntroStage.WELCOME
                                                        true
                                                    }
                                                    prepareAsync()
                                                }
                                                mediaPlayerHolder[0] = mp
                                            }.onFailure {
                                                stage = IntroStage.WELCOME
                                            }
                                        }

                                        override fun onSurfaceTextureSizeChanged(
                                            surface: SurfaceTexture,
                                            width: Int,
                                            height: Int
                                        ) {
                                            val mp = mediaPlayerHolder[0] ?: return
                                            applyContainTransform(this@apply, width, height, mp.videoWidth, mp.videoHeight)
                                        }

                                        override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
                                            runCatching {
                                                mediaPlayerHolder[0]?.release()
                                            }
                                            mediaPlayerHolder[0] = null
                                            return true
                                        }

                                        override fun onSurfaceTextureUpdated(surface: SurfaceTexture) = Unit
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                        TextButton(
                            onClick = { stage = IntroStage.WELCOME },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                                .testTag("intro_skip_button")
                        ) {
                            Text(
                                text = if (isEn) "Skip" else "এড়িয়ে যান",
                                color = Color(0xFF44444C),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                IntroStage.WELCOME -> {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 480.dp)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (isEn) "Welcome to NihonJin" else "NihonJin-এ স্বাগতম",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0C0C0E),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            TactileButton3D(
                                text = "English",
                                selected = isEn,
                                onClick = { onSelectLanguage(AppLanguage.EN) },
                                testTag = "intro_lang_en"
                            )
                            TactileButton3D(
                                text = "বাংলা",
                                selected = !isEn,
                                onClick = { onSelectLanguage(AppLanguage.BN) },
                                testTag = "intro_lang_bn"
                            )
                        }
                        Spacer(modifier = Modifier.height(22.dp))
                        TactileButton3D(
                            text = if (isEn) "Continue" else "এগিয়ে যান",
                            onClick = { stage = IntroStage.NAME },
                            testTag = "intro_continue_button"
                        )
                    }
                }

                IntroStage.NAME -> {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 480.dp)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (isEn) "What is your name?" else "আপনার নাম কী?",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0C0C0E),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            singleLine = true,
                            placeholder = {
                                Text(
                                    text = if (isEn) "Your name" else "আপনার নাম",
                                    color = Color(0xFF55555E)
                                )
                            },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { onFinish(nameInput) }),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color(0xFF0C0C0E),
                                unfocusedTextColor = Color(0xFF0C0C0E),
                                focusedBorderColor = Color(0xFF0C0C0E),
                                unfocusedBorderColor = Color(0xFFB5B5BE),
                                cursorColor = Color(0xFF0C0C0E)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("intro_name_input")
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        TactileButton3D(
                            text = if (isEn) "Start" else "শুরু করুন",
                            onClick = { onFinish(nameInput) },
                            testTag = "intro_start_button"
                        )
                    }
                }
            }
        }
    }
}

private fun applyContainTransform(
    textureView: TextureView,
    viewWidth: Int,
    viewHeight: Int,
    videoWidth: Int,
    videoHeight: Int
) {
    if (viewWidth <= 0 || viewHeight <= 0 || videoWidth <= 0 || videoHeight <= 0) return
    val viewAspect = viewWidth.toFloat() / viewHeight.toFloat()
    val videoAspect = videoWidth.toFloat() / videoHeight.toFloat()
    val scaleX: Float
    val scaleY: Float
    if (videoAspect > viewAspect) {
        scaleX = 1f
        scaleY = viewAspect / videoAspect
    } else {
        scaleX = videoAspect / viewAspect
        scaleY = 1f
    }
    val matrix = Matrix()
    matrix.setScale(scaleX, scaleY, viewWidth / 2f, viewHeight / 2f)
    textureView.setTransform(matrix)
}
