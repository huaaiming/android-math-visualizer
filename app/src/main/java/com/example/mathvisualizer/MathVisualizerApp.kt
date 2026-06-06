package com.example.mathvisualizer

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private val topicCatalog = listOf(
    TopicSpec(
        id = "linear_function",
        title = "一次函数图像",
        subtitle = "理解 k 和 b 如何改变直线的倾斜与位置",
        learningGoal = "学生能够观察参数变化，并用语言描述斜率和截距的意义。",
        keyQuestion = "当 k 增大或 b 改变时，直线分别发生了什么变化？",
        takeaways = listOf(
            "k 决定直线的倾斜方向与陡峭程度。",
            "b 决定直线与 y 轴的交点位置。",
            "参数变化可以直接映射到图像变化。"
        ),
        quiz = QuizSpec(
            prompt = "如果只增大 b，而保持 k 不变，图像会发生什么？",
            options = listOf(
                "直线整体上下平移",
                "直线倾斜程度改变",
                "直线变成曲线"
            ),
            correctIndex = 0,
            explanation = "b 只控制与 y 轴的交点，因此在斜率不变时，整条直线会平移。"
        )
    ),
    TopicSpec(
        id = "geometry_transform",
        title = "几何变换观察",
        subtitle = "比较原图形与变换后图形的对应关系",
        learningGoal = "学生能够区分平移和旋转，并理解形状与边长在变换中的不变性。",
        keyQuestion = "图形在平移和旋转之后，哪些量会变化，哪些量保持不变？",
        takeaways = listOf(
            "平移会改变位置，但不会改变边长和角度。",
            "旋转会改变朝向，但不会改变形状大小。",
            "比较对应点的位置变化能帮助理解几何变换。"
        ),
        quiz = QuizSpec(
            prompt = "下面哪一项在平移和旋转后都保持不变？",
            options = listOf(
                "图形的颜色",
                "图形的边长",
                "图形在屏幕中的绝对位置"
            ),
            correctIndex = 1,
            explanation = "几何变换不会改变图形本身的大小与角度关系，只改变位置或方向。"
        )
    ),
    TopicSpec(
        id = "probability_frequency",
        title = "频率接近概率",
        subtitle = "用抛硬币实验理解概率统计中的稳定性",
        learningGoal = "学生能够看到试验次数增加时，实验频率逐渐靠近理论概率。",
        keyQuestion = "为什么做的次数越多，实验结果越接近 50% : 50%？",
        takeaways = listOf(
            "小样本时结果波动更明显。",
            "样本增大后，实验频率趋向理论概率。",
            "概率描述长期稳定趋势，不保证每次结果都平均。"
        ),
        quiz = QuizSpec(
            prompt = "把抛硬币次数从 20 次提高到 200 次，通常会看到什么？",
            options = listOf(
                "正反面一定各占一半",
                "实验频率通常更接近理论概率",
                "结果会变得更随机、更没有规律"
            ),
            correctIndex = 1,
            explanation = "次数增加后，频率通常更稳定地靠近理论值，但不是每次都恰好相等。"
        )
    )
)

private data class TopicSpec(
    val id: String,
    val title: String,
    val subtitle: String,
    val learningGoal: String,
    val keyQuestion: String,
    val takeaways: List<String>,
    val quiz: QuizSpec,
)

private data class QuizSpec(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

private enum class TopicStage(val label: String, val summary: String) {
    Intro("概念引入", "先明确这节课想回答的核心数学问题。"),
    Explore("动态演示", "拖动参数，直接观察图像或统计结果如何变化。"),
    Summary("关键结论", "把观察结果压缩成 2-3 句可复述的结论。"),
    Practice("快速练习", "用一道题检查自己是否真正理解。"),
}

private data class ExperimentResult(
    val heads: Int,
    val tails: Int,
)

@Composable
fun MathVisualizerApp() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            var screen by rememberSaveable { mutableStateOf("home") }
            var selectedTopicId by rememberSaveable { mutableStateOf(topicCatalog.first().id) }

            when (screen) {
                "home" -> HomeScreen(onOpenTopic = {
                    selectedTopicId = it
                    screen = "topic"
                })

                "topic" -> TopicScreen(
                    topic = topicCatalog.first { it.id == selectedTopicId },
                    onBack = { screen = "home" },
                    onStartQuiz = { screen = "quiz" },
                )

                else -> QuizScreen(
                    topic = topicCatalog.first { it.id == selectedTopicId },
                    onBack = { screen = "topic" },
                    onHome = { screen = "home" },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScreen(onOpenTopic: (String) -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("数学可视化原型") },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                    ),
                    modifier = Modifier.padding(top = 16.dp),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("4-8 周演示原型", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("针对初中生设计，先用 3 个知识专题证明“动态可视化讲概念”这一核心价值。")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AssistChip(onClick = {}, label = { Text("离线运行") })
                            AssistChip(onClick = {}, label = { Text("Canvas 可视化") })
                            AssistChip(onClick = {}, label = { Text("每节配 1 个练习") })
                        }
                    }
                }
            }

            items(topicCatalog) { topic ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenTopic(topic.id) },
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(topic.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(topic.subtitle, style = MaterialTheme.typography.bodyMedium)
                        Text("学习目标：${topic.learningGoal}", style = MaterialTheme.typography.bodySmall)
                        TextButton(onClick = { onOpenTopic(topic.id) }, modifier = Modifier.align(Alignment.End)) {
                            Text("进入专题")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopicScreen(
    topic: TopicSpec,
    onBack: () -> Unit,
    onStartQuiz: () -> Unit,
) {
    var currentStage by rememberSaveable(topic.id) { mutableStateOf(TopicStage.Intro) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(topic.title) },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("返回")
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Card {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(topic.subtitle, style = MaterialTheme.typography.bodyMedium)
                        Divider()
                        Text("概念目标", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(topic.learningGoal)
                        Text("关键问题：${topic.keyQuestion}", color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            item {
                StageChips(
                    currentStage = currentStage,
                    onStageSelected = { currentStage = it },
                )
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    ),
                ) {
                    Text(
                        text = currentStage.summary,
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            item {
                TopicVisualization(topic = topic)
            }

            item {
                Card {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("关键结论", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        topic.takeaways.forEach { takeaway ->
                            Text("• $takeaway")
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = onStartQuiz,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("开始 1 分钟练习")
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun TopicVisualization(topic: TopicSpec) {
    when (topic.id) {
        "linear_function" -> LinearFunctionCard()
        "geometry_transform" -> GeometryTransformCard()
        else -> ProbabilityCard()
    }
}

@Composable
private fun LinearFunctionCard() {
    var slope by rememberSaveable { mutableFloatStateOf(1f) }
    var intercept by rememberSaveable { mutableFloatStateOf(0f) }

    Card {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("动态演示", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            FunctionGraphCanvas(slope = slope, intercept = intercept)
            Text("当前表达式：y = ${formatValue(slope)}x + ${formatValue(intercept)}")
            Text("拖动参数，观察直线如何变陡、变缓或整体平移。", style = MaterialTheme.typography.bodySmall)
            LabeledSlider(label = "斜率 k", value = slope, valueRange = -3f..3f) { slope = it }
            LabeledSlider(label = "截距 b", value = intercept, valueRange = -5f..5f) { intercept = it }
            OutlinedButton(onClick = {
                slope = 1f
                intercept = 0f
            }) {
                Text("重置参数")
            }
        }
    }
}

@Composable
private fun GeometryTransformCard() {
    var translation by rememberSaveable { mutableFloatStateOf(0.2f) }
    var rotation by rememberSaveable { mutableFloatStateOf(20f) }

    Card {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("动态演示", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            GeometryCanvas(translation = translation, rotationDegrees = rotation)
            Text("蓝色是原图形，橙色是变换后图形。", style = MaterialTheme.typography.bodySmall)
            LabeledSlider(label = "水平平移", value = translation, valueRange = -0.5f..0.5f) { translation = it }
            LabeledSlider(label = "旋转角度", value = rotation, valueRange = -180f..180f) { rotation = it }
            OutlinedButton(onClick = {
                translation = 0.2f
                rotation = 20f
            }) {
                Text("重置变换")
            }
        }
    }
}

@Composable
private fun ProbabilityCard() {
    var trialCount by rememberSaveable { mutableIntStateOf(20) }
    var bias by rememberSaveable { mutableFloatStateOf(0.5f) }
    var experimentSeed by rememberSaveable { mutableIntStateOf(0) }
    val result = remember(trialCount, bias, experimentSeed) {
        runExperiment(trialCount, bias, experimentSeed)
    }

    Card {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("动态演示", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            ProbabilityCanvas(
                theoryHeads = bias,
                experimentHeads = result.heads.toFloat() / trialCount.toFloat(),
            )
            Text(
                "理论正面概率 ${percent(bias)}，实验结果 ${result.heads}:${result.tails}。",
                style = MaterialTheme.typography.bodySmall,
            )
            LabeledSlider(
                label = "试验次数",
                value = trialCount.toFloat(),
                valueRange = 10f..200f,
                steps = 18,
            ) { trialCount = it.roundToInt() }
            LabeledSlider(label = "正面概率", value = bias, valueRange = 0.1f..0.9f) { bias = it }
            OutlinedButton(onClick = {
                trialCount = 20
                bias = 0.5f
                experimentSeed = 0
            }) {
                Text("重置实验")
            }
            Button(onClick = { experimentSeed += 1 }) {
                Text("重新试验一次")
            }
        }
    }
}

@Composable
private fun StageChips(
    currentStage: TopicStage,
    onStageSelected: (TopicStage) -> Unit,
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(TopicStage.entries.toList()) { stage ->
            FilterChip(
                selected = currentStage == stage,
                onClick = { onStageSelected(stage) },
                label = { Text(stage.label) },
            )
        }
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int = 0,
    onValueChange: (Float) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontWeight = FontWeight.Medium)
            Text(formatValue(value))
        }
        Slider(value = value, onValueChange = onValueChange, valueRange = valueRange, steps = steps)
    }
}

@Composable
private fun FunctionGraphCanvas(slope: Float, intercept: Float) {
    val primary = MaterialTheme.colorScheme.primary
    val axis = MaterialTheme.colorScheme.outline

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp)),
    ) {
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val scale = size.width / 12f

        drawLine(axis, start = Offset(0f, centerY), end = Offset(size.width, centerY), strokeWidth = 3f)
        drawLine(axis, start = Offset(centerX, 0f), end = Offset(centerX, size.height), strokeWidth = 3f)

        val path = Path()
        for (step in 0..120) {
            val x = -6f + step * 0.1f
            val y = slope * x + intercept
            val px = centerX + x * scale
            val py = centerY - y * scale
            if (step == 0) {
                path.moveTo(px, py)
            } else {
                path.lineTo(px, py)
            }
        }
        drawPath(path = path, color = primary, style = Stroke(width = 8f, cap = StrokeCap.Round))
    }
}

@Composable
private fun GeometryCanvas(translation: Float, rotationDegrees: Float) {
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp)),
    ) {
        val original = listOf(
            Offset(size.width * 0.25f, size.height * 0.75f),
            Offset(size.width * 0.45f, size.height * 0.75f),
            Offset(size.width * 0.35f, size.height * 0.35f),
        )
        val pivot = original.reduce { acc, point -> Offset(acc.x + point.x, acc.y + point.y) }
            .let { Offset(it.x / 3f, it.y / 3f) }
        val radians = Math.toRadians(rotationDegrees.toDouble())
        val transformed = original.map { point ->
            val translated = Offset(point.x + translation * size.width, point.y)
            val dx = translated.x - pivot.x
            val dy = translated.y - pivot.y
            Offset(
                x = (pivot.x + dx * cos(radians) - dy * sin(radians)).toFloat(),
                y = (pivot.y + dx * sin(radians) + dy * cos(radians)).toFloat(),
            )
        }

        drawTriangle(original, primary)
        drawTriangle(transformed, tertiary)
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawTriangle(
    points: List<Offset>,
    color: Color,
) {
    val path = Path().apply {
        moveTo(points[0].x, points[0].y)
        lineTo(points[1].x, points[1].y)
        lineTo(points[2].x, points[2].y)
        close()
    }
    drawPath(path = path, color = color.copy(alpha = 0.15f))
    drawPath(path = path, color = color, style = Stroke(width = 6f))
    points.forEach { point ->
        drawCircle(color = color, radius = 8f, center = point)
    }
}

@Composable
private fun ProbabilityCanvas(theoryHeads: Float, experimentHeads: Float) {
    val colors = listOf(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.secondary,
        MaterialTheme.colorScheme.tertiary,
        MaterialTheme.colorScheme.error,
    )
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp)),
    ) {
        val labels = listOf(theoryHeads, 1f - theoryHeads, experimentHeads, 1f - experimentHeads)
        val barWidth = size.width / 7f

        labels.forEachIndexed { index, value ->
            val left = size.width * 0.1f + index * barWidth * 1.4f
            val top = size.height * (0.9f - value * 0.7f)
            drawRect(
                color = colors[index],
                topLeft = Offset(left, top),
                size = Size(barWidth, size.height * 0.9f - top),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuizScreen(
    topic: TopicSpec,
    onBack: () -> Unit,
    onHome: () -> Unit,
) {
    var selectedIndex by rememberSaveable(topic.id) { mutableIntStateOf(-1) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("${topic.title}练习") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("返回")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Card {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(topic.quiz.prompt, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    topic.quiz.options.forEachIndexed { index, option ->
                        FilterChip(
                            selected = selectedIndex == index,
                            onClick = { selectedIndex = index },
                            label = { Text(option) },
                        )
                    }
                }
            }

            if (selectedIndex >= 0) {
                val correct = selectedIndex == topic.quiz.correctIndex
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (correct) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.errorContainer
                        },
                    ),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(if (correct) "回答正确" else "再想一想", fontWeight = FontWeight.Bold)
                        Text(topic.quiz.explanation)
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            Divider()
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                OutlinedButton(onClick = onBack) {
                    Text("回到专题")
                }
                Button(onClick = onHome) {
                    Text("返回首页")
                }
            }
        }
    }
}

private fun runExperiment(trialCount: Int, headsProbability: Float, seedOffset: Int): ExperimentResult {
    val random = Random(trialCount * 31 + (headsProbability * 1000).roundToInt() + seedOffset * 17)
    var heads = 0
    repeat(trialCount) {
        if (random.nextFloat() < headsProbability) {
            heads += 1
        }
    }
    return ExperimentResult(heads = heads, tails = trialCount - heads)
}

private fun formatValue(value: Float): String {
    return if (value % 1f == 0f) {
        value.roundToInt().toString()
    } else {
        String.format("%.1f", value)
    }
}

private fun percent(value: Float): String = "${(value * 100f).roundToInt()}%"
