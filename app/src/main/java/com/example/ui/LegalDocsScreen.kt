package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Copyright
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CrispBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SacredNavy

private data class LegalSection(
    val heading: String,
    val body: String,
    val badge: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegalDocsScreen(
    docType: LegalDocType,
    onSelectDoc: (LegalDocType) -> Unit,
    onBack: () -> Unit,
    bottomBarPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val (screenTitle, headerIcon) = when (docType) {
        LegalDocType.TERMS -> "Terms & Conditions" to Icons.Filled.Gavel
        LegalDocType.COPYRIGHTS -> "Copyright & Scripture Licenses" to Icons.Filled.Copyright
        LegalDocType.POLICY_RULES -> "Policy Rules & Privacy" to Icons.Filled.VerifiedUser
    }

    val sections = when (docType) {
        LegalDocType.TERMS -> termsAndConditionsSections()
        LegalDocType.COPYRIGHTS -> copyrightAndLicenseSections()
        LegalDocType.POLICY_RULES -> policyRulesSections()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .padding(bottom = bottomBarPadding.calculateBottomPadding())
    ) {
        TopAppBar(
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = headerIcon,
                        contentDescription = null,
                        tint = SacredNavy,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = screenTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary
                    )
                }
            },
            navigationIcon = {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("legal_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Settings",
                        tint = InkPrimary
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = PureWhite,
                scrolledContainerColor = PureWhite
            )
        )

        HorizontalDivider(color = CrispBorder)

        // Document Switcher Bar
        Surface(
            color = PureWhite,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = docType == LegalDocType.TERMS,
                    onClick = { onSelectDoc(LegalDocType.TERMS) },
                    label = { Text("Terms") },
                    modifier = Modifier.testTag("legal_tab_terms")
                )
                FilterChip(
                    selected = docType == LegalDocType.COPYRIGHTS,
                    onClick = { onSelectDoc(LegalDocType.COPYRIGHTS) },
                    label = { Text("Copyrights") },
                    modifier = Modifier.testTag("legal_tab_copyrights")
                )
                FilterChip(
                    selected = docType == LegalDocType.POLICY_RULES,
                    onClick = { onSelectDoc(LegalDocType.POLICY_RULES) },
                    label = { Text("Policy Rules") },
                    modifier = Modifier.testTag("legal_tab_policy")
                )
            }
        }

        HorizontalDivider(color = CrispBorder)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SacredNavy.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, SacredNavy.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "BibleSync Offline Edition • Effective December 2026",
                            style = MaterialTheme.typography.labelLarge,
                            color = SacredNavy,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Transparent Scripture copyright notices, permitted offline & ministry use, and user privacy & Kids Mode policy rules.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                }
            }

            items(sections) { section ->
                LegalSectionCard(section = section)
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun LegalSectionCard(section: LegalSection) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, CrispBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = section.heading,
                    style = MaterialTheme.typography.titleSmall,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                section.badge?.let { badge ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SacredNavy.copy(alpha = 0.1f)
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = SacredNavy,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            Text(
                text = section.body,
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = 22.sp,
                color = InkSecondary
            )
        }
    }
}

private fun termsAndConditionsSections(): List<LegalSection> = listOf(
    LegalSection(
        heading = "1. Acceptance of Terms",
        body = "By installing, opening, or using BibleSync (including all offline Bible readers, split-screen comparison tools, study notes, and Little Bible Explorers Kids Mode), you agree to abide by these Terms and Conditions of Use. If you do not agree with any provision, please discontinue using the application."
    ),
    LegalSection(
        heading = "2. Copyright & Open Scripture Compliance",
        badge = "Copyright",
        body = "BibleSync strictly excludes commercially restricted or copyrighted Bible translations. Specifically, the copyrighted Biblica® Toleo Wazi Neno text has been permanently removed. All 66 books bundled offline in this application are either Public Domain or published under verified open Creative Commons licenses:\n\n" +
            "• King James Version (KJV): Public Domain.\n" +
            "• Kiswahili Unlocked Literal Bible (SWULB): Copyright © 2019 Door43 World Missions Community, licensed under Creative Commons Attribution-ShareAlike 4.0 International (CC BY-SA 4.0).\n" +
            "• Berean Standard Bible (BSB): Dedicated to the Public Domain (CC0 1.0 Universal)."
    ),
    LegalSection(
        heading = "3. Permitted Personal, Ministry & Educational Use",
        body = "You are granted a free, non-exclusive, worldwide license to read, search, bookmark, highlight, compare translations, and study Scripture offline for personal devotion, church teaching, Bible study groups, and non-commercial discipleship."
    ),
    LegalSection(
        heading = "4. ShareAlike & Attribution Duties (Kiswahili ULB)",
        badge = "CC BY-SA 4.0",
        body = "When copying, quoting, printing, or redistributing substantial portions or adaptations of the Kiswahili Unlocked Literal Bible (ULB), you must:\n" +
            "• Keep attribution to Door43 World Missions Community (unfoldingWord / eBible.org).\n" +
            "• Indicate if you made edits or adaptations to the text.\n" +
            "• Share any modified version of that translation under the same CC BY-SA 4.0 license."
    ),
    LegalSection(
        heading = "5. Ownership of Your Notes, Reflections & Study Data",
        body = "All sermon notes, prayers, insights, questions, tags, bookmarks, highlights, and Kids Mode \"What did you learn today?\" reflections that you create inside BibleSync belong solely to you. Your data is stored privately on your device without cloud lock-in."
    ),
    LegalSection(
        heading = "6. Application Software & Artwork License",
        body = "The BibleSync application interface, layout code, custom story retellings, quizzes, and bundled illustrations are provided solely for use within BibleSync and may not be decompiled, repackaged for misleading resale, or falsely branded as endorsed by any third-party publisher."
    ),
    LegalSection(
        heading = "7. Disclaimers & Limitation of Liability",
        body = "BibleSync is provided on an \"AS IS\" and \"AS AVAILABLE\" basis without warranties of any kind. While great care has been taken to preserve verse-by-verse fidelity across all 66 books and biblical accuracy in Kids Mode, the developers are not liable for incidental data loss (such as device resets) or reliance decisions."
    )
)

private fun copyrightAndLicenseSections(): List<LegalSection> = listOf(
    LegalSection(
        heading = "Kiswahili Unlocked Literal Bible (SWULB)",
        badge = "CC BY-SA 4.0",
        body = "Title: Biblia Takatifu — Swahili Unlocked Literal Bible (swhulb)\n" +
            "Copyright © 2019 Door43 World Missions Community (unfoldingWord)\n" +
            "Source: eBible.org & Door43 Catalog (66 Canonical Books)\n\n" +
            "License: Creative Commons Attribution-ShareAlike 4.0 International (CC BY-SA 4.0). You are free to copy, share, distribute, and adapt this text in any format provided you include the attribution above, note any modifications made, and distribute adaptations under CC BY-SA 4.0.\n\n" +
            "Translators & Contributors: Door43 World Missions Community (Alfred Danjuma, Bariki Malisa, Christina Abraham Kileo, Cloud Roman, Daniel Marura Chacha, Erasmus Peter Malelo, Ezekiel Manala, James Makula, Jeremiah Masasi, Lameck Tobotobo, Rev. Charles Mabisa, Rev. Dr. David Magoke, and fellow Kiswahili translators)."
    ),
    LegalSection(
        heading = "King James Version (KJV)",
        badge = "Public Domain",
        body = "Authorized King James Version (1611 / Standard Text), Old & New Testaments (Genesis – Revelation). Published in the Public Domain outside restrictive crown-patent jurisdictions and freely usable for offline reading, research, quotation, and comparison."
    ),
    LegalSection(
        heading = "Berean Standard Bible (BSB)",
        badge = "CC0 1.0",
        body = "The Holy Bible, Berean Standard Bible (BSB) is produced in cooperation with Bible Hub, Discovery Bible, OpenBible.com, and the Berean Bible Translation Committee, and dedicated to the Public Domain under CC0 1.0 Universal—no permission or royalties required."
    ),
    LegalSection(
        heading = "Little Bible Explorers (Kids Mode)",
        badge = "Original Work",
        body = "The 40 bilingual (English & Kiswahili) Bible stories, scene descriptions, 200+ quiz questions, moral takeaways, and custom 3D-style illustrations in Little Bible Explorers are original educational works created faithfully from referenced Scripture passages without copying any copyrighted commercial Bible text."
    ),
    LegalSection(
        heading = "Removed Proprietary Texts Notice",
        badge = "Verified Clean",
        body = "To protect intellectual property rights and ensure full compliance, copyrighted translations (including Biblica® Toleo Wazi Neno) are completely excluded from BibleSync's bundled database and search index."
    )
)

private fun policyRulesSections(): List<LegalSection> = listOf(
    LegalSection(
        heading = "1. Offline-First & Zero-Tracking Privacy Policy",
        badge = "Private",
        body = "• 100% Local Storage: All 31,102 Bible verses per version, your bookmarks, highlights, sermon notes, recent searches, and Kids Mode progress stay exclusively in your device's encrypted app sandbox (SQLite, Room & DataStore).\n" +
            "• Zero Accounts & Zero Ads: No sign-up, no email harvesting, no ad networks, no cross-app tracking pixels, and no behavioral profiling.\n" +
            "• Data Erasure: You may clear recent searches anytime inside Settings or remove all app data by uninstalling or clearing device storage."
    ),
    LegalSection(
        heading = "2. Permissions & Device Access Policy",
        badge = "Least Privilege",
        body = "BibleSync strictly follows Google Play minimum-permission rules:\n" +
            "• POST_NOTIFICATIONS (Optional): Requested only if you choose to enable Daily Verse reminders.\n" +
            "• Boot / Alarm Scheduling (Optional): Used solely to reschedule your chosen Daily Verse reminder after a device restart.\n" +
            "• Prohibited Permissions Not Used: BibleSync NEVER requests camera, microphone, location, contacts, phone state, or broad shared media/storage permissions."
    ),
    LegalSection(
        heading = "3. Children's Safety & Kids Mode Rules",
        badge = "Family Safe",
        body = "Little Bible Explorers (ages 3–12) adheres to strict child-safety principles:\n" +
            "• Ad-Free & Purchase-Free: No advertisements, loot boxes, or third-party links inside Kids Mode.\n" +
            "• Parent/Guardian Controls: Daily screen-time caps (Unlimited, 15, 30, 45, or 60 minutes), age-group filters, and audio toggle in Settings.\n" +
            "• Scriptural Faithfulness: Every children's story stays faithful to biblical events without adding fictional miracles or violating Scripture meaning."
    ),
    LegalSection(
        heading = "4. Content Integrity & Community Rules",
        badge = "Compliance",
        body = "• Do not misrepresent edited notes or paraphrased exports as verbatim official translations.\n" +
            "• Respect CC BY-SA 4.0 attribution whenever quoting or sharing Kiswahili ULB passages publicly.\n" +
            "• Use study notes and daily reminders constructively; keep device usage respectful during worship services and family study."
    ),
    LegalSection(
        heading = "5. Policy Updates & Governance",
        body = "We may revise these Policy Rules and Terms as features evolve or legal/licensing standards update. Any updates take effect immediately within the bundled Terms & Policy pages of the corresponding app release."
    )
)
