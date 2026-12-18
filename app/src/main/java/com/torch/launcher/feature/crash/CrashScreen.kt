package com.torch.launcher.feature.crash

import android.app.Application
import android.content.Intent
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.torch.launcher.R
import androidx.compose.ui.unit.sp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.torch.launcher.core.AppGraph
import com.torch.launcher.core.crash.CrashAnalyzer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class CrashUi(
    val loading: Boolean = true,
    val report: CrashAnalyzer.Report? = null,
    val source: String = "",
    val rawTail: List<String> = emptyList(),
)

class CrashViewModel(app: Application, private val instanceId: String) : AndroidViewModel(app) {

    private val _state = MutableStateFlow(CrashUi())
    val state: StateFlow<CrashUi> = _state.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true) }
            val data = withContext(Dispatchers.IO) {
                val gameDir = AppGraph.paths.instanceGame(instanceId)
                val report = CrashAnalyzer.latestReport(gameDir)
                val tailLog = File(gameDir, "latest.log")
                val mcLog = File(gameDir, "logs/latest.log")
                val target = report
                    ?: tailLog.takeIf { it.isFile }
                    ?: mcLog
                val analysis = if (target.isFile) CrashAnalyzer.analyze(target) else null
                val tail = if (target.isFile) {
                    target.readLines().takeLast(60)
                } else emptyList()
                Triple(analysis, target.name, tail)
            }
            _state.update {
                it.copy(loading = false, report = data.first, source = data.second, rawTail = data.third)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrashScreen(instanceId: String, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val vm: CrashViewModel = viewModel(key = "crash-$instanceId") {
        CrashViewModel(ctx.applicationContext as Application, instanceId)
    }
    val state by vm.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.crash_title)) },
                navigationIcon = { TextButton(onClick = onBack) { Text(stringResource(R.string.action_back)) } },
                actions = {
                    IconButton(onClick = {
                        val text = buildString {
                            state.report?.let { r ->
                                appendLine(r.headline)
                                appendLine()
                                r.stack.forEach { appendLine(it) }
                                appendLine()
                            }
                            appendLine(state.rawTail.joinToString("\n"))
                        }
                        ctx.startActivity(
                            Intent.createChooser(
                                Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, text)
                                },
                                "分享日志"
                            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    }) { Icon(Icons.Filled.Share, "分享") }
                },
            )
        },
    ) { pad ->
        if (state.loading) {
            Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(Modifier.size(28.dp), strokeWidth = 2.dp)
            }
            return@Scaffold
        }

        val report = state.report
        if (report == null) {
            Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.crash_no_report), color = MaterialTheme.colorScheme.outline)
            }
            return@Scaffold
        }

        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Text(state.source, fontSize = 11.sp, fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.outline)
            Spacer(Modifier.height(12.dp))

            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .padding(16.dp)
            ) {
                Text(
                    report.headline,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
            }

            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                report.javaVersion?.let { Meta("Java", it) }
                report.gameVersion?.let { Meta("游戏", it) }
                report.allocatedMb?.let { Meta("内存", "${it}MB") }
                report.modCount?.let { Meta("模组", "${it} 个") }
            }

            if (report.stack.isNotEmpty()) {
                Spacer(Modifier.height(18.dp))
                Text(stringResource(R.string.crash_stack), fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
                Spacer(Modifier.height(6.dp))
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(12.dp)
                ) {
                    report.stack.forEach {
                        Text(
                            it.trim(),
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 15.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun Meta(label: String, value: String) {
    Column {
        Text(label, fontSize = 10.sp, color = MaterialTheme.colorScheme.outline)
        Text(value, fontSize = 13.sp)
    }
}
