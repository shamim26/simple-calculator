package com.practice.calculatorapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.practice.calculatorapp.ui.theme.CalculatorAppTheme
import com.practice.calculatorapp.utils.handleButtonClick

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalculatorAppTheme {
                MyApp {
                    MainContent()
                }
            }
        }
    }
}

@Composable
fun MyApp(content: @Composable () -> Unit) {
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            content()
        }
    }
}


@Composable
fun MainContent() {

    val calculatorButtons = listOf(
        "AC",
        "DEL",
        "%",
        "",
        "7",
        "8",
        "9",
        "/",
        "4",
        "5",
        "6",
        "x",
        "1",
        "2",
        "3",
        "+",
        "0",
        ".",
        "=",
        "-"
    )

    val expressionState = remember {
        mutableStateOf("0")
    }

    val resultState = remember {
        mutableStateOf("0")
    }

    val showResultState = remember {
        mutableStateOf(false)
    }

    val haptic = LocalHapticFeedback.current

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            contentAlignment = Alignment.BottomEnd

        ) {
            Column(
                horizontalAlignment = Alignment.End, modifier = Modifier.animateContentSize(
                    animationSpec = tween(durationMillis = 40)
                )
            ) {
                Text(
                    expressionState.value,
                    fontSize = if (showResultState.value) 30.sp else 50.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    lineHeight = 40.sp

                )
                AnimatedVisibility(
                    visible = showResultState.value,
                    enter = fadeIn(animationSpec = tween(40)) + slideInHorizontally(),
                    exit = fadeOut(animationSpec = tween(40)) + slideOutHorizontally()
                ) {
                    Text(
                        resultState.value,
                        fontSize = 50.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

        }
        Box(
            modifier = Modifier
                .weight(1.7f)
                .fillMaxHeight()
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(calculatorButtons.size) { index ->
                    val buttonText = calculatorButtons[index]
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            handleButtonClick(
                                buttonText = buttonText,
                                onUpdateExpression = { expressionState.value = it },
                                onUpdateResult = { resultState.value = it },
                                onShowResult = { showResultState.value = it },
                                currentExpression = expressionState.value
                            )
                        },
                        enabled = buttonText.isNotEmpty(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (buttonText in listOf(
                                    "AC", "DEL", "=", "/", "x", "+", "-", "%"
                                )
                            ) Color(0xFFF97A00) else Color(0xFF2E2E2E), contentColor = Color.White
                        )

                    ) {
                        Text(text = buttonText, fontSize = 20.sp)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainAppPreview() {
    CalculatorAppTheme {
        MyApp {
            MainContent()
        }
    }
}