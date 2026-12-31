package com.galyaminsky.zachetenot.ui.screens.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.galyaminsky.zachetenot.ui.theme.ZachetEnotTheme

@Preview(name = "Политика конфиденциальности · 402 × 874", widthDp = 402, heightDp = 874, showSystemUi = true)
@Preview(name = "Политика конфиденциальности · компактный экран", widthDp = 320, heightDp = 640, showSystemUi = true)
@Composable
private fun PrivacyPolicyPreview() {
    ZachetEnotTheme { LegalDocumentDialog(document = LegalDocument.PRIVACY, onClose = {}) }
}

@Preview(name = "Условия использования · 402 × 874", widthDp = 402, heightDp = 874, showSystemUi = true)
@Preview(name = "Условия использования · крупный шрифт", widthDp = 320, heightDp = 640, fontScale = 1.3f, showSystemUi = true)
@Composable
private fun TermsOfUsePreview() {
    ZachetEnotTheme { LegalDocumentDialog(document = LegalDocument.TERMS, onClose = {}) }
}
