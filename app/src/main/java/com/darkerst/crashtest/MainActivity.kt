package com.darkerst.crashtest

import android.content.ClipData
import android.content.ClipboardManager
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.getSystemService

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        CrashHandler.install(this)
        super.onCreate(savedInstanceState)

        val lastCrash = CrashHandler.getLastCrash(this)

        setContent {
            MaterialTheme(colorScheme = lightColorScheme()) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    if (lastCrash != null) {
                        CrashScreen(
                            trace = lastCrash,
                            onDismiss = {
                                CrashHandler.clearLastCrash(this@MainActivity)
                                recreate()
                            }
                        )
                    } else {
                        CrashTriggerScreen()
                    }
                }
            }
        }
    }
}

@Composable
private fun CrashTriggerScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Tik een knop om de crash handler te testen:")

        Button(
            onClick = { throw RuntimeException("Testcrash: dit is een opzettelijke RuntimeException.") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Crash: RuntimeException")
        }

        Button(
            onClick = {
                val list = listOf(1, 2, 3)
                @Suppress("KotlinConstantConditions")
                val crashValue = list[10]
                Log.d("CrashTest", "unreachable: $crashValue")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Crash: IndexOutOfBounds")
        }

        Button(
            onClick = {
                val n: String? = null
                @Suppress("UNNECESSARY_NOT_NULL_ASSERTION")
                val crashValue = n!!.length
                Log.d("CrashTest", "unreachable: $crashValue")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Crash: NullPointerException")
        }

        Button(
            onClick = {
                // Simulate a long, realistic-looking nested stack trace
                fun level3(): Nothing = throw IllegalStateException(
                    "Gesimuleerde diepe crash \u2014 om te testen of lange traces goed scrollen en kopiëren."
                )
                fun level2(): Nothing = level3()
                fun level1(): Nothing = level2()
                level1()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Crash: diepe stacktrace")
        }
    }
}

@Composable
private fun CrashScreen(trace: String, onDismiss: () -> Unit) {
    val context = LocalContext.current

    LaunchedEffect(trace) {
        val clipboard = context.getSystemService<ClipboardManager>()
        clipboard?.setPrimaryClip(ClipData.newPlainText("Crash trace", trace))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "De app is gecrasht. De foutmelding is automatisch gekopieerd \u2014 plak hem waar je wilt, of selecteer handmatig hieronder:",
            modifier = Modifier.padding(bottom = 8.dp)
        )

        SelectionContainer(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = trace,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Button(onClick = {
                val clipboard = context.getSystemService<ClipboardManager>()
                clipboard?.setPrimaryClip(ClipData.newPlainText("Crash trace", trace))
                Toast.makeText(context, "Foutmelding gekopieerd", Toast.LENGTH_SHORT).show()
            }) {
                Text("Kopiëren")
            }
            Button(onClick = onDismiss) {
                Text("OK, opnieuw proberen")
            }
        }
    }
}
