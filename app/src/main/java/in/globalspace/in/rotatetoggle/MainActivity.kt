package `in`.globalspace.`in`.rotatetoggle

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import `in`.globalspace.`in`.rotatetoggle.ui.theme.RotateToggleTheme
import `in`.globalspace.`in`.rotatetoggle.ui.theme.Slate50
import `in`.globalspace.`in`.rotatetoggle.ui.theme.Slate800
import `in`.globalspace.`in`.rotatetoggle.ui.theme.Slate900
import `in`.globalspace.`in`.rotatetoggle.ui.theme.Teal500
import `in`.globalspace.`in`.rotatetoggle.ui.theme.Teal600

class MainActivity : ComponentActivity() {

    private var hasWritePermission by mutableStateOf(false)
    private var isAutoRotateOn by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        refreshState()

        setContent {
            RotateToggleTheme {
                RotateToggleScreen(
                    hasWritePermission = hasWritePermission,
                    isAutoRotateOn = isAutoRotateOn,
                    onToggle = ::toggleRotation,
                    onGrantPermission = ::openWriteSettings
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshState()
    }

    private fun refreshState() {
        hasWritePermission = Settings.System.canWrite(this)
        isAutoRotateOn = if (hasWritePermission) {
            try {
                Settings.System.getInt(
                    contentResolver,
                    Settings.System.ACCELEROMETER_ROTATION
                ) == 1
            } catch (_: Settings.SettingNotFoundException) {
                false
            }
        } else {
            false
        }
    }

    private fun openWriteSettings() {
        Toast.makeText(
            this,
            "Allow Modify System Settings for Rotate Toggle",
            Toast.LENGTH_LONG
        ).show()
        val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
            data = Uri.parse("package:$packageName")
        }
        startActivity(intent)
    }

    private fun toggleRotation() {
        if (!Settings.System.canWrite(this)) {
            openWriteSettings()
            return
        }

        try {
            val current = Settings.System.getInt(
                contentResolver,
                Settings.System.ACCELEROMETER_ROTATION
            )
            val newValue = if (current == 1) 0 else 1

            // Lock to the orientation the device is in right now
            if (newValue == 0) {
                Settings.System.putInt(
                    contentResolver,
                    Settings.System.USER_ROTATION,
                    currentDisplayRotation()
                )
            }

            Settings.System.putInt(
                contentResolver,
                Settings.System.ACCELEROMETER_ROTATION,
                newValue
            )
            isAutoRotateOn = newValue == 1
            val status = if (isAutoRotateOn) "Auto-Rotate: ON" else "Auto-Rotate: OFF"
            Toast.makeText(this, status, Toast.LENGTH_SHORT).show()
        } catch (_: Settings.SettingNotFoundException) {
            Toast.makeText(this, "Could not change rotation setting", Toast.LENGTH_SHORT).show()
        }
    }

    private fun currentDisplayRotation(): Int {
        @Suppress("DEPRECATION")
        return display?.rotation ?: windowManager.defaultDisplay.rotation
    }
}

@Composable
private fun RotateToggleScreen(
    hasWritePermission: Boolean,
    isAutoRotateOn: Boolean,
    onToggle: () -> Unit,
    onGrantPermission: () -> Unit
) {
    val ringColor by animateColorAsState(
        targetValue = if (isAutoRotateOn) Teal500 else Color(0xFF94A3B8),
        animationSpec = tween(300),
        label = "ringColor"
    )
    val buttonScale by animateFloatAsState(
        targetValue = if (isAutoRotateOn) 1.04f else 1f,
        animationSpec = tween(300),
        label = "buttonScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFEAF2F6), Color(0xFFDCE7EF), Color(0xFFCFDCE8))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Rotate Toggle",
                    style = MaterialTheme.typography.titleLarge,
                    color = Slate900
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "One tap to switch auto-rotate",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Slate800.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    onClick = onToggle,
                    modifier = Modifier
                        .size(220.dp)
                        .scale(buttonScale),
                    shape = CircleShape,
                    color = Slate50,
                    shadowElevation = 8.dp,
                    tonalElevation = 2.dp
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp)
                            .clip(CircleShape)
                            .background(ringColor.copy(alpha = 0.18f))
                            .padding(14.dp)
                            .clip(CircleShape)
                            .background(ringColor)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (isAutoRotateOn) "ON" else "OFF",
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White
                            )
                            Text(
                                text = "Auto-Rotate",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = if (!hasWritePermission) {
                        "Permission needed to change system settings"
                    } else if (isAutoRotateOn) {
                        "Screen will rotate with device orientation"
                    } else {
                        "Screen is locked in the current orientation"
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = Slate800.copy(alpha = 0.75f),
                    textAlign = TextAlign.Center
                )
            }

            if (!hasWritePermission) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = onGrantPermission,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Teal600)
                    ) {
                        Text("Allow Modify System Settings")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = onToggle) {
                        Text("Try toggle anyway")
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(52.dp))
            }
        }
    }
}
