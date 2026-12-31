package com.galyaminsky.zachetenot.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.ui.LocalUiTap
import com.galyaminsky.zachetenot.ui.components.AppButton
import com.galyaminsky.zachetenot.ui.components.DialogPanel
import com.galyaminsky.zachetenot.ui.components.enotSurface
import com.galyaminsky.zachetenot.ui.theme.Dimens
import com.galyaminsky.zachetenot.ui.theme.EnotRadius
import com.galyaminsky.zachetenot.ui.theme.EnotTypography
import com.galyaminsky.zachetenot.ui.theme.Primary
import com.galyaminsky.zachetenot.ui.theme.Selected
import com.galyaminsky.zachetenot.ui.theme.Surface
import com.galyaminsky.zachetenot.ui.theme.TextPrimary

internal enum class LegalDocument(val assetName: String, val linkLabel: Int) {
    PRIVACY("privacy_policy", R.string.legal_privacy),
    TERMS("terms_of_use", R.string.legal_terms),
}

private enum class LegalLanguage(val code: String, val tag: String, val nameForTalkBack: String) {
    RU("RU", "ru", "Русский"),
    KK("KK", "kk", "Казахский"),
    EN("EN", "en", "Английский"),
}

@Composable
internal fun LegalDocumentDialog(document: LegalDocument, onClose: () -> Unit) {
    var language by rememberSaveable(document) { mutableStateOf(LegalLanguage.RU) }
    val tap = LocalUiTap.current
    val assets = LocalContext.current.assets
    val lines = remember(assets, document, language) {
        assets.open("legal/${document.assetName}_${language.tag}.md").bufferedReader().useLines { source ->
            source.filter { it.isNotBlank() }.toList()
        }
    }
    val title = lines.first().removePrefix("# ")
    val locale = remember(language) { LocaleList(language.tag) }
    val body = EnotTypography.BodySmall.copy(lineHeight = 19.sp, localeList = locale)
    DialogPanel(
        title = title,
        onDismiss = onClose,
        footer = {
            AppButton(
                text = stringResource(R.string.learning_close),
                onClick = onClose,
                modifier = Modifier.fillMaxWidth().padding(top = Dimens.Space12),
                textStyle = EnotTypography.CompactAction,
            )
        },
    ) {
        Text(
            text = title,
            modifier = Modifier.fillMaxWidth().semantics { heading() },
            style = EnotTypography.SectionTitle.copy(localeList = locale),
            color = TextPrimary,
            textAlign = TextAlign.Center,
        )
        Row(
            modifier = Modifier.fillMaxWidth().selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(Dimens.Space4),
        ) {
            LegalLanguage.entries.forEach { option ->
                val selected = language == option
                Box(
                    modifier = Modifier.weight(1f).heightIn(min = Dimens.MinTouchTarget)
                        .enotSurface(color = if (selected) Selected else Surface, radius = EnotRadius.Input)
                        .selectable(selected = selected, role = Role.Tab, onClick = {
                            if (language != option) {
                                tap()
                                language = option
                            }
                        })
                        .semantics { contentDescription = option.nameForTalkBack },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = option.code, modifier = Modifier.clearAndSetSemantics {},
                        style = EnotTypography.Link, color = Primary)
                }
            }
        }
        lines.drop(1).forEach { line ->
            when {
                line.startsWith("## ") -> Text(
                    text = line.removePrefix("## "),
                    modifier = Modifier.padding(top = Dimens.Space8).semantics { heading() },
                    style = EnotTypography.Supporting.copy(lineHeight = 20.sp, localeList = locale),
                    color = TextPrimary,
                )
                line.startsWith("- ") -> Row(horizontalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
                    Text(text = "•", modifier = Modifier.clearAndSetSemantics {}, style = body, color = TextPrimary)
                    Text(text = line.removePrefix("- "), style = body, color = TextPrimary)
                }
                else -> Text(text = line, style = body, color = TextPrimary)
            }
        }
    }
}
