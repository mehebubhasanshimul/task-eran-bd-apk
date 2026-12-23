package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ads.BannerAd
import com.example.ui.components.CyberGlassCard
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.viewmodel.MainUiState

/**
 * Earn Hub (v2.2.1) — original Task Earning BD design.
 * Quiz, typing practice, video/ad tasks, micro jobs, job posts, product
 * selling, referral network, notifications. Real balance credit stays with
 * the existing backend tasks + rewarded ads; hub practice points are local.
 * No verification fee is charged anywhere in this app.
 */
@Composable
fun EarnHubScreen(
    uiState: MainUiState,
    onNavigateToTasks: () -> Unit,
    onNavigateToGames: () -> Unit,
    onNavigateToWallet: () -> Unit,
    onWatchRewardedAd: () -> Unit,
) {
    val bn = LocalAppStrings.current.languageCode == "bn"
    val colors = LocalAppColors.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val prefs = remember { context.getSharedPreferences("earn_hub", Context.MODE_PRIVATE) }
    var section by remember { mutableStateOf("home") }
    var notice by remember { mutableStateOf<String?>(null) }
    var typingInput by remember { mutableStateOf("") }
    var typingScore by remember { mutableIntStateOf(prefs.getInt("typing_best", 0)) }
    var productName by remember { mutableStateOf("") }
    var productPrice by remember { mutableStateOf("") }
    val products = remember {
        mutableStateListOf<String>().apply {
            addAll((prefs.getString("products", "") ?: "").split("\n").filter { it.isNotBlank() })
        }
    }
    val doneMicro = remember {
        mutableStateListOf<String>().apply {
            addAll((prefs.getString("micro_done", "") ?: "").split(",").filter { it.isNotBlank() })
        }
    }
    var notifRead by remember { mutableStateOf(prefs.getBoolean("notif_read", false)) }

    fun t(bnText: String, enText: String) = if (bn) bnText else enText
    fun share(text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, t("শেয়ার করুন", "Share")))
    }

    val referralCode = remember(uiState.user?.id, uiState.user?.email) {
        val raw = (uiState.user?.id?.takeIf { it.isNotBlank() }
            ?: uiState.user?.email?.substringBefore("@") ?: "operator")
        "TEBD-" + raw.filter { it.isLetterOrDigit() }.take(8).uppercase().ifBlank { "OPERATOR" }
    }
    val typingTarget = t(
        "আমি প্রতিদিন নতুন কাজ শিখি এবং সৎভাবে আয় করি",
        "I learn new skills every day and earn honestly",
    )

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(t("আয়ের কেন্দ্র", "EARN HUB"), color = colors.textPrimary,
                    fontWeight = FontWeight.Bold, fontSize = 22.sp)
                Text(t("কোনো ভেরিফিকেশন ফি নেই — সম্পূর্ণ ফ্রি শুরু",
                    "No verification fee — start completely free"),
                    color = CyberEmerald, fontSize = 12.sp, fontFamily = JetBrainsMonoFontFamily)
            }
            Box(Modifier.size(44.dp).clip(CircleShape)
                .background(NeonCyan.copy(alpha = 0.15f))
                .clickable { section = "notif" }.testTag("earn_notifications"),
                contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Notifications, contentDescription = "Notifications", tint = NeonCyan)
                if (!notifRead) {
                    Box(Modifier.align(Alignment.TopEnd).size(10.dp).clip(CircleShape)
                        .background(AmberGlow))
                }
            }
        }

        // Balance strip
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(ElectricBlue, NeonCyan.copy(alpha = 0.75f))))
            .padding(18.dp)) {
            Column {
                Text(t("ব্যালেন্স", "BALANCE"), color = ObsidianVoid, fontSize = 11.sp,
                    fontWeight = FontWeight.Bold, fontFamily = JetBrainsMonoFontFamily)
                Text("৳ ${"%.2f".format(uiState.stats.balanceBdt)}  •  ${uiState.stats.points} PTS",
                    color = ObsidianVoid, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(t("উত্তোলন: bKash / Nagad, সর্বনিম্ন ৳৫০",
                    "Withdraw: bKash / Nagad, minimum ৳50"),
                    color = ObsidianVoid.copy(alpha = 0.8f), fontSize = 12.sp)
            }
        }

        BannerAd(modifier = Modifier.fillMaxWidth())

        // Earning paths for everyone (sustainable, ad-revenue tied)
        CyberGlassCard(Modifier.fillMaxWidth(), glowAccent = CyberEmerald) {
            SectionTitle(t("সবাই আয় করতে পারবে — কিভাবে", "Everyone can earn — how"), colors.textPrimary)
            Text(t(
                "• ভিডিও অ্যাড: সম্পূর্ণ দেখলে ৳১ + ১০ PTS (দিনে সর্বোচ্চ ২০ বার)\n" +
                "• সার্ভার টাস্ক: টাস্ক অনুযায়ী BDT + PTS\n" +
                "• কুইজ/টাইপিং/মাইক্রো: প্র্যাকটিস পয়েন্ট ও দক্ষতা\n" +
                "• ১০০ PTS = ৳১ (সার্ভার পয়েন্ট)\n" +
                "• উত্তোলন: bKash/Nagad, সর্বনিম্ন ৳৫০, Pending → Approved/Rejected\n" +
                "আয় অ্যাড fill ও ব্যবহারকারীর ওপর নির্ভর করে — কোনো গ্যারান্টি নেই।",
                "• Video ad: full watch = ৳1 + 10 PTS (max 20/day)\n" +
                "• Server tasks: BDT + PTS per task\n" +
                "• Quiz/typing/micro: practice points & skill\n" +
                "• 100 PTS = ৳1 (server points)\n" +
                "• Withdraw: bKash/Nagad, min ৳50, Pending → Approved/Rejected\n" +
                "Income depends on ad fill & users — no guarantee."),
                color = colors.textSecondary, fontSize = 12.sp)
        }

        notice?.let {
            Text(it, color = CyberEmerald, fontSize = 13.sp,
                modifier = Modifier.testTag("earn_notice"))
        }

        // Feature grid
        val features = listOf(
            Feature("quiz", Icons.Filled.Quiz, t("কুইজ খেলুন", "Play Quiz"),
                t("বাংলাদেশ কুইজ ও গেম", "Bangladesh quiz & games"), AmberGlow),
            Feature("typing", Icons.Filled.Keyboard, t("টাইপিং কাজ", "Typing Jobs"),
                t("টাইপ করে দক্ষতা বাড়ান", "Build typing skill"), NeonCyan),
            Feature("video", Icons.Filled.PlayCircle, t("ভিডিও দেখুন", "Watch Video"),
                t("অ্যাড দেখে ৳১ + ১০ PTS", "Ad: ৳1 + 10 PTS"), CyberEmerald),
            Feature("micro", Icons.Filled.TaskAlt, t("মাইক্রো জব", "Micro Jobs"),
                t("ছোট ছোট কাজের তালিকা", "Small task list"), ElectricBlue),
            Feature("jobs", Icons.Filled.Work, t("চাকরির পোস্ট", "Job Posts"),
                t("রিমোট কাজের খবর", "Remote job listings"), AmberGlow),
            Feature("sell", Icons.Filled.ShoppingBag, t("পণ্য বিক্রি", "Sell Products"),
                t("নিজের পণ্য শেয়ার করুন", "Share your products"), NeonCyan),
            Feature("network", Icons.Filled.Groups, t("নেটওয়ার্ক", "Network"),
                t("রেফারেল কোড শেয়ার", "Share referral code"), CyberEmerald),
            Feature("notif", Icons.Filled.Notifications, t("নোটিফিকেশন", "Notifications"),
                t("সব আপডেট এক জায়গায়", "All updates here"), ElectricBlue),
        )
        features.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { f ->
                    CyberGlassCard(modifier = Modifier.weight(1f).testTag("earn_${f.id}"),
                        glowAccent = f.color,
                        onClick = {
                            when (f.id) {
                                "quiz" -> onNavigateToGames()
                                "video" -> onWatchRewardedAd()
                                "micro" -> section = "micro"
                                else -> section = f.id
                            }
                        }) {
                        Icon(f.icon, contentDescription = f.title, tint = f.color,
                            modifier = Modifier.size(30.dp))
                        Spacer(Modifier.height(8.dp))
                        Text(f.title, color = colors.textPrimary, fontWeight = FontWeight.Bold,
                            fontSize = 15.sp)
                        Text(f.subtitle, color = colors.textSecondary, fontSize = 11.sp)
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        when (section) {
            "typing" -> CyberGlassCard(Modifier.fillMaxWidth(), glowAccent = NeonCyan) {
                SectionTitle(t("টাইপিং প্র্যাকটিস", "Typing Practice"), colors.textPrimary)
                Text(typingTarget, color = AmberGlow, fontSize = 15.sp)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = typingInput, onValueChange = { typingInput = it },
                    modifier = Modifier.fillMaxWidth().testTag("typing_input"),
                    label = { Text(t("এখানে টাইপ করুন", "Type here")) })
                Spacer(Modifier.height(8.dp))
                val correct = typingInput.zip(typingTarget).count { it.first == it.second }
                val accuracy = if (typingInput.isEmpty()) 0
                    else correct * 100 / typingInput.length.coerceAtLeast(1)
                Text(t("সঠিক: $correct/${typingTarget.length} • নির্ভুলতা: $accuracy% • সেরা: $typingScore",
                    "Correct: $correct/${typingTarget.length} • Accuracy: $accuracy% • Best: $typingScore"),
                    color = colors.textSecondary, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                Button(onClick = {
                    if (correct > typingScore) {
                        typingScore = correct
                        prefs.edit().putInt("typing_best", correct).apply()
                    }
                    notice = t("টাইপিং স্কোর সেভ হয়েছে: $correct",
                        "Typing score saved: $correct")
                }, colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)) {
                    Text(t("স্কোর সেভ করুন", "Save Score"), color = ObsidianVoid)
                }
                Text(t("প্র্যাকটিস পয়েন্ট লোকাল — আসল আয় টাস্ক ও অ্যাড থেকে।",
                    "Practice points are local — real earnings come from tasks & ads."),
                    color = colors.textSecondary, fontSize = 11.sp)
            }

            "micro" -> CyberGlassCard(Modifier.fillMaxWidth(), glowAccent = ElectricBlue) {
                SectionTitle(t("মাইক্রো জব তালিকা", "Micro Job List"), colors.textPrimary)
                val jobs = listOf(
                    "profile" to t("প্রোফাইল সম্পূর্ণ করুন", "Complete your profile"),
                    "daily" to t("আজকের টাস্ক শেষ করুন", "Finish today's tasks"),
                    "ad" to t("একটি অ্যাড দেখুন", "Watch one ad"),
                    "share" to t("বন্ধুকে অ্যাপ শেয়ার করুন", "Share app with a friend"),
                    "quiz" to t("একটি কুইজ খেলুন", "Play one quiz"),
                )
                jobs.forEach { (id, label) ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null,
                            tint = if (id in doneMicro) CyberEmerald else colors.textSecondary,
                            modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(label, color = colors.textPrimary, fontSize = 14.sp,
                            modifier = Modifier.weight(1f))
                        if (id !in doneMicro) {
                            Text(t("হয়েছে", "Done"), color = NeonCyan, fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable {
                                    doneMicro.add(id)
                                    prefs.edit().putString("micro_done",
                                        doneMicro.joinToString(",")).apply()
                                }.padding(6.dp))
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Button(onClick = onNavigateToTasks,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)) {
                    Text(t("আসল টাস্কে যান", "Go to Real Tasks"), color = Color.White)
                }
            }

            "jobs" -> CyberGlassCard(Modifier.fillMaxWidth(), glowAccent = AmberGlow) {
                SectionTitle(t("চাকরির পোস্ট", "Job Posts"), colors.textPrimary)
                val posts = listOf(
                    t("জুনিয়র ওয়েব ডেভেলপার — রিমোট", "Junior Web Developer — Remote") to
                        t("HTML/CSS/JavaScript জানলে আবেদন করুন", "Apply if you know HTML/CSS/JavaScript"),
                    t("ডাটা এন্ট্রি অপারেটর — বাসা থেকে", "Data Entry Operator — Work from home") to
                        t("বাংলা ও ইংরেজি টাইপিং দক্ষতা দরকার", "Bangla & English typing skill needed"),
                    t("কাস্টমার সাপোর্ট — রিমোট", "Customer Support — Remote") to
                        t("ভালো যোগাযোগ দক্ষতা দরকার", "Good communication skill needed"),
                )
                posts.forEach { (title, desc) ->
                    Text(title, color = colors.textPrimary, fontWeight = FontWeight.Bold,
                        fontSize = 14.sp)
                    Text(desc, color = colors.textSecondary, fontSize = 12.sp)
                    Text(t("সতর্কতা: আবেদনের নামে টাকা চাইলে দেবেন না।",
                        "Warning: never pay money to apply."),
                        color = AmberGlow, fontSize = 11.sp)
                    Spacer(Modifier.height(10.dp))
                }
            }

            "sell" -> CyberGlassCard(Modifier.fillMaxWidth(), glowAccent = NeonCyan) {
                SectionTitle(t("পণ্য বিক্রি", "Sell Products"), colors.textPrimary)
                OutlinedTextField(value = productName, onValueChange = { productName = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(t("পণ্যের নাম", "Product name")) })
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = productPrice, onValueChange = { productPrice = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(t("দাম (৳)", "Price (BDT)")) })
                Spacer(Modifier.height(8.dp))
                Button(onClick = {
                    if (productName.isNotBlank()) {
                        products.add("${productName.trim()} — ৳${productPrice.trim()}")
                        prefs.edit().putString("products",
                            products.joinToString("\n")).apply()
                        productName = ""; productPrice = ""
                        notice = t("পণ্য যোগ হয়েছে", "Product added")
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)) {
                    Text(t("পণ্য যোগ করুন", "Add Product"), color = ObsidianVoid)
                }
                products.forEach { p ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Text(p, color = colors.textPrimary, fontSize = 14.sp,
                            modifier = Modifier.weight(1f))
                        Icon(Icons.Filled.Share, contentDescription = "Share", tint = NeonCyan,
                            modifier = Modifier.clickable {
                                share(t("বিক্রির জন্য: $p\nযোগাযোগ করুন ইনবক্সে।",
                                    "For sale: $p\nMessage me to buy."))
                            }.padding(6.dp))
                    }
                }
            }

            "network" -> CyberGlassCard(Modifier.fillMaxWidth(), glowAccent = CyberEmerald) {
                SectionTitle(t("আমার নেটওয়ার্ক", "My Network"), colors.textPrimary)
                Text(t("আপনার রেফারেল কোড", "Your referral code"),
                    color = colors.textSecondary, fontSize = 12.sp)
                Text(referralCode, color = CyberEmerald, fontSize = 26.sp,
                    fontWeight = FontWeight.Bold, fontFamily = JetBrainsMonoFontFamily,
                    modifier = Modifier.testTag("referral_code"))
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = {
                        clipboard.setText(AnnotatedString(referralCode))
                        notice = t("কোড কপি হয়েছে", "Code copied")
                    }, colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald)) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null,
                            tint = ObsidianVoid, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(t("কপি", "Copy"), color = ObsidianVoid)
                    }
                    Button(onClick = {
                        share(t(
                            "Task Earning BD অ্যাপে যোগ দাও! আমার রেফারেল কোড: $referralCode\nকোনো ভেরিফিকেশন ফি নেই।",
                            "Join Task Earning BD! My referral code: $referralCode\nNo verification fee."))
                    }, colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)) {
                        Icon(Icons.Filled.Share, contentDescription = null,
                            tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(t("শেয়ার", "Share"), color = Color.White)
                    }
                }
                Text(t("সম্পন্ন টাস্ক: ${uiState.stats.completedCount} • অপেক্ষমাণ: ${uiState.stats.pendingCount}",
                    "Completed tasks: ${uiState.stats.completedCount} • Pending: ${uiState.stats.pendingCount}"),
                    color = colors.textSecondary, fontSize = 12.sp)
            }

            "notif" -> CyberGlassCard(Modifier.fillMaxWidth(), glowAccent = ElectricBlue) {
                SectionTitle(t("নোটিফিকেশন", "Notifications"), colors.textPrimary)
                val notes = listOf(
                    t("স্বাগতম! কোনো ভেরিফিকেশন ফি ছাড়াই আয় শুরু করুন।",
                        "Welcome! Start earning with no verification fee."),
                    t("প্রতিদিন টাস্ক ও অ্যাড দেখে ব্যালেন্স বাড়ান।",
                        "Grow your balance daily with tasks & ads."),
                    t("৳৫০ হলেই bKash/Nagad-এ উত্তোলন করা যাবে।",
                        "Withdraw to bKash/Nagad from ৳50."),
                    t("নতুন: টাইপিং, মাইক্রো জব, পণ্য বিক্রি ও নেটওয়ার্ক।",
                        "New: typing, micro jobs, selling & network."),
                )
                notes.forEach { n ->
                    Row(Modifier.padding(vertical = 6.dp)) {
                        Icon(Icons.Filled.Notifications, contentDescription = null,
                            tint = if (notifRead) colors.textSecondary else AmberGlow,
                            modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(n, color = colors.textPrimary, fontSize = 13.sp)
                    }
                }
                if (!notifRead) {
                    Button(onClick = {
                        notifRead = true
                        prefs.edit().putBoolean("notif_read", true).apply()
                    }, colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)) {
                        Text(t("সব পড়া হয়েছে", "Mark all read"), color = Color.White)
                    }
                }
            }
        }

        Button(onClick = onNavigateToWallet, modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = AmberGlow)) {
            Text(t("ওয়ালেটে যান — bKash / Nagad উত্তোলন",
                "Go to Wallet — bKash / Nagad withdraw"),
                color = ObsidianVoid, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
fun LeaderboardScreen(uiState: MainUiState) {
    val bn = LocalAppStrings.current.languageCode == "bn"
    val colors = LocalAppColors.current
    fun t(bnText: String, enText: String) = if (bn) bnText else enText
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = AmberGlow,
                modifier = Modifier.size(32.dp))
            Spacer(Modifier.width(10.dp))
            Text(t("লিডারবোর্ড", "LEADERBOARD"), color = colors.textPrimary,
                fontWeight = FontWeight.Bold, fontSize = 22.sp)
        }
        CyberGlassCard(Modifier.fillMaxWidth(), glowAccent = AmberGlow) {
            Text(t("আপনার অবস্থান", "Your Standing"), color = colors.textSecondary,
                fontSize = 12.sp, fontFamily = JetBrainsMonoFontFamily)
            Text(uiState.user?.fullName?.ifBlank { null }
                ?: uiState.user?.email?.substringBefore("@") ?: "Operator",
                color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(Modifier.height(8.dp))
            Text(t("পয়েন্ট: ${uiState.stats.points} PTS", "Points: ${uiState.stats.points} PTS"),
                color = AmberGlow, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(t("সম্পন্ন টাস্ক: ${uiState.stats.completedCount}",
                "Completed tasks: ${uiState.stats.completedCount}"),
                color = colors.textSecondary, fontSize = 13.sp)
            Text(t("আজকের আয়: ৳${"%.2f".format(uiState.stats.todayEarnedBdt)}",
                "Today earned: ৳${"%.2f".format(uiState.stats.todayEarnedBdt)}"),
                color = colors.textSecondary, fontSize = 13.sp)
            Text(t("মোট উত্তোলন: ৳${"%.2f".format(uiState.stats.totalWithdrawnBdt)}",
                "Total withdrawn: ৳${"%.2f".format(uiState.stats.totalWithdrawnBdt)}"),
                color = colors.textSecondary, fontSize = 13.sp)
        }
        CyberGlassCard(Modifier.fillMaxWidth(), glowAccent = NeonCyan) {
            Text(t("সার্ভার র‍্যাংকিং শীঘ্রই আসছে — ততদিন নিজের পয়েন্ট বাড়ান টাস্ক ও অ্যাড দিয়ে। ভুয়া র‍্যাংকিং দেখানো হয় না।",
                "Server ranking is coming soon — grow your points with tasks & ads meanwhile. No fake rankings are shown."),
                color = colors.textSecondary, fontSize = 13.sp)
        }
    }
}

private data class Feature(
    val id: String,
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val color: Color,
)

@Composable
private fun SectionTitle(text: String, color: Color) {
    Text(text, color = color, fontWeight = FontWeight.Bold, fontSize = 17.sp)
    Spacer(Modifier.height(10.dp))
}
