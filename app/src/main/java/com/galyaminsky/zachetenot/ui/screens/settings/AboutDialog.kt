package com.galyaminsky.zachetenot.ui.screens.settings

import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.ui.LocalUiTap
import com.galyaminsky.zachetenot.ui.components.AppButton
import com.galyaminsky.zachetenot.ui.components.DialogPanel
import com.galyaminsky.zachetenot.ui.theme.Border
import com.galyaminsky.zachetenot.ui.theme.Dimens
import com.galyaminsky.zachetenot.ui.theme.EnotRadius
import com.galyaminsky.zachetenot.ui.theme.EnotTypography
import com.galyaminsky.zachetenot.ui.theme.Primary
import com.galyaminsky.zachetenot.ui.theme.Secondary
import com.galyaminsky.zachetenot.ui.theme.TextPrimary
import com.galyaminsky.zachetenot.ui.theme.TextSecondary

@Composable
internal fun AboutDialog(onClose: () -> Unit, versionName: String = installedVersionName()) {
    var legalDocument by rememberSaveable { mutableStateOf<LegalDocument?>(null) }
    val aboutState = rememberSaveableStateHolder()
    val tap = LocalUiTap.current
    val document = legalDocument
    if (document != null) {
        LegalDocumentDialog(document = document, onClose = {
            tap()
            legalDocument = null
        })
    } else {
        aboutState.SaveableStateProvider("about") {
            val title = stringResource(R.string.learning_about)
            val windowWidth = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() }
            val panelWidth = if (windowWidth > 0.dp) {
                minOf(Dimens.AboutMaxWidth, windowWidth * (370f / 402f))
            } else Dimens.AboutMaxWidth
            DialogPanel(
                title = title,
                onDismiss = onClose,
                maxWidth = panelWidth,
                horizontalMargin = 0.dp,
                verticalGap = 0.dp,
                contentPadding = PaddingValues(horizontal = Dimens.Space20, vertical = Dimens.Space18),
                footer = {
                    AppButton(
                        text = stringResource(R.string.learning_close),
                        onClick = onClose,
                        modifier = Modifier.fillMaxWidth().padding(top = Dimens.AboutButtonTop),
                        height = Dimens.AboutButtonHeight,
                        radius = EnotRadius.Input,
                        textStyle = EnotTypography.ActionLabel.copy(fontSize = 19.sp),
                    )
                },
            ) {
                AboutContent(title = title, versionName = versionName, onDocument = { selected ->
                    tap()
                    legalDocument = selected
                })
            }
        }
    }
}

@Composable
private fun AboutContent(title: String, versionName: String, onDocument: (LegalDocument) -> Unit) {
    val firstBrandPart = stringResource(R.string.enot_brand_first)
    val secondBrandPart = stringResource(R.string.enot_brand_second)
    val brand = buildAnnotatedString {
        withStyle(SpanStyle(color = Primary)) { append(firstBrandPart) }
        withStyle(SpanStyle(color = Secondary)) { append(secondBrandPart) }
    }
    val sectionTitle = EnotTypography.ActionLabel.copy(fontSize = 18.sp)
    val detail = EnotTypography.BodySmall.copy(fontSize = 12.sp)
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = title, modifier = Modifier.heightIn(min = 28.dp).semantics { heading() },
            style = EnotTypography.DirectionTitle, color = TextPrimary)
        Text(text = brand, modifier = Modifier.padding(top = 7.dp).heightIn(min = 25.dp),
            style = EnotTypography.AboutBrandTitle, color = TextPrimary)
        Text(text = stringResource(R.string.learning_about_brand_subtitle), modifier = Modifier.padding(top = 7.dp),
            style = sectionTitle, color = TextPrimary)
        Text(text = stringResource(R.string.learning_about_description), modifier = Modifier.padding(top = 7.dp),
            style = EnotTypography.BodySmall, color = TextPrimary)

        AboutDivider()
        Text(text = stringResource(R.string.learning_about_consultant), modifier = Modifier.semantics { heading() },
            style = sectionTitle, color = TextPrimary)
        Text(text = stringResource(R.string.learning_about_consultant_name), modifier = Modifier.padding(top = 13.dp),
            style = EnotTypography.CompactAction, color = TextPrimary)
        Text(text = stringResource(R.string.learning_about_consultant_role), modifier = Modifier.padding(top = 3.dp),
            style = EnotTypography.Link.copy(fontSize = 13.sp), color = Primary)
        Text(text = stringResource(R.string.learning_about_consultant_contribution), modifier = Modifier.padding(top = 3.dp),
            style = EnotTypography.BodySmall.copy(fontSize = 12.5.sp), color = TextSecondary)

        AboutDivider()
        Text(text = stringResource(R.string.learning_about_development), modifier = Modifier.semantics { heading() },
            style = detail, color = TextSecondary)
        Text(text = stringResource(R.string.learning_about_developer), modifier = Modifier.padding(top = Dimens.Space4),
            style = EnotTypography.CaptionEmphasis, color = TextPrimary)
        if (versionName.isNotBlank()) {
            Text(text = stringResource(R.string.learning_about_version, versionName),
                modifier = Modifier.padding(top = Dimens.Space4), style = detail, color = TextSecondary)
        }

        AboutDivider()
        LegalDocument.entries.forEach { document ->
            Box(
                modifier = Modifier.fillMaxWidth().heightIn(min = Dimens.MinTouchTarget)
                    .clickable(role = Role.Button, onClick = { onDocument(document) }),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(text = stringResource(document.linkLabel), style = EnotTypography.Link.copy(fontSize = 14.sp),
                    color = Primary)
            }
        }
    }
}

@Composable
private fun AboutDivider() {
    HorizontalDivider(modifier = Modifier.padding(top = 13.dp, bottom = Dimens.Space12), color = Border)
}

@Composable
private fun installedVersionName(): String {
    val context = LocalContext.current
    return remember(context) {
        val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0)
        }
        info.versionName.orEmpty()
    }
}
