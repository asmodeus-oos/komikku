package eu.kanade.presentation.more

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import eu.kanade.tachiyomi.R
import tachiyomi.presentation.core.components.KmkIconWell
import tachiyomi.presentation.core.theme.KmkTheme
// KMK <--

@Composable
fun LogoHeader() {
    // KMK -->
    val kmk = KmkTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 28.dp, bottom = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        KmkIconWell(
            size = 76.dp,
            cornerRadius = 24.dp,
            containerColor = kmk.card,
            contentColor = kmk.textPrimary,
            border = KmkTheme.borderStroke,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_komikku),
                contentDescription = null,
                tint = kmk.textPrimary,
                modifier = Modifier.size(40.dp),
            )
        }
    }
    // KMK <--
}
