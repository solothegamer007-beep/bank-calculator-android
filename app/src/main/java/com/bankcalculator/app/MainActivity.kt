package com.bankcalculator.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.bankcalculator.app.ui.screens.ApyCalculatorScreen
import com.bankcalculator.app.ui.screens.EmiCalculatorScreen
import com.bankcalculator.app.ui.screens.FdCalculatorScreen
import com.bankcalculator.app.ui.screens.HomeScreen
import com.bankcalculator.app.ui.screens.IrrCalculatorScreen
import com.bankcalculator.app.ui.screens.KvpCalculatorScreen
import com.bankcalculator.app.ui.screens.MisCalculatorScreen
import com.bankcalculator.app.ui.screens.NpsCalculatorScreen
import com.bankcalculator.app.ui.screens.PpfCalculatorScreen
import com.bankcalculator.app.ui.screens.ScssCalculatorScreen
import com.bankcalculator.app.ui.screens.SipCalculatorScreen
import com.bankcalculator.app.ui.screens.SsyCalculatorScreen
import com.bankcalculator.app.ui.screens.UlipCalculatorScreen
import com.bankcalculator.app.ui.theme.BankCalculatorTheme
import com.bankcalculator.app.ui.theme.CalculatorType

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val systemDark = isSystemInDarkTheme()
            var isDarkOverride by rememberSaveable { mutableStateOf<Boolean?>(null) }
            val isDark = isDarkOverride ?: systemDark
            var activeCalculatorId by rememberSaveable { mutableStateOf<String?>(null) }
            val activeCalculator = CalculatorType.entries.find { it.id == activeCalculatorId }

            LaunchedEffect(isDark) {
                enableEdgeToEdge(
                    statusBarStyle = if (isDark) {
                        SystemBarStyle.dark(Color.Transparent.toArgb())
                    } else {
                        SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb())
                    },
                    navigationBarStyle = if (isDark) {
                        SystemBarStyle.dark(Color.Transparent.toArgb())
                    } else {
                        SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb())
                    }
                )
            }

            BackHandler(enabled = activeCalculator != null) {
                activeCalculatorId = null
            }

            BankCalculatorTheme(darkTheme = isDark) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AnimatedContent(
                        targetState = activeCalculator,
                        transitionSpec = {
                            if (targetState != null) {
                                (slideInHorizontally(tween(260)) { it / 4 } + fadeIn(tween(220))) togetherWith
                                    (slideOutHorizontally(tween(220)) { -it / 6 } + fadeOut(tween(180)))
                            } else {
                                (slideInHorizontally(tween(220)) { -it / 6 } + fadeIn(tween(200))) togetherWith
                                    (slideOutHorizontally(tween(240)) { it / 4 } + fadeOut(tween(180)))
                            }
                        },
                        label = "screen_nav"
                    ) { calc ->
                        when (calc) {
                            null -> HomeScreen(
                                isDark = isDark,
                                onToggleTheme = { isDarkOverride = !isDark },
                                onSelectCalculator = { activeCalculatorId = it.id }
                            )
                            CalculatorType.SIP -> SipCalculatorScreen(isDark) { activeCalculatorId = null }
                            CalculatorType.FD -> FdCalculatorScreen(isDark) { activeCalculatorId = null }
                            CalculatorType.ULIP -> UlipCalculatorScreen(isDark) { activeCalculatorId = null }
                            CalculatorType.PPF -> PpfCalculatorScreen(isDark) { activeCalculatorId = null }
                            CalculatorType.SSY -> SsyCalculatorScreen(isDark) { activeCalculatorId = null }
                            CalculatorType.EMI -> EmiCalculatorScreen(isDark) { activeCalculatorId = null }
                            CalculatorType.IRR -> IrrCalculatorScreen(isDark) { activeCalculatorId = null }
                            CalculatorType.SCSS -> ScssCalculatorScreen(isDark) { activeCalculatorId = null }
                            CalculatorType.MIS -> MisCalculatorScreen(isDark) { activeCalculatorId = null }
                            CalculatorType.KVP -> KvpCalculatorScreen(isDark) { activeCalculatorId = null }
                            CalculatorType.APY -> ApyCalculatorScreen(isDark) { activeCalculatorId = null }
                            CalculatorType.NPS -> NpsCalculatorScreen(isDark) { activeCalculatorId = null }
                        }
                    }
                }
            }
        }
    }
}
