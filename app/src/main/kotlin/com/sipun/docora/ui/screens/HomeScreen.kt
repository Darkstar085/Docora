package com.sipun.docora.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sipun.docora.R
import com.sipun.docora.model.SupportedFormatsSpec
import com.sipun.docora.ui.components.DocoraIcons
import com.sipun.docora.ui.components.DocoraTopBar
import com.sipun.docora.ui.components.OpenDocumentIllustration
import com.sipun.docora.ui.theme.DocoraColors
import com.sipun.docora.ui.theme.LocalLiquidGlassEnabled
import com.sipun.docora.ui.theme.docoraGlassBorder
import com.sipun.docora.ui.theme.docoraGlassCardColor

@Composable
fun HomeScreen(
    busy: Boolean,
    bottomInset: PaddingValues,
    onOpenDocumentClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        DocoraTopBar(
            title = stringResource(R.string.app_name),
            subtitle = stringResource(R.string.home_subtitle),
            onSettingsClick = onSettingsClick
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = bottomInset.calculateBottomPadding() + 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(Modifier.height(8.dp))
            OpenDocumentHero(
                busy = busy,
                onOpenDocumentClick = onOpenDocumentClick
            )
            Spacer(Modifier.height(28.dp))
            SupportedFormats()
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun OpenDocumentHero(
    busy: Boolean,
    onOpenDocumentClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OpenDocumentIllustration()
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.home_hero_title),
            style = MaterialTheme.typography.headlineMedium,
            color = DocoraColors.TextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.home_hero_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = DocoraColors.TextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))
        val glassOn = LocalLiquidGlassEnabled.current
        val openBorder = if (glassOn) {
            androidx.compose.foundation.BorderStroke(
                width = 1.dp,
                brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                    listOf(
                        androidx.compose.ui.graphics.Color.White.copy(alpha = 0.50f),
                        androidx.compose.ui.graphics.Color.White.copy(alpha = 0.14f),
                        androidx.compose.ui.graphics.Color.White.copy(alpha = 0.28f)
                    )
                )
            )
        } else null
        Button(
            onClick = onOpenDocumentClick,
            enabled = !busy,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(28.dp),
            border = openBorder,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (glassOn) DocoraColors.Primary.copy(alpha = 0.72f) else DocoraColors.Primary,
                contentColor = if (glassOn) androidx.compose.ui.graphics.Color.White else DocoraColors.OnPrimary
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = if (glassOn) 0.dp else 4.dp,
                pressedElevation = 0.dp
            )
        ) {
            Icon(
                imageVector = DocoraIcons.Folder,
                contentDescription = null,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = stringResource(if (busy) R.string.home_opening else R.string.action_open),
                color = if (glassOn) androidx.compose.ui.graphics.Color.White else DocoraColors.OnPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun SupportedFormats() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = docoraGlassCardColor(DocoraColors.SurfaceSoft),
            border = docoraGlassBorder(androidx.compose.foundation.BorderStroke(0.dp, androidx.compose.ui.graphics.Color.Transparent))
        ) {
            Text(
                text = stringResource(R.string.home_supported_formats),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                style = MaterialTheme.typography.labelMedium,
                color = DocoraColors.TextPrimary
            )
        }
        Spacer(Modifier.height(12.dp))
        SupportedFormatsSpec.formatRows.forEach { row ->
            Text(
                text = row.joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = DocoraColors.TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 2.dp)
            )
        }
    }
}
