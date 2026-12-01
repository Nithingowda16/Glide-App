package com.glide.driver

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.text.googlefonts.GoogleFont.Provider
import androidx.compose.ui.text.googlefonts.R as GoogleFontR
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glide.driver.preview.DemoPreviewData as Demo
import java.util.Locale

private val Ink = Color(0xFF18212B)
private val Muted = Color(0xFF75808B)
private val Blue = Color(0xFF1769E0)
private val CanvasColor = Color(0xFFF4F6F8)
private val Green = Color(0xFF18845B)
private val Line = Color(0xFFE8ECF0)
private val GoogleFontsProvider = Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = GoogleFontR.array.com_google_android_gms_fonts_certs
)
private val GlideFont = FontFamily(
    Font(googleFont = GoogleFont("Nunito Sans"), fontProvider = GoogleFontsProvider, weight = FontWeight.W400),
    Font(googleFont = GoogleFont("Nunito Sans"), fontProvider = GoogleFontsProvider, weight = FontWeight.W500),
    Font(googleFont = GoogleFont("Nunito Sans"), fontProvider = GoogleFontsProvider, weight = FontWeight.W600),
    Font(googleFont = GoogleFont("Nunito Sans"), fontProvider = GoogleFontsProvider, weight = FontWeight.W700),
    Font(googleFont = GoogleFont("Nunito Sans"), fontProvider = GoogleFontsProvider, weight = FontWeight.W800)
)
private val GlideTypography = run {
    val base = Typography()
    Typography(
        displayLarge = base.displayLarge.copy(fontFamily = GlideFont),
        displayMedium = base.displayMedium.copy(fontFamily = GlideFont),
        displaySmall = base.displaySmall.copy(fontFamily = GlideFont),
        headlineLarge = base.headlineLarge.copy(fontFamily = GlideFont),
        headlineMedium = base.headlineMedium.copy(fontFamily = GlideFont),
        headlineSmall = base.headlineSmall.copy(fontFamily = GlideFont),
        titleLarge = base.titleLarge.copy(fontFamily = GlideFont),
        titleMedium = base.titleMedium.copy(fontFamily = GlideFont),
        titleSmall = base.titleSmall.copy(fontFamily = GlideFont),
        bodyLarge = base.bodyLarge.copy(fontFamily = GlideFont),
        bodyMedium = base.bodyMedium.copy(fontFamily = GlideFont),
        bodySmall = base.bodySmall.copy(fontFamily = GlideFont),
        labelLarge = base.labelLarge.copy(fontFamily = GlideFont),
        labelMedium = base.labelMedium.copy(fontFamily = GlideFont),
        labelSmall = base.labelSmall.copy(fontFamily = GlideFont)
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(244, 246, 248)
        window.navigationBarColor = android.graphics.Color.WHITE
        setContent { GlideDriverApp() }
    }
}

private enum class Tab(val title: String) { Home("Home"), Trips("Trips"), Schedule("Schedule"), Earnings("Earnings"), Profile("Profile") }
private enum class Page { Main, Login, Otp, Face, Booking, TripDetails, Navigate, Arrived, Boarding, ActiveTrip, DropOff, EndTrip, Summary, Notifications, Safety }
private enum class Category { Upcoming, Active, Completed, Cancelled }

@Composable
private fun GlideDriverApp() {
    var tab by remember { mutableStateOf(Tab.Home) }
    var page by remember { mutableStateOf(Page.Main) }
    var duty by remember { mutableStateOf(false) }
    var dutyDialog by remember { mutableStateOf(false) }
    var rejectDialog by remember { mutableStateOf(false) }
    var endDialog by remember { mutableStateOf(false) }
    var boarded by remember { mutableStateOf(false) }
    var dropped by remember { mutableStateOf(false) }
    var voiceEnabled by remember { mutableStateOf(true) }
    var filter by remember { mutableStateOf(Category.Upcoming) }
    val context = LocalContext.current
    val speech = remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(context) {
        val engine = TextToSpeech(context) { status -> if (status == TextToSpeech.SUCCESS) speech.value?.language = Locale.US }
        speech.value = engine
        onDispose { engine.stop(); engine.shutdown(); speech.value = null }
    }

    MaterialTheme(
        colorScheme = lightColorScheme(primary = Blue, background = CanvasColor, surface = Color.White, onSurface = Ink),
        typography = GlideTypography
    ) {
        val inFlow = page != Page.Main
        Scaffold(
            containerColor = CanvasColor,
            topBar = {
                if (inFlow) {
                    TopAppBarLite(
                        title = flowTitle(page),
                        onBack = { page = if (page == Page.Summary) Page.Main else previousPage(page) },
                        action = if (page == Page.Booking) ({ page = Page.Main }) else null
                    )
                }
            },
            bottomBar = {
                if (!inFlow) NavigationBar(containerColor = Color.White, tonalElevation = 0.dp) {
                    Tab.entries.forEach { item ->
                        NavigationBarItem(
                            selected = tab == item,
                            onClick = { tab = item },
                            icon = { Icon(tabIcon(item), contentDescription = item.title, modifier = Modifier.size(21.dp)) },
                            label = { Text(item.title, fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = Blue, selectedTextColor = Blue, indicatorColor = Color(0xFFEAF2FF), unselectedIconColor = Muted, unselectedTextColor = Muted)
                        )
                    }
                }
            }
        ) { padding ->
            Box(Modifier.padding(padding).fillMaxSize()) {
            if (!inFlow) {
                when (tab) {
                    Tab.Home -> HomeScreen(duty, { dutyDialog = true }, { page = Page.Notifications }, { page = Page.Safety }, { page = Page.Booking })
                    Tab.Trips -> TripsScreen(filter, { filter = it }, { page = Page.TripDetails })
                    Tab.Schedule -> ScheduleScreen()
                    Tab.Earnings -> EarningsScreen()
                    Tab.Profile -> ProfileScreen(duty, voiceEnabled, { voiceEnabled = it }, { page = Page.Login }, { page = Page.Notifications }, { page = Page.Safety })
                }
            } else {
                FlowScreen(
                    page = page,
                    modifier = Modifier.fillMaxSize(),
                    voiceEnabled = voiceEnabled,
                    onSpeak = { speech.value?.speak(Demo.announcement, TextToSpeech.QUEUE_FLUSH, null, "booking-preview") },
                    onNavigate = { page = it },
                    onBoarded = { boarded = it },
                    boarded = boarded,
                    dropped = dropped,
                    onDropped = { dropped = it },
                    onReject = { rejectDialog = true },
                    onDismissBooking = { page = Page.Main }
                )
            }
            }
        }
        if (dutyDialog) ConfirmDialog(
            title = if (duty) "Go off duty?" else "Go on duty?",
            text = if (duty) "You will stop receiving new trip requests in this preview." else "You are ready to receive trip requests in this preview.",
            confirm = if (duty) "Go off duty" else "Go on duty",
            onDismiss = { dutyDialog = false }, onConfirm = { duty = !duty; dutyDialog = false }
        )
        if (rejectDialog) ConfirmDialog("Reject this trip?", "This local preview request will be dismissed.", "Reject trip", { rejectDialog = false }, { rejectDialog = false; page = Page.Main })
        if (endDialog) ConfirmDialog("End this trip?", "Review the trip before completing it.", "End trip", { endDialog = false }, { endDialog = false; page = Page.Summary })
    }
}

@Composable
private fun FlowScreen(
    page: Page, modifier: Modifier, voiceEnabled: Boolean, onSpeak: () -> Unit, onNavigate: (Page) -> Unit,
    onBoarded: (Boolean) -> Unit, boarded: Boolean, dropped: Boolean, onDropped: (Boolean) -> Unit,
    onReject: () -> Unit, onDismissBooking: () -> Unit
) {
    when (page) {
        Page.Login -> LoginScreen({ onNavigate(Page.Otp) }, { onNavigate(Page.Main) })
        Page.Otp -> OtpScreen({ onNavigate(Page.Face) }, { onNavigate(Page.Login) })
        Page.Face -> FaceScreen({ onNavigate(Page.Main) })
        Page.Booking -> BookingScreen(voiceEnabled, onSpeak, { onNavigate(Page.TripDetails) }, onReject, onDismissBooking)
        Page.TripDetails -> TripDetailsScreen({ onNavigate(Page.Navigate) })
        Page.Navigate -> MapFlowScreen("Navigate to pickup", "Pickup in 12 min", "6.4 km", Demo.pickup, "ARRIVED AT PICKUP", { onNavigate(Page.Arrived) })
        Page.Arrived -> ArrivedScreen({ onNavigate(Page.Boarding) })
        Page.Boarding -> BoardingScreen(boarded, onBoarded, { onNavigate(Page.ActiveTrip) })
        Page.ActiveTrip -> MapFlowScreen("Active trip", "Drop in 24 min", "14.2 km", Demo.drop, "GO TO DROP-OFF", { onNavigate(Page.DropOff) })
        Page.DropOff -> DropOffScreen(dropped, { onDropped(true) }, { onNavigate(Page.EndTrip) })
        Page.EndTrip -> EndTripScreen({ onNavigate(Page.Summary) })
        Page.Summary -> SummaryScreen({ onNavigate(Page.Main) })
        Page.Notifications -> NotificationsScreen()
        Page.Safety -> SafetyScreen()
        Page.Main -> Unit
    }
}

@Composable
private fun HomeScreen(duty: Boolean, onDuty: () -> Unit, notifications: () -> Unit, safety: () -> Unit, previewBooking: () -> Unit) {
    ScreenScroll {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(48)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Good morning", color = Muted, fontSize = 13.sp)
                Text(Demo.driverName, color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Driver ID · ${Demo.driverId}", color = Muted, fontSize = 12.sp)
            }
            IconButton(onClick = notifications, modifier = Modifier.size(46.dp).background(Color.White, CircleShape)) { Icon(Icons.Default.Notifications, "Notifications", tint = Ink) }
        }
        Spacer(Modifier.height(4.dp))
        SurfaceCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    StatusPill(if (duty) "ON DUTY" else "OFF DUTY", if (duty) Green else Muted)
                    Spacer(Modifier.height(11.dp))
                    Text(if (duty) "You're ready to drive" else "Ready when you are", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Text(if (duty) "Trip requests are enabled in this preview." else "Go on duty to see your driving dashboard.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
                }
                DutyRing(duty)
            }
            Spacer(Modifier.height(16.dp))
            PrimaryButton(if (duty) "GO OFF DUTY" else "GO ON DUTY", onDuty)
        }
        SectionHeading("Today", "${Demo.scheduled.substringAfter("· ")} shift")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard("Completed", "3", "trips", Modifier.weight(1f))
            MetricCard("Agreed fares", "₹1,240", "today", Modifier.weight(1f))
        }
        SectionHeading("Upcoming", "View schedule  ›")
        SurfaceCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(Color(0xFFEAF2FF)), contentAlignment = Alignment.Center) { Icon(Icons.Default.DirectionsCar, null, tint = Blue) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("ETS · ${Demo.scheduled}", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Text("${Demo.pickup} → ${Demo.drop}", color = Muted, fontSize = 12.sp, maxLines = 1)
                }
                Icon(Icons.Default.ChevronRight, null, tint = Muted)
            }
        }
        SectionHeading("Drive preview", "Design preview")
        LeafletMap(Modifier.fillMaxWidth().height(178.dp), showRoute = true)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SecondaryButton("Preview booking", previewBooking, Modifier.weight(1f))
            SecondaryButton("Safety center", safety, Modifier.weight(1f))
        }
        PreviewNotice()
    }
}

@Composable
private fun BookingScreen(voiceEnabled: Boolean, onSpeak: () -> Unit, accept: () -> Unit, reject: () -> Unit, close: () -> Unit) {
    ScreenScroll {
        PreviewNotice()
        Row(verticalAlignment = Alignment.CenterVertically) {
            StatusPill("NEW REQUEST", Blue)
            Spacer(Modifier.weight(1f))
            Text("00:42", color = Muted, fontWeight = FontWeight.SemiBold)
        }
        SurfaceCard {
            Row(verticalAlignment = Alignment.Bottom) {
                Column(Modifier.weight(1f)) {
                    Text("AGREED DRIVER FARE", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = .7.sp)
                    Text(Demo.fare, color = Ink, fontSize = 36.sp, fontWeight = FontWeight.Bold)
                }
                StatusPill(Demo.service, Green)
            }
            DividerLine()
            LocationPair(Demo.pickup, Demo.drop)
            DividerLine()
            InfoLine("Scheduled", Demo.scheduled)
            InfoLine("Employees", "1 employee")
        }
        SurfaceCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.VolumeUp, null, tint = Blue)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Voice announcement", color = Ink, fontWeight = FontWeight.SemiBold)
                    Text(if (voiceEnabled) "Ready to play" else "Announcements turned off", color = Muted, fontSize = 12.sp)
                }
                TextButton(onClick = onSpeak, enabled = voiceEnabled) { Icon(Icons.Default.PlayArrow, null); Text("Replay") }
            }
        }
        PrimaryButton("ACCEPT TRIP", accept)
        SecondaryButton("Reject request", reject)
    }
}

@Composable
private fun TripDetailsScreen(onContinue: () -> Unit) {
    ScreenScroll {
        PreviewNotice()
        SurfaceCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) { Text("${Demo.service} trip", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold); Text("Trip ${Demo.tripId}", color = Muted, fontSize = 13.sp) }
                Text(Demo.fare, color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            DividerLine()
            LocationPair(Demo.pickup, Demo.drop)
            DividerLine()
            InfoLine("Pickup time", Demo.scheduled)
            InfoLine("Shift", Demo.shift)
            InfoLine("Employees", "1 assigned")
        }
        Text("Assigned employee", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        EmployeeCard(false, {}, false)
        PrimaryButton("START NAVIGATION", onContinue)
    }
}

@Composable
private fun MapFlowScreen(title: String, eta: String, distance: String, destination: String, action: String, onAction: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text(title, color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold); Text("Driving preview · not live navigation", color = Muted, fontSize = 12.sp) }
            StatusPill("PREVIEW", Blue)
        }
        LeafletMap(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(26.dp)), showRoute = true)
        SurfaceCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) { Text(eta, color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold); Text("$distance remaining", color = Muted, fontSize = 13.sp) }
                Text("•••", color = Muted, fontSize = 20.sp)
            }
            Spacer(Modifier.height(12.dp))
            LocationDotLine(destination)
            Spacer(Modifier.height(14.dp))
            PrimaryButton(action, onAction)
        }
    }
}

@Composable
private fun ArrivedScreen(onStart: () -> Unit) {
    ScreenScroll {
        SuccessMark("Arrived at pickup")
        Text(Demo.pickup, color = Muted, fontSize = 14.sp)
        SurfaceCard {
            Text("Employee pickup", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            EmployeeCard(false, {}, false)
        }
        PrimaryButton("CONTINUE TO BOARDING", onStart)
    }
}

@Composable
private fun BoardingScreen(boarded: Boolean, onBoarded: (Boolean) -> Unit, onContinue: () -> Unit) {
    ScreenScroll {
        PreviewNotice()
        Text("Pickup progress", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Confirm each employee as they board.", color = Muted, fontSize = 14.sp)
        EmployeeCard(boarded, { onBoarded(!boarded) }, true)
        InfoLine("Pickup", Demo.pickup)
        PrimaryButton(if (boarded) "START TRIP" else "MARK BOARDED TO CONTINUE", onContinue, enabled = boarded)
        Text("Marking boarding is a local preview action.", color = Muted, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun DropOffScreen(dropped: Boolean, onDrop: () -> Unit, onContinue: () -> Unit) {
    ScreenScroll {
        PreviewNotice()
        Text("Employee drop-off", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        SurfaceCard {
            EmployeeCard(dropped, onDrop, !dropped)
            DividerLine()
            LocationDotLine(Demo.drop)
            Spacer(Modifier.height(8.dp))
            InfoLine("Shift", Demo.shift)
            if (dropped) StatusPill("DROPPED · 9:06 AM", Green)
        }
        if (!dropped) PrimaryButton("MARK DROPPED", onDrop) else PrimaryButton("REVIEW TRIP COMPLETION", onContinue)
    }
}

@Composable
private fun EndTripScreen(onEnd: () -> Unit) {
    ScreenScroll {
        Icon(Icons.Default.Check, null, tint = Green, modifier = Modifier.size(46.dp).clip(CircleShape).background(Color(0xFFE6F5EE)).padding(11.dp))
        Text("Ready to finish?", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Check the trip details before completing this preview.", color = Muted, fontSize = 14.sp)
        SurfaceCard { InfoLine("Employees transported", "1"); InfoLine("Trip", "${Demo.service} · ${Demo.tripId}"); InfoLine("Agreed fare", Demo.fare) }
        PrimaryButton("END TRIP", onEnd, destructive = true)
        Text("You’ll confirm before the trip is marked complete.", color = Muted, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun SummaryScreen(onDone: () -> Unit) {
    ScreenScroll {
        SuccessMark("Trip complete")
        Text("Your trip summary", color = Muted, fontSize = 14.sp)
        SurfaceCard {
            Text(Demo.fare, color = Ink, fontSize = 34.sp, fontWeight = FontWeight.Bold)
            Text("Agreed driver fare", color = Muted, fontSize = 13.sp)
            DividerLine()
            InfoLine("Trip type", Demo.service)
            InfoLine("Pickup", Demo.pickup)
            InfoLine("Drop", Demo.drop)
            InfoLine("Started", "8:32 AM")
            InfoLine("Completed", "9:06 AM")
            InfoLine("Duration · distance", "34 min · 20.6 km")
            InfoLine("Employees", "1 transported")
        }
        PrimaryButton("DONE", onDone)
    }
}

@Composable
private fun TripsScreen(filter: Category, onFilter: (Category) -> Unit, openTrip: () -> Unit) {
    ScreenScroll {
        PageHeading("Trips", "Your assignments and history")
        PreviewNotice()
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Category.entries.forEach { category -> FilterChip(selected = filter == category, onClick = { onFilter(category) }, label = { Text(category.name.lowercase().replaceFirstChar { it.uppercase() }, fontSize = 12.sp) }) }
        }
        SurfaceCard(Modifier.clickable(onClick = openTrip)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) { Text("${Demo.service} · ${Demo.scheduled}", color = Ink, fontWeight = FontWeight.Bold); Text("Trip ${Demo.tripId}", color = Muted, fontSize = 12.sp) }
                StatusPill(if (filter == Category.Active) "ACTIVE" else "UPCOMING", Blue)
            }
            Spacer(Modifier.height(12.dp))
            LocationPair(Demo.pickup, Demo.drop)
            DividerLine()
            Row { Text("1 employee", color = Muted, fontSize = 13.sp, modifier = Modifier.weight(1f)); Text(Demo.fare, color = Ink, fontWeight = FontWeight.Bold) }
        }
        Text("DEMONSTRATION TRIP · LOCAL PREVIEW", color = Muted, fontSize = 10.sp, letterSpacing = .5.sp)
    }
}

@Composable
private fun ScheduleScreen() {
    ScreenScroll {
        PageHeading("Schedule", "Your day at a glance")
        PreviewNotice()
        SurfaceCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) { Text("TODAY", color = Blue, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = .9.sp); Text("Monday, 14 July", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold) }
                Text("‹     ›", color = Muted, fontSize = 16.sp)
            }
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) { listOf("M\n14", "T\n15", "W\n16", "T\n17", "F\n18").forEachIndexed { index, value -> Text(value, color = if (index == 0) Blue else Muted, fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(if (index == 0) Color(0xFFEAF2FF) else Color.Transparent).padding(horizontal = 12.dp, vertical = 8.dp)) } }
        }
        Text("TODAY'S ASSIGNMENTS", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = .7.sp)
        TimelineItem("8:30 AM", "ETS employee pickup", "Pickup · Electronic City", "9:00 AM – 6:00 PM", true)
        TimelineItem("2:15 PM", "RAC scheduled trip", "Pickup · Koramangala", "2 passengers", false)
        Text("Demonstration schedule · local preview", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun EarningsScreen() {
    var period by remember { mutableStateOf("Week") }
    ScreenScroll {
        PageHeading("Earnings", "Your agreed fares")
        PreviewNotice()
        SurfaceCard {
            Text("TODAY", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = .8.sp)
            Text("₹1,240", color = Ink, fontSize = 34.sp, fontWeight = FontWeight.Bold)
            Text("3 completed trips", color = Muted, fontSize = 13.sp)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("Week", "Month").forEach { FilterChip(selected = period == it, onClick = { period = it }, label = { Text(it) }) } }
        SurfaceCard {
            Text("${period}ly overview", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(if (period == "Week") "₹6,840" else "₹24,560", color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            EarningsChart()
            Row { Text("Completed trips", color = Muted, modifier = Modifier.weight(1f)); Text(if (period == "Week") "18" else "64", color = Ink, fontWeight = FontWeight.SemiBold) }
        }
        Text("RECENT TRIPS", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = .7.sp)
        SurfaceCard { InfoLine("Today · ETS", "₹450"); DividerLine(); InfoLine("Today · RAC", "₹390"); DividerLine(); InfoLine("Yesterday · ETS", "₹520") }
        Text("Preview amounts only · not live earnings", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun ProfileScreen(duty: Boolean, voice: Boolean, setVoice: (Boolean) -> Unit, login: () -> Unit, notifications: () -> Unit, safety: () -> Unit) {
    ScreenScroll {
        PageHeading("Profile", "Your driver account")
        PreviewNotice()
        SurfaceCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(62)
                Spacer(Modifier.width(14.dp))
                Column { Text(Demo.driverName, color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold); Text("Driver ID · ${Demo.driverId}", color = Muted, fontSize = 13.sp); Text(Demo.mobile, color = Muted, fontSize = 13.sp) }
            }
        }
        SurfaceCard {
            Text("Driver information", color = Ink, fontWeight = FontWeight.Bold)
            DividerLine()
            InfoLine("Driving licence", "KA 03 2020 004281")
            InfoLine("Assigned vehicle", "KA 05 MN 4821 · Sedan")
            InfoLine("Duty status", if (duty) "On duty" else "Off duty")
            InfoLine("Completed trips", "128")
        }
        SurfaceCard {
            Text("Preferences", color = Ink, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) { Text("Voice announcements", color = Ink, fontWeight = FontWeight.Medium); Text("Preview spoken booking details", color = Muted, fontSize = 12.sp) }
                Switch(voice, setVoice)
            }
            SettingLine("Notifications", notifications)
            SettingLine("Safety center", safety)
        }
        SecondaryButton("Preview login flow", login)
        Text("Profile details are demonstration values", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun LoginScreen(continueToOtp: () -> Unit, backHome: () -> Unit) {
    var number by remember { mutableStateOf("") }
    ScreenScroll {
        Spacer(Modifier.height(18.dp))
        BrandMark()
        Spacer(Modifier.height(30.dp))
        Text("Welcome to Glide", color = Ink, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Sign in to get on the road.", color = Muted, fontSize = 15.sp)
        Spacer(Modifier.height(24.dp))
        Text("Mobile number", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = number, onValueChange = { number = it.take(10) }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(14.dp), placeholder = { Text("98765 43210") }, leadingIcon = { Text("+91", color = Ink, fontWeight = FontWeight.Medium, modifier = Modifier.padding(start = 10.dp)) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
        Spacer(Modifier.height(18.dp))
        PrimaryButton("CONTINUE", continueToOtp, enabled = number.length >= 10)
        Spacer(Modifier.height(18.dp))
        Text("By continuing, you agree to the Terms of Service and Privacy Policy.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.weight(1f))
        Text("Design preview · no phone number is sent", color = Muted, fontSize = 11.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
    }
}

@Composable
private fun OtpScreen(verify: () -> Unit, changeNumber: () -> Unit) {
    var otp by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    ScreenScroll {
        Spacer(Modifier.height(25.dp))
        Text("Verify your number", color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("Enter the six-digit code sent to ${Demo.mobile}.", color = Muted, fontSize = 14.sp)
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(value = otp, onValueChange = { otp = it.filter(Char::isDigit).take(6) }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(14.dp), placeholder = { Text("•  •  •  •  •  •", letterSpacing = 6.sp) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Text("Code expires in 00:28", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 9.dp))
        Row(verticalAlignment = Alignment.CenterVertically) { Text("Didn't get a code?", color = Muted, fontSize = 13.sp); TextButton(onClick = {}) { Text("Resend") } }
        TextButton(onClick = changeNumber) { Text("Change mobile number") }
        PrimaryButton(if (loading) "VERIFYING…" else "VERIFY", { loading = true; verify() }, enabled = otp.length == 6 && !loading)
        Spacer(Modifier.height(14.dp))
        Text("Preview accepts any 6 digits", color = Muted, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun FaceScreen(complete: () -> Unit) {
    ScreenScroll {
        Text("Verify your identity", color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("Center your face in the frame to continue.", color = Muted, fontSize = 14.sp)
        Spacer(Modifier.height(20.dp))
        Box(Modifier.fillMaxWidth().height(330.dp).clip(RoundedCornerShape(28.dp)).background(Color(0xFFE8EDF2)), contentAlignment = Alignment.Center) {
            Box(Modifier.size(220.dp, 270.dp).border(2.dp, Blue, RoundedCornerShape(110.dp)))
            Column(Modifier.align(Alignment.BottomCenter).padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) { Text("Camera preview design", color = Muted, fontSize = 12.sp); Text("Good lighting · face visible", color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Medium) }
        }
        Spacer(Modifier.height(18.dp))
        SurfaceCard { InfoLine("Status", "Ready to verify"); Text("Camera verification will be connected in a later phase.", color = Muted, fontSize = 12.sp) }
        PrimaryButton("COMPLETE PREVIEW", complete)
        Text("No camera or identity check is performed", color = Muted, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun NotificationsScreen() {
    ScreenScroll {
        PageHeading("Notifications", "Updates for your workday")
        PreviewNotice()
        NotificationCard("New trip request", "ETS pickup at Electronic City · 8:30 AM", "2 min ago", true)
        NotificationCard("Schedule updated", "Your afternoon assignment has changed.", "Yesterday", true)
        NotificationCard("Safety reminder", "Take a short break between long trips.", "Monday", false)
    }
}

@Composable
private fun SafetyScreen() {
    var confirm by remember { mutableStateOf(false) }
    ScreenScroll {
        PageHeading("Safety center", "Support is close at hand")
        PreviewNotice()
        SurfaceCard {
            Text("Need urgent help?", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("Contact your emergency support team. SOS is a design preview and will not send an alert.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
            Spacer(Modifier.height(14.dp))
            Button(onClick = { confirm = true }, modifier = Modifier.fillMaxWidth().height(54.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC93C3C)), shape = RoundedCornerShape(14.dp)) { Icon(Icons.Default.Security, null); Spacer(Modifier.width(8.dp)); Text("SOS EMERGENCY") }
        }
        SurfaceCard { Text("Emergency contacts", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold); DividerLine(); InfoLine("Glide support", "+91 80 4567 8900"); InfoLine("Emergency services", "112") }
        SurfaceCard { InfoLine("Current trip", "${Demo.service} · ${Demo.tripId}"); InfoLine("Escort status", "Not required") }
    }
    if (confirm) ConfirmDialog("Send an SOS?", "This preview does not contact emergency services.", "Confirm SOS", { confirm = false }, { confirm = false })
}

@Composable
private fun EmployeeCard(done: Boolean, onAction: () -> Unit, showAction: Boolean) {
    Row(verticalAlignment = Alignment.Top) {
        Avatar(42)
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(Demo.employeeName, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Text("${Demo.employeeId} · Shift ${Demo.shift}", color = Muted, fontSize = 11.sp)
            Text("${Demo.pickup} → ${Demo.drop}", color = Muted, fontSize = 11.sp, maxLines = 2)
            Spacer(Modifier.height(3.dp))
            StatusPill(if (done) "BOARDED" else "YET TO BOARD", if (done) Green else Muted)
        }
        if (showAction) TextButton(onClick = onAction) { Text(if (done) "Undo" else "Board") }
    }
}

@Composable
private fun TimelineItem(time: String, title: String, subtitle: String, detail: String, next: Boolean) {
    Row(verticalAlignment = Alignment.Top) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(62.dp)) {
            Text(time, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(7.dp))
            Box(Modifier.size(10.dp).background(if (next) Blue else Color(0xFFABB5BF), CircleShape))
            Box(Modifier.width(1.dp).height(64.dp).background(Line))
        }
        SurfaceCard(Modifier.weight(1f)) {
            Text(title, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(subtitle, color = Muted, fontSize = 12.sp)
            Text(detail, color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun EarningsChart() {
    val bars = listOf(.35f, .58f, .42f, .76f, .55f, .90f, .65f)
    Row(Modifier.fillMaxWidth().height(124.dp).padding(vertical = 12.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.Bottom) {
        bars.forEachIndexed { index, bar ->
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                Box(Modifier.width(22.dp).fillMaxHeight(bar).clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp)).background(if (index == 5) Blue else Color(0xFFB9D2F8)))
                Text(listOf("M", "T", "W", "T", "F", "S", "S")[index], color = Muted, fontSize = 10.sp, modifier = Modifier.padding(top = 5.dp))
            }
        }
    }
}

@Composable
private fun LeafletMap(modifier: Modifier = Modifier, showRoute: Boolean) {
    val html = remember(showRoute) { leafletPreviewHtml(showRoute) }
    AndroidView(
        modifier = modifier.clip(RoundedCornerShape(26.dp)),
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                webViewClient = WebViewClient()
                setBackgroundColor(android.graphics.Color.rgb(238, 242, 238))
                loadDataWithBaseURL("https://glide-preview.local/", html, "text/html", "UTF-8", null)
            }
        }
    )
}

private fun leafletPreviewHtml(showRoute: Boolean): String {
    val routeJs = if (showRoute) """
        const points = [[12.8393,77.6770],[12.8580,77.6640],[12.8840,77.6500],[12.9200,77.6400],[12.9698,77.7500]];
        L.polyline(points,{color:'#1769e0',weight:5,opacity:.9,lineCap:'round'}).addTo(map);
        L.marker(points[0],{icon:pin('#1769e0','•')}).addTo(map);
        L.marker(points[points.length-1],{icon:pin('#18845b','•')}).addTo(map);
        map.fitBounds(points,{padding:[32,32]});
    """ else """
        L.circleMarker([12.9716,77.5946],{radius:8,color:'#fff',weight:3,fillColor:'#1769e0',fillOpacity:1}).addTo(map);
    """
    return """<!doctype html><html><head><meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no" />
      <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/leaflet@1.9.4/dist/leaflet.css" integrity="sha256-p4NxAoJBhIIN+hmNHrzRCf9tD/miZyoHS5obTRR9BMY=" crossorigin="anonymous" />
      <style>html,body,#map{height:100%;width:100%;margin:0;background:#eef2ee;font-family:Arial,sans-serif}.leaflet-control-attribution{font-size:9px!important}.leaflet-control-zoom a{color:#18212b!important}.pin{width:24px;height:24px;border:3px solid white;border-radius:50%;box-shadow:0 2px 8px #0003;display:flex;align-items:center;justify-content:center;color:white;font-weight:bold}.leaflet-container{background:#eef2ee}</style>
      </head><body><div id="map" aria-label="Leaflet map design preview"></div>
      <script src="https://cdn.jsdelivr.net/npm/leaflet@1.9.4/dist/leaflet.js" integrity="sha256-20nQCchB9co0qIjJZRGuk2/Z9VM+kNiyxNV1lvTlZBo=" crossorigin="anonymous"></script>
      <script>const map=L.map('map',{zoomControl:false,scrollWheelZoom:false}).setView([12.9716,77.5946],12);
      L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png',{maxZoom:19,attribution:'&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'}).addTo(map);
      L.control.zoom({position:'bottomright'}).addTo(map);
      function pin(color,label){return L.divIcon({className:'',html:'<div class="pin" style="background:'+color+'">'+label+'</div>',iconSize:[30,30],iconAnchor:[15,15]})}
      $routeJs
      L.control.attribution({prefix:'Leaflet'}).addTo(map);</script></body></html>"""
}

@Composable
private fun ScreenScroll(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp), content = content)
}

@Composable
private fun SurfaceCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier.fillMaxWidth(), shape = RoundedCornerShape(26.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
        Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

@Composable
private fun PrimaryButton(label: String, onClick: () -> Unit, enabled: Boolean = true, destructive: Boolean = false) {
    Button(onClick, modifier = Modifier.fillMaxWidth().height(56.dp), enabled = enabled, shape = RoundedCornerShape(19.dp), colors = ButtonDefaults.buttonColors(containerColor = if (destructive) Color(0xFFC43E3E) else Blue), elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)) { Text(label, fontWeight = FontWeight.Bold, letterSpacing = .4.sp) }
}

@Composable
private fun SecondaryButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(onClick, modifier = modifier.height(52.dp), shape = RoundedCornerShape(15.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFDCE3E9)), colors = ButtonDefaults.outlinedButtonColors(contentColor = Ink)) { Text(label, fontWeight = FontWeight.SemiBold) }
}

@Composable
private fun StatusPill(text: String, color: Color) {
    Surface(color = color.copy(alpha = .10f), shape = RoundedCornerShape(99.dp)) { Text(text, color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = .5.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) }
}

@Composable
private fun Avatar(size: Int) {
    Box(Modifier.size(size.dp).clip(CircleShape).background(Color(0xFFE7EDF4)), contentAlignment = Alignment.Center) { Icon(Icons.Default.AccountCircle, null, tint = Color(0xFF71839A), modifier = Modifier.size((size * .68f).dp)) }
}

@Composable
private fun DutyRing(duty: Boolean) {
    Box(Modifier.size(66.dp).border(1.dp, if (duty) Color(0xFFA9DBC5) else Line, CircleShape), contentAlignment = Alignment.Center) {
        Box(Modifier.size(48.dp).background(if (duty) Color(0xFFE5F5EE) else CanvasColor, CircleShape), contentAlignment = Alignment.Center) { Icon(Icons.Default.DirectionsCar, null, tint = if (duty) Green else Muted, modifier = Modifier.size(24.dp)) }
    }
}

@Composable
private fun MetricCard(title: String, amount: String, caption: String, modifier: Modifier = Modifier) {
    SurfaceCard(modifier) { Text(title, color = Muted, fontSize = 12.sp); Text(amount, color = Ink, fontSize = 23.sp, fontWeight = FontWeight.Bold); Text(caption, color = Muted, fontSize = 11.sp) }
}

@Composable
private fun PageHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) { Text(title, color = Ink, fontSize = 27.sp, fontWeight = FontWeight.Bold); Text(subtitle, color = Muted, fontSize = 14.sp) }
}

@Composable
private fun SectionHeading(title: String, trailing: String) {
    Row(verticalAlignment = Alignment.CenterVertically) { Text(title, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)); Text(trailing, color = Blue, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
}

@Composable
private fun LocationPair(pickup: String, drop: String) {
    Row(verticalAlignment = Alignment.Top) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 4.dp)) {
            Box(Modifier.size(10.dp).background(Blue, CircleShape))
            Box(Modifier.width(1.dp).height(34.dp).background(Line))
            Box(Modifier.size(10.dp).background(Green, CircleShape))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) { Text("PICKUP", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold); Text(pickup, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Medium); Spacer(Modifier.height(14.dp)); Text("DROP", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold); Text(drop, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Medium) }
    }
}

@Composable
private fun LocationDotLine(address: String) {
    Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.LocationOn, null, tint = Blue, modifier = Modifier.size(21.dp)); Spacer(Modifier.width(8.dp)); Column { Text("DESTINATION", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold); Text(address, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold) } }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) { Text(label, color = Muted, fontSize = 13.sp, modifier = Modifier.weight(1f)); Text(value, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.End) }
}

@Composable
private fun DividerLine() { HorizontalDivider(color = Line, modifier = Modifier.padding(vertical = 3.dp)) }

@Composable
private fun PreviewNotice() {
    Surface(color = Color(0xFFEAF2FF), shape = RoundedCornerShape(12.dp)) { Row(Modifier.padding(horizontal = 11.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) { Box(Modifier.size(7.dp).background(Blue, CircleShape)); Spacer(Modifier.width(8.dp)); Text("DESIGN PREVIEW · SAMPLE DATA · NOT LIVE", color = Blue, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = .35.sp) } }
}

@Composable
private fun SuccessMark(title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) { Box(Modifier.size(44.dp).background(Color(0xFFE5F5EE), CircleShape), contentAlignment = Alignment.Center) { Icon(Icons.Default.Check, null, tint = Green) }; Spacer(Modifier.width(12.dp)); Text(title, color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold) }
}

@Composable
private fun SettingLine(title: String, action: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = action).padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) { Text(title, color = Ink, fontSize = 14.sp, modifier = Modifier.weight(1f)); Icon(Icons.Default.ChevronRight, null, tint = Muted) }
}

@Composable
private fun NotificationCard(title: String, message: String, time: String, unread: Boolean) {
    SurfaceCard {
        Row(verticalAlignment = Alignment.Top) {
            Box(Modifier.padding(top = 4.dp).size(9.dp).background(if (unread) Blue else Color(0xFFD6DCE1), CircleShape))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) { Text(title, color = Ink, fontWeight = FontWeight.SemiBold); Text(message, color = Muted, fontSize = 13.sp, lineHeight = 18.sp); Text(time, color = Muted, fontSize = 11.sp) }
        }
    }
}

@Composable
private fun BrandMark() {
    Row(verticalAlignment = Alignment.CenterVertically) { Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(Blue), contentAlignment = Alignment.Center) { Text("G", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold) }; Spacer(Modifier.width(10.dp)); Text("glide", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold) }
}

@Composable
private fun TopAppBarLite(title: String, onBack: () -> Unit, action: (() -> Unit)?) {
    Surface(color = CanvasColor) {
        Row(Modifier.fillMaxWidth().height(58.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = Ink) }
            Text(title, color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            if (action != null) IconButton(onClick = action) { Icon(Icons.Default.Close, "Close", tint = Muted) }
        }
    }
}

@Composable
private fun ConfirmDialog(title: String, text: String, confirm: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss, title = { Text(title, color = Ink) }, text = { Text(text, color = Muted) }, confirmButton = { TextButton(onClick = onConfirm) { Text(confirm, color = Blue, fontWeight = FontWeight.Bold) } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Muted) } }, containerColor = Color.White)
}

private fun flowTitle(page: Page): String = when (page) {
    Page.Login -> "Driver login"; Page.Otp -> "Verification code"; Page.Face -> "Identity check"; Page.Booking -> "Trip request"; Page.TripDetails -> "Trip details"; Page.Navigate -> "Pickup navigation"; Page.Arrived -> "Pickup arrival"; Page.Boarding -> "Employee boarding"; Page.ActiveTrip -> "Active trip"; Page.DropOff -> "Employee drop-off"; Page.EndTrip -> "Complete trip"; Page.Summary -> "Trip summary"; Page.Notifications -> "Notifications"; Page.Safety -> "Safety center"; Page.Main -> "Glide Driver"
}

private fun previousPage(page: Page): Page = when (page) {
    Page.Otp -> Page.Login; Page.Face -> Page.Otp; Page.TripDetails -> Page.Booking; Page.Navigate -> Page.TripDetails; Page.Arrived -> Page.Navigate; Page.Boarding -> Page.Arrived; Page.ActiveTrip -> Page.Boarding; Page.DropOff -> Page.ActiveTrip; Page.EndTrip -> Page.DropOff; Page.Summary -> Page.EndTrip; else -> Page.Main
}

@Composable
private fun tabIcon(tab: Tab) = when (tab) {
    Tab.Home -> Icons.Default.Home; Tab.Trips -> Icons.Default.DirectionsCar; Tab.Schedule -> Icons.Default.CalendarMonth; Tab.Earnings -> Icons.Default.Payments; Tab.Profile -> Icons.Default.AccountCircle
}
