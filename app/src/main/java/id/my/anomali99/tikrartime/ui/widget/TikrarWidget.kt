package id.my.anomali99.tikrartime.ui.widget

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.Button
import androidx.glance.ButtonDefaults
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.unit.ColorProvider
import androidx.glance.color.ColorProvider as CP
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import id.my.anomali99.tikrartime.MainActivity
import id.my.anomali99.tikrartime.data.model.SessionData
import id.my.anomali99.tikrartime.data.repository.MemorizationRepository
import id.my.anomali99.tikrartime.service.OverlayService
import id.my.anomali99.tikrartime.ui.theme.*
import java.util.Calendar
import java.util.Date

class TikrarWidget : GlanceAppWidget() {

    companion object {
        private val SMALL_BOX = DpSize(100.dp, 100.dp)
        private val WIDE_BOX = DpSize(200.dp, 100.dp)
        private val TALL_BOX = DpSize(100.dp, 200.dp)
        private val BIG_BOX = DpSize(200.dp, 200.dp)
    }

    override val sizeMode = SizeMode.Responsive(
        setOf(SMALL_BOX, WIDE_BOX, TALL_BOX, BIG_BOX)
    )

    @SuppressLint("RestrictedApi")
    override suspend fun provideGlance(context: Context, id: GlanceId) {

        val repository = MemorizationRepository(context)
        val data = repository.getAllSessions()

        val totalPoints = data.sumOf { it.getPoints() }
        val streak = calculateConsecutiveStreak(data)

        val isLegendaryUnlocked = totalPoints >= 1000
        val forceDefaultTheme = repository.isForceDefaultTheme()
        val useLegendaryTheme = isLegendaryUnlocked && !forceDefaultTheme

        val bgColor = if (useLegendaryTheme) CP(LegendarySecondary, LegendarySecondary) else CP(GreenSecondaryDark, GreenSecondary)
        val cardBgColor = if (useLegendaryTheme) CP(LegendaryPrimary, LegendaryPrimary) else CP(GreenPrimaryDark, GreenPrimary)
        val textColor = CP(Color.White, Color.White)
        val btnBgColor = CP(GoldAccent, GoldAccent)
        val btnTextColor = CP(Color.Black, Color.Black)


        provideContent {
            val size = LocalSize.current

            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .appWidgetBackground()
                    .background(bgColor)
                    .cornerRadius(20.dp)
                    .clickable(actionRunCallback<StartOverlayAction>())
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                when (size) {
                    SMALL_BOX -> {
                        Column(
                            modifier = GlanceModifier.fillMaxSize().cornerRadius(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "🔥", style = TextStyle(fontSize = 36.sp))
                            Spacer(modifier = GlanceModifier.height(8.dp))
                            Text(text = "$streak Hari", style = TextStyle(color = textColor, fontWeight = FontWeight.Bold, fontSize = 14.sp))
                        }
                    }
                    WIDE_BOX -> {
                        Row(
                            modifier = GlanceModifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatCard(
                                modifier = GlanceModifier.defaultWeight().fillMaxHeight(),
                                emoji = "⭐", value = "$totalPoints", label = "XP",
                                cardBg = cardBgColor, titleColor = textColor, subTextColor = textColor
                            )
                            Spacer(modifier = GlanceModifier.width(8.dp))
                            StatCard(
                                modifier = GlanceModifier.defaultWeight().fillMaxHeight(),
                                emoji = "🔥", value = "$streak", label = "Hari",
                                cardBg = cardBgColor, titleColor = textColor, subTextColor = textColor
                            )
                        }
                    }
                    TALL_BOX -> {
                        Column(
                            modifier = GlanceModifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            StatCard(
                                modifier = GlanceModifier.defaultWeight().fillMaxWidth(),
                                emoji = "🔥", value = "$streak", label = "Hari",
                                cardBg = cardBgColor, titleColor = textColor, subTextColor = textColor
                            )
                            Spacer(modifier = GlanceModifier.height(8.dp))
                            Button(
                                text = "TIKRAR",
                                onClick = actionRunCallback<StartOverlayAction>(),
                                colors = ButtonDefaults.buttonColors(backgroundColor = btnBgColor, contentColor = btnTextColor),
                                modifier = GlanceModifier.fillMaxWidth().height(48.dp)
                            )
                        }
                    }
                    else -> {
                        Column(
                            modifier = GlanceModifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "TikrarTime",
                                style = TextStyle(color = textColor, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = GlanceModifier.height(12.dp))

                            Row(
                                modifier = GlanceModifier.defaultWeight().fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatCard(
                                    modifier = GlanceModifier.defaultWeight().fillMaxHeight(),
                                    emoji = "⭐", value = "$totalPoints", label = "XP",
                                    cardBg = cardBgColor, titleColor = textColor, subTextColor = textColor
                                )
                                Spacer(modifier = GlanceModifier.width(8.dp))
                                StatCard(
                                    modifier = GlanceModifier.defaultWeight().fillMaxHeight(),
                                    emoji = "🔥", value = "$streak", label = "Hari",
                                    cardBg = cardBgColor, titleColor = textColor, subTextColor = textColor
                                )
                            }

                            Spacer(modifier = GlanceModifier.height(12.dp))

                            Button(
                                text = "MULAI TIKRAR",
                                onClick = actionRunCallback<StartOverlayAction>(),
                                colors = ButtonDefaults.buttonColors(backgroundColor = btnBgColor, contentColor = btnTextColor),
                                modifier = GlanceModifier.fillMaxWidth().height(48.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    private fun calculateConsecutiveStreak(data: List<SessionData>): Int {
        if (data.isEmpty()) return 0

        val uniqueDates = data.map {
            val cal = Calendar.getInstance()
            cal.time = Date(it.timestamp)
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            cal.timeInMillis
        }.distinct().sortedDescending()

        if (uniqueDates.isEmpty()) return 0

        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val yesterday = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -1)
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val lastHafalan = uniqueDates[0]
        if (lastHafalan != today && lastHafalan != yesterday) {
            return 0
        }

        var currentCheck = lastHafalan
        var streak = 1

        for (i in 1 until uniqueDates.size) {
            val prevDate = uniqueDates[i]
            val expectedPrev = Calendar.getInstance().apply {
                timeInMillis = currentCheck
                add(Calendar.DAY_OF_YEAR, -1)
            }.timeInMillis

            if (prevDate == expectedPrev) {
                streak++
                currentCheck = prevDate
            } else {
                break
            }
        }

        return streak
    }
}

@SuppressLint("RestrictedApi")
@Composable
fun StatCard(
    modifier: GlanceModifier,
    emoji: String,
    value: String,
    label: String,
    cardBg: ColorProvider,
    titleColor: ColorProvider,
    subTextColor: ColorProvider
) {
    Column(
        modifier = modifier.background(cardBg).cornerRadius(16.dp).padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = emoji, style = TextStyle(fontSize = 24.sp))
        Spacer(modifier = GlanceModifier.height(2.dp))
        Text(text = value, style = TextStyle(color = titleColor, fontWeight = FontWeight.Bold, fontSize = 16.sp))
        Text(text = label, style = TextStyle(color = subTextColor, fontSize = 10.sp))
    }
}

class StartOverlayAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        if (!Settings.canDrawOverlays(context)) {
            val intent = Intent(context, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } else {
            val intent = Intent(context, OverlayService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }
}