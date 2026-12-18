package com.torch.launcher.feature.netease

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.content.res.Resources
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.torch.launcher.R
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * 网易竖屏主页中间的 3D 小人（史蒂夫）。
 *
 * 做法：用一个极小的软件 3D 渲染器——6 个立方体（头/躯干/双臂/双腿）共 36 个面，
 * 每个面在 64×64 皮肤贴图上取对应的 UV 区域，顶点做 yaw/pitch 旋转 + 部件绕关节旋转，
 * 正交投影后按深度排序，用 android.graphics.Matrix.setPolyToPoly 把贴图四边形贴到屏幕上，
 * 再按面法线和光线的夹角叠一层黑色做明暗。和 Minecraft / 网易一样是真 3D，不是贴图平面。
 *
 * 动作对应 3.1.34 竖屏资源 auto_system_mainscreen_0_ui.plist 里的三个动作图标：
 * mainscreen_icon_actionjump / actionrun / actionsquat → 跳跃、奔跑、下蹲。
 */
/**
 * 人物动作状态。放到外面（GameHomePage）持有，主页的「玩家互动」面板和人物本身共用同一份。
 */
class CharacterActions {
    var running by mutableStateOf(false)
    var squatting by mutableStateOf(false)
    var waving by mutableStateOf(false)
    var jumpTick by mutableIntStateOf(0)
    var spinTick by mutableIntStateOf(0)

    fun jump() { jumpTick++ }
    fun spin() { spinTick++ }
    fun toggleRun() { running = !running }
    fun toggleSquat() { squatting = !squatting }
    fun toggleWave() { waving = !waving }
    fun resetPose() { running = false; squatting = false; waving = false }
}

@Composable
fun MainScreenCharacter(
    modifier: Modifier = Modifier,
    actions: CharacterActions = remember { CharacterActions() },
    skinRes: Int = R.drawable.nt_steve_skin,
    capeRes: Int? = null,
    showActionBar: Boolean = true,
    onCharacterClick: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val skin = remember(skinRes) { prepareSkin(context.resources, skinRes) }
    val cape = remember(capeRes) { capeRes?.let { BitmapFactory.decodeResource(context.resources, it) } }
    val running = actions.running
    val squatting = actions.squatting
    val waving = actions.waving
    val jump = remember { Animatable(0f) }
    val spin = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    val transition = rememberInfiniteTransition(label = "neteaseChar")
    val idlePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(5200, easing = LinearEasing), RepeatMode.Restart),
        label = "idlePhase",
    )
    val runPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(540, easing = LinearEasing), RepeatMode.Restart),
        label = "runPhase",
    )
    val wavePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(360, easing = LinearEasing), RepeatMode.Restart),
        label = "wavePhase",
    )

    fun startJump() {
        if (jump.value == 0f) {
            scope.launch {
                jump.snapTo(0f)
                jump.animateTo(1f, tween(620, easing = LinearEasing))
                jump.snapTo(0f)
            }
        }
    }

    fun startSpin() {
        if (spin.value == 0f && jump.value == 0f) {
            scope.launch {
                spin.snapTo(0f)
                spin.animateTo(1f, tween(760, easing = LinearEasing))
                spin.snapTo(0f)
            }
        }
    }

    LaunchedEffect(actions.jumpTick) {
        if (actions.jumpTick > 0) startJump()
    }
    LaunchedEffect(actions.spinTick) {
        if (actions.spinTick > 0) startSpin()
    }

    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { if (onCharacterClick != null) onCharacterClick() else startJump() },
        ) {
            drawSteve3D(skin, cape, idlePhase, runPhase, wavePhase, running, squatting, jump.value, waving, spin.value)
        }

        if (showActionBar) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                ActionBtn("跳跃") { startJump() }
                ActionBtn(if (waving) "收手" else "挥手") { actions.toggleWave() }
                ActionBtn("转圈") { startSpin() }
            }
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                ActionBtn(if (running) "停下" else "奔跑") { actions.toggleRun() }
                ActionBtn(if (squatting) "站起" else "下蹲") { actions.toggleSquat() }
            }
        }
    }
}

/**
 * 有些玩家皮肤把像素全画在第二层（帽子/外套/袖子/裤子），第一层是透明的。
 * 那种皮肤直接按第一层 UV 采样会全透明，这里把第二层区域搬到第一层再渲染。
 */
private fun prepareSkin(res: Resources, resId: Int): Bitmap {
    val raw = BitmapFactory.decodeResource(res, resId)
    if (raw.width != 64 || raw.height != 64) return raw
    if ((raw.getPixel(8, 8) ushr 24) != 0) return raw
    val out = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
    val c = android.graphics.Canvas(out)
    val p = Paint()
    fun mv(sx: Int, sy: Int, w: Int, h: Int, dx: Int, dy: Int) {
        c.drawBitmap(raw, Rect(sx, sy, sx + w, sy + h), Rect(dx, dy, dx + w, dy + h), p)
    }
    mv(32, 0, 32, 16, 0, 0)      // 帽子 → 头
    mv(16, 32, 24, 16, 16, 16)   // 外套 → 身体
    mv(40, 32, 16, 16, 40, 16)   // 右袖 → 右臂
    mv(0, 32, 16, 16, 0, 16)     // 右裤 → 右腿
    mv(48, 48, 16, 16, 32, 48)   // 左袖 → 左臂
    mv(0, 48, 16, 16, 16, 48)    // 左裤 → 左腿
    return out
}

@Composable
private fun ActionBtn(label: String, onClick: () -> Unit) {
    Box(
        Modifier
            .background(Color(0xE61C1C1C), RoundedCornerShape(5.dp))
            .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(5.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

// ---------------------------------------------------------------- 3D 数据

private class V3(val x: Float, val y: Float, val z: Float)

private class Face3(
    val p0: V3, val p1: V3, val p2: V3, val p3: V3,
    val nx: Float, val ny: Float, val nz: Float,
    val u: Int, val v: Int, val uw: Int, val vh: Int,
    val tex: Int = 0,   // 0 = 皮肤贴图，1 = 披风贴图
)

private class DrawFace(
    val pts: FloatArray,
    val depth: Float,
    val shading: Int,
    val u: Int, val v: Int, val uw: Int, val vh: Int,
    val tex: Int = 0,
)

// 各部件在 64×64 皮肤上的 UV：top / bottom / right / front / left / back，每个是 [u, v, w, h]
private val UV_HEAD = arrayOf(
    intArrayOf(8, 0, 8, 8), intArrayOf(16, 0, 8, 8),
    intArrayOf(0, 8, 8, 8), intArrayOf(8, 8, 8, 8),
    intArrayOf(16, 8, 8, 8), intArrayOf(24, 8, 8, 8),
)
private val UV_BODY = arrayOf(
    intArrayOf(20, 16, 8, 4), intArrayOf(28, 16, 8, 4),
    intArrayOf(16, 20, 4, 12), intArrayOf(20, 20, 8, 12),
    intArrayOf(28, 20, 4, 12), intArrayOf(32, 20, 8, 12),
)
private val UV_ARM_R = arrayOf(
    intArrayOf(44, 16, 4, 4), intArrayOf(48, 16, 4, 4),
    intArrayOf(40, 20, 4, 12), intArrayOf(44, 20, 4, 12),
    intArrayOf(48, 20, 4, 12), intArrayOf(52, 20, 4, 12),
)
private val UV_ARM_L = arrayOf(
    intArrayOf(36, 48, 4, 4), intArrayOf(40, 48, 4, 4),
    intArrayOf(32, 52, 4, 12), intArrayOf(36, 52, 4, 12),
    intArrayOf(40, 52, 4, 12), intArrayOf(44, 52, 4, 12),
)
private val UV_LEG_R = arrayOf(
    intArrayOf(4, 16, 4, 4), intArrayOf(8, 16, 4, 4),
    intArrayOf(0, 20, 4, 12), intArrayOf(4, 20, 4, 12),
    intArrayOf(8, 20, 4, 12), intArrayOf(12, 20, 4, 12),
)
private val UV_LEG_L = arrayOf(
    intArrayOf(20, 48, 4, 4), intArrayOf(24, 48, 4, 4),
    intArrayOf(16, 52, 4, 12), intArrayOf(20, 52, 4, 12),
    intArrayOf(24, 52, 4, 12), intArrayOf(28, 52, 4, 12),
)

/** 生成立方体的 6 个面；pivot+rotDeg 绕 X 轴（手脚关节），yawPivot+yawDeg 绕 Y 轴（脖子转头），顶点和法线一起转 */
private fun boxFaces(
    x0: Float, x1: Float, y0: Float, y1: Float, z0: Float, z1: Float,
    uv: Array<IntArray>,
    pivot: V3? = null,
    rotDeg: Float = 0f,
    yawPivot: V3? = null,
    yawDeg: Float = 0f,
): List<Face3> {
    val a = Math.toRadians(rotDeg.toDouble())
    val c = cos(a).toFloat()
    val s = sin(a).toFloat()
    val rotating = pivot != null && rotDeg != 0f
    val ay = Math.toRadians(yawDeg.toDouble())
    val cyv = cos(ay).toFloat()
    val syv = sin(ay).toFloat()
    val yawRotating = yawPivot != null && yawDeg != 0f

    fun tf(p: V3): V3 {
        var r = p
        if (yawRotating && yawPivot != null) {
            val px = r.x - yawPivot.x
            val pz = r.z - yawPivot.z
            r = V3(yawPivot.x + px * cyv + pz * syv, r.y, yawPivot.z - px * syv + pz * cyv)
        }
        if (rotating && pivot != null) {
            val py = r.y - pivot.y
            val pz = r.z - pivot.z
            r = V3(r.x, pivot.y + py * c - pz * s, pivot.z + py * s + pz * c)
        }
        return r
    }

    fun face(pa: V3, pb: V3, pc: V3, pd: V3, nx: Float, ny: Float, nz: Float, r: IntArray): Face3 {
        var rnx = nx
        var rny = ny
        var rnz = nz
        if (yawRotating) {
            val tx = rnx * cyv + rnz * syv
            val tz = -rnx * syv + rnz * cyv
            rnx = tx; rnz = tz
        }
        if (rotating) {
            val ty = rny * c - rnz * s
            val tz = rny * s + rnz * c
            rny = ty; rnz = tz
        }
        return Face3(tf(pa), tf(pb), tf(pc), tf(pd), rnx, rny, rnz, r[0], r[1], r[2], r[3])
    }

    val top = uv[0]; val bottom = uv[1]; val right = uv[2]
    val front = uv[3]; val left = uv[4]; val back = uv[5]

    return listOf(
        face(V3(x0, y1, z1), V3(x1, y1, z1), V3(x1, y0, z1), V3(x0, y0, z1), 0f, 0f, 1f, front),
        face(V3(x1, y1, z0), V3(x0, y1, z0), V3(x0, y0, z0), V3(x1, y0, z0), 0f, 0f, -1f, back),
        face(V3(x1, y1, z1), V3(x1, y1, z0), V3(x1, y0, z0), V3(x1, y0, z1), 1f, 0f, 0f, left),
        face(V3(x0, y1, z0), V3(x0, y1, z1), V3(x0, y0, z1), V3(x0, y0, z0), -1f, 0f, 0f, right),
        face(V3(x0, y1, z0), V3(x1, y1, z0), V3(x1, y1, z1), V3(x0, y1, z1), 0f, 1f, 0f, top),
        face(V3(x0, y0, z1), V3(x1, y0, z1), V3(x1, y0, z0), V3(x0, y0, z0), 0f, -1f, 0f, bottom),
    )
}

// ---------------------------------------------------------------- 渲染

private fun DrawScope.drawSteve3D(
    tex: Bitmap,
    cape: Bitmap?,
    idlePhase: Float,
    runPhase: Float,
    wavePhase: Float,
    running: Boolean,
    squatting: Boolean,
    jumpProgress: Float,
    waving: Boolean,
    spinProgress: Float,
) {
    // 模型：脚底 y=0，头顶 y=32，宽 16（-8..8），深 4（-2..2），头深 8（-4..4）
    val s = min(size.width / 24f, size.height / 36f)   // 每个模型单位占多少像素
    val cx = size.width / 2f
    val cy = size.height / 2f

    val air = if (jumpProgress > 0.001f && jumpProgress < 0.999f) sin(jumpProgress * PI).toFloat() else 0f
    val lift = air * 5.5f

    // 待机（网易主页那种站桩）：呼吸起伏 + 重心左右轻移 + 抬头张望 + 手臂微摆
    val idle = !running && !squatting && air <= 0.001f
    val breath = if (idle) sin(idlePhase * 2f) else 0f
    val bodyBob = breath * 0.22f
    val swayX = if (idle) sin(idlePhase + 0.7f) * 0.45f else 0f
    val headYaw = if (idle) sin(idlePhase) * 11f else 0f
    val headPitch = if (idle) sin(idlePhase * 2f + 0.8f) * 3.5f else 0f

    // 地面影子
    drawOval(
        color = Color(0x66000000),
        topLeft = Offset(cx - 4.4f * s + swayX * s, cy + 15.2f * s),
        size = Size(8.8f * s, 2f * s),
    )

    // 动作角度（度）。绕 X 轴：正角度 = 下端往后甩
    val run = if (running) sin(runPhase) else 0f
    val idleArm = if (running || squatting) 0f else sin(idlePhase + 1f) * 3f
    val legR = run * 34f - air * 12f
    val legL = -run * 34f - air * 12f
    val waveArm = if (waving) -148f + sin(wavePhase) * 16f else null
    val armR = waveArm ?: (-run * 30f - air * 26f + idleArm)
    val armL = run * 30f - air * 26f - idleArm

    val drop = if (squatting) -4f else 0f
    val legH = 12f + drop
    val up = drop

    val faces = ArrayList<Face3>(36)
    faces += boxFaces(-4f, 0f, 0f, legH, -2f, 2f, UV_LEG_R, V3(-2f, legH, 0f), legR)
    faces += boxFaces(0f, 4f, 0f, legH, -2f, 2f, UV_LEG_L, V3(2f, legH, 0f), legL)
    faces += boxFaces(-4f, 4f, 12f + up + bodyBob, 24f + up + bodyBob, -2f, 2f, UV_BODY)
    faces += boxFaces(-8f, -4f, 12f + up + bodyBob, 24f + up + bodyBob, -2f, 2f, UV_ARM_R, V3(-6f, 22f + up + bodyBob, 0f), armR)
    faces += boxFaces(4f, 8f, 12f + up + bodyBob, 24f + up + bodyBob, -2f, 2f, UV_ARM_L, V3(6f, 22f + up + bodyBob, 0f), armL)
    val neck = V3(0f, 24f + up + bodyBob, 0f)
    faces += boxFaces(-4f, 4f, 24f + up + bodyBob, 32f + up + bodyBob, -4f, 4f, UV_HEAD, neck, headPitch, neck, headYaw)

    // 披风：背后 z=-2.85，10×16；外侧面(1,1)-(10,16)，内侧面(12,1)-(21,16)
    if (cape != null) {
        val cz = -2.85f
        val ct = 24f + up + bodyBob
        val cb = 8f + up + bodyBob
        faces += Face3(V3(5f, ct, cz), V3(-5f, ct, cz), V3(-5f, cb, cz), V3(5f, cb, cz), 0f, 0f, -1f, 1, 1, 10, 16, 1)
        faces += Face3(V3(-5f, ct, cz + 0.05f), V3(5f, ct, cz + 0.05f), V3(5f, cb, cz + 0.05f), V3(-5f, cb, cz + 0.05f), 0f, 0f, 1f, 12, 1, 10, 16, 1)
    }

    // 相机：绕 Y 轴偏转（3/4 侧脸，能看到侧面才立体），俯仰一点看到头顶
    val baseYaw = -24f + if (running) 0f else sin(idlePhase) * 4f
    val yaw = Math.toRadians((baseYaw + spinProgress * 360f).toDouble())
    val pitch = Math.toRadians(8.0)
    val cyw = cos(yaw).toFloat()
    val syw = sin(yaw).toFloat()
    val cp = cos(pitch).toFloat()
    val sp = sin(pitch).toFloat()

    // 光源方向（视图空间：左上偏前）
    val lx = -0.35f
    val ly = 0.65f
    val lz = 0.68f
    val ll = sqrt(lx * lx + ly * ly + lz * lz)

    val out = ArrayList<DrawFace>(faces.size)
    for (f in faces) {
        // 法线旋转后判断是否朝向相机（背面剔除）
        val nx1 = f.nx * cyw + f.nz * syw
        val nz1 = -f.nx * syw + f.nz * cyw
        val ny2 = f.ny * cp - nz1 * sp
        val nz2 = f.ny * sp + nz1 * cp
        if (nz2 <= 0.0001f) continue

        val pts = FloatArray(8)
        var depth = 0f
        for (i in 0..3) {
            val p = when (i) {
                0 -> f.p0
                1 -> f.p1
                2 -> f.p2
                else -> f.p3
            }
            val py = p.y - 16f + lift      // 以模型中心(0,16,0)为原点，跳跃抬升
            val x1 = p.x * cyw + p.z * syw
            val z1 = -p.x * syw + p.z * cyw
            val y2 = py * cp - z1 * sp
            val z2 = py * sp + z1 * cp
            pts[i * 2] = cx + (x1 + swayX) * s
            pts[i * 2 + 1] = cy - y2 * s
            depth += z2
        }
        depth *= 0.25f

        val dot = (nx1 * lx + ny2 * ly + nz2 * lz) / ll
        val bright = 0.60f + 0.40f * max(0f, dot)
        val shading = ((1f - bright) * 255f * 0.9f).toInt().coerceIn(0, 140)

        out += DrawFace(pts, depth, shading, f.u, f.v, f.uw, f.vh, f.tex)
    }
    out.sortBy { it.depth }   // 远的先画

    drawIntoCanvas { canvas ->
        val nc = canvas.nativeCanvas
        val matrix = Matrix()
        val bmpPaint = Paint().apply {
            isAntiAlias = false
            isFilterBitmap = false
            isDither = false
        }
        val shadePaint = Paint().apply { isAntiAlias = true }
        val path = Path()
        val src = FloatArray(8)
        for (d in out) {
            src[0] = d.u.toFloat(); src[1] = d.v.toFloat()
            src[2] = (d.u + d.uw).toFloat(); src[3] = d.v.toFloat()
            src[4] = (d.u + d.uw).toFloat(); src[5] = (d.v + d.vh).toFloat()
            src[6] = d.u.toFloat(); src[7] = (d.v + d.vh).toFloat()
            matrix.setPolyToPoly(src, 0, d.pts, 0, 4)
            val bmp = if (d.tex == 1 && cape != null) cape else tex
            nc.drawBitmap(bmp, matrix, bmpPaint)
            if (d.shading > 4) {
                shadePaint.color = android.graphics.Color.argb(d.shading, 0, 0, 0)
                path.reset()
                path.moveTo(d.pts[0], d.pts[1])
                path.lineTo(d.pts[2], d.pts[3])
                path.lineTo(d.pts[4], d.pts[5])
                path.lineTo(d.pts[6], d.pts[7])
                path.close()
                nc.drawPath(path, shadePaint)
            }
        }
    }
}