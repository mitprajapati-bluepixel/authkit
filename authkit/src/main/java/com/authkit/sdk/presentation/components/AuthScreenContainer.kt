package com.authkit.sdk.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import com.authkit.sdk.config.LoginLayoutConfig
import com.authkit.sdk.theme.AuthTheme
import com.authkit.sdk.theme.AuthThemeProvider
import com.authkit.sdk.theme.LocalAuthTheme

@Composable
internal fun AuthScreenContainer(
    theme: AuthTheme?,
    layout: LoginLayoutConfig,
    screenTestTag: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    AuthThemeProvider(theme = theme) {
        val activeTheme = LocalAuthTheme.current
        val layoutDirection = LocalLayoutDirection.current

        val resolvedPadding = if (layout.horizontalPadding != null) {
            PaddingValues(
                start = layout.horizontalPadding,
                end = layout.horizontalPadding,
                top = layout.contentPadding.calculateTopPadding(),
                bottom = layout.contentPadding.calculateBottomPadding()
            )
        } else {
            PaddingValues(
                start = layout.contentPadding.calculateStartPadding(layoutDirection),
                end = layout.contentPadding.calculateEndPadding(layoutDirection),
                top = layout.contentPadding.calculateTopPadding(),
                bottom = layout.contentPadding.calculateBottomPadding()
            )
        }

        Surface(
            color = activeTheme.colors.background,
            modifier = modifier
                .fillMaxSize()
                .testTag(screenTestTag)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (layout.handleKeyboardInsets) Modifier.imePadding() else Modifier)
                    .then(if (layout.scrollEnabled) Modifier.verticalScroll(rememberScrollState()) else Modifier)
                    .padding(resolvedPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = layout.maxContentWidth)
                        .fillMaxWidth(),
                    horizontalAlignment = layout.horizontalAlignment,
                    verticalArrangement = layout.verticalArrangement,
                    content = content
                )
            }
        }
    }
}
