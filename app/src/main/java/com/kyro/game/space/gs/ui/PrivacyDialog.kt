package com.kyro.game.space.gs.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyro.game.space.BuildConfig

/** NOX - Game Space privacy policy (kept in English, as published). */
val NOX_PRIVACY_POLICY_TEXT = """
PRIVACY POLICY
Application: NOX - Game Space
Package Name: ${BuildConfig.APPLICATION_ID}
Last Updated: November 2026

1. INTRODUCTION
NOX - Game Space ("we", "our", or "the Application") respects your privacy and is committed to protecting your personal information. This Privacy Policy explains how information is handled when you use our mobile application.

2. INFORMATION COLLECTION AND USE
- We do NOT collect, store on external servers, share, or sell any personally identifiable information (such as your name, email address, phone number, or contacts).
- You are not required to create an account or sign in to use the Application.
- All user preferences and application settings are saved locally on your device only.

3. DEVICE PERMISSIONS
The Application may request standard Android permissions (such as usage access, overlay display, network access, and notifications) strictly to enable core user-requested features and display status alerts. No data accessed through these permissions is transmitted outside your device.

4. THIRD-PARTY SERVICES & ADVERTISING
- The Application uses Google AdMob to display advertisements.
- Third-party advertising partners may automatically collect non-personal device identifiers (such as the Android Advertising ID) and basic diagnostic data to provide and improve ad services in accordance with their own privacy policies.
- Google Privacy & Terms: https://policies.google.com/technologies/ads

5. DATA RETENTION & DELETION
Because your settings are stored locally on your device, you have full control over your data at all times. You may clear all application data via your device's system settings or by uninstalling the Application.

6. CHILDREN'S PRIVACY
The Application does not knowingly collect any personal information from children under the age of 13.

7. CHANGES TO THIS PRIVACY POLICY
We may update our Privacy Policy from time to time. Any changes will be posted within the Application and on our official page. You are advised to review this page periodically for any updates.

8. CONTACT US
If you have any questions or suggestions about our Privacy Policy, please contact us exclusively at:
kyrostudios23@gmail.com
""".trimIndent()

/** Privacy policy, selectable, with a copy button. */
@Composable
fun PrivacyDialog(onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    GlassDialog(onDismiss, "Privacy policy") {
        SelectionContainer {
            // material3 Text on purpose: the policy is published in English and is not translated.
            androidx.compose.material3.Text(NOX_PRIVACY_POLICY_TEXT, color = GS.Dim, fontSize = 12.sp, lineHeight = 17.sp)
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp, androidx.compose.ui.Alignment.End)) {
            SmallButton("COPY", primary = false) {
                val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("Privacy policy", NOX_PRIVACY_POLICY_TEXT))
                ctx.toast("Copied")
            }
            SmallButton("CLOSE", onClick = onDismiss)
        }
    }
}
