package com.buyzz.app.components

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.buyzz.app.data.Address
import com.buyzz.app.data.AddressLookup
import com.buyzz.app.data.PinArea
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import java.io.File

private val Brand = Color(0xFF1A73E8)
private val Ink = Color(0xFF111111)
private val Soft = Color(0xFF777777)

@SuppressLint("MissingPermission")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddressFlowDialog(onDismiss: () -> Unit, onSaved: (Address) -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()

    remember {
        val base = File(ctx.cacheDir, "osmdroid")
        Configuration.getInstance().apply {
            userAgentValue = ctx.packageName
            osmdroidBasePath = base
            osmdroidTileCache = File(base, "tiles")
        }
        true
    }

    var step by remember { mutableIntStateOf(0) }
    var pin by remember { mutableStateOf("") }
    var areas by remember { mutableStateOf<List<PinArea>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var lat by remember { mutableDoubleStateOf(20.5937) }
    var lng by remember { mutableDoubleStateOf(78.9629) }
    var area by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var state by remember { mutableStateOf("") }
    var pincode by remember { mutableStateOf("") }
    var label by remember { mutableStateOf("Home") }
    var name by remember { mutableStateOf(FirebaseAuth.getInstance().currentUser?.displayName ?: "") }
    var phone by remember { mutableStateOf("") }
    var house by remember { mutableStateOf("") }
    var landmark by remember { mutableStateOf("") }

    fun useMyLocation() {
        loading = true
        error = ""
        scope.launch {
            try {
                val loc = LocationServices.getFusedLocationProviderClient(ctx)
                    .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null).await()
                if (loc != null) {
                    lat = loc.latitude
                    lng = loc.longitude
                    val p = AddressLookup.reverse(lat, lng)
                    if (p != null) {
                        area = p.line
                        city = p.city
                        state = p.state
                        pincode = p.pincode
                    }
                    step = 2
                } else {
                    error = "Couldn't get your location. Enter your pincode instead."
                }
            } catch (e: Exception) {
                android.util.Log.w("Buyzz", e)
                error = "Couldn't get your location. Enter your pincode instead."
            }
            loading = false
        }
    }

    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { r ->
        if (r.values.any { it }) useMyLocation() else error = "Location permission denied. Enter your pincode instead."
    }

    LaunchedEffect(lat, lng, step) {
        if (step == 2) {
            delay(700)
            val p = AddressLookup.reverse(lat, lng)
            if (p != null) {
                if (p.line.isNotBlank()) area = p.line
                if (p.city.isNotBlank()) city = p.city
                if (p.state.isNotBlank()) state = p.state
                if (p.pincode.isNotBlank()) pincode = p.pincode
            }
        }
    }

    Dialog(
        onDismissRequest = { if (step > 0) { step -= 1; error = "" } else onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Color.White) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { if (step > 0) { step -= 1; error = "" } else onDismiss() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                    Text(
                        listOf("Delivery area", "Pick your locality", "Pin your spot", "Final details")[step],
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Ink
                    )
                    Spacer(Modifier.weight(1f))
                    Text("${step + 1}/4", fontSize = 13.sp, color = Soft, modifier = Modifier.padding(end = 12.dp))
                }
                LinearProgressIndicator(
                    progress = { (step + 1) / 4f },
                    modifier = Modifier.fillMaxWidth().height(4.dp),
                    color = Brand,
                    trackColor = Color(0xFFD6E6FC)
                )

                when (step) {
                    0 -> Column(Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState())) {
                        Text("Where should we deliver?", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                        Spacer(Modifier.height(6.dp))
                        Text("Enter your pincode and we'll find your area.", fontSize = 14.sp, color = Soft)
                        Spacer(Modifier.height(24.dp))
                        OutlinedTextField(
                            value = pin,
                            onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) { pin = it; error = "" } },
                            label = { Text("6-digit pincode") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = {
                                loading = true
                                error = ""
                                scope.launch {
                                    val r = AddressLookup.pincode(pin)
                                    loading = false
                                    if (r.isEmpty()) {
                                        error = "We couldn't find this pincode. Check it and try again."
                                    } else {
                                        areas = r
                                        pincode = pin
                                        city = r[0].district
                                        state = r[0].state
                                        step = 1
                                    }
                                }
                            },
                            enabled = pin.length == 6 && !loading,
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Brand, contentColor = Color.White)
                        ) {
                            Text(if (loading) "Searching..." else "Find my area", fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(20.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            HorizontalDivider(Modifier.weight(1f))
                            Text("  or  ", fontSize = 12.sp, color = Soft)
                            HorizontalDivider(Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(20.dp))
                        OutlinedButton(
                            onClick = {
                                val granted = ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                                        ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                if (granted) useMyLocation()
                                else permLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                            },
                            enabled = !loading,
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.5.dp, Brand)
                        ) {
                            Icon(Icons.Filled.MyLocation, contentDescription = null, tint = Brand, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Use my current location", color = Brand, fontWeight = FontWeight.Bold)
                        }
                        if (error.isNotBlank()) {
                            Spacer(Modifier.height(12.dp))
                            Text(error, color = Color(0xFFD32F2F), fontSize = 13.sp)
                        }
                    }

                    1 -> Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp)) {
                        Text("Pincode $pin", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                        Text("Select your locality", fontSize = 14.sp, color = Soft)
                        Spacer(Modifier.height(14.dp))
                        if (error.isNotBlank()) {
                            Text(error, color = Color(0xFFD32F2F), fontSize = 13.sp)
                            Spacer(Modifier.height(8.dp))
                        }
                        if (loading) {
                            LinearProgressIndicator(Modifier.fillMaxWidth(), color = Brand)
                            Spacer(Modifier.height(8.dp))
                        }
                        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                            areas.forEach { a ->
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 5.dp)
                                        .border(1.dp, Color(0xFFEEEEEE), RoundedCornerShape(14.dp))
                                        .clickable(enabled = !loading) {
                                            loading = true
                                            error = ""
                                            scope.launch {
                                                val g = AddressLookup.geocode(a, pin)
                                                loading = false
                                                if (g == null) {
                                                    error = "Couldn't locate ${a.name}. Try another locality."
                                                } else {
                                                    lat = g.first
                                                    lng = g.second
                                                    area = a.name
                                                    city = a.district
                                                    state = a.state
                                                    pincode = pin
                                                    step = 2
                                                }
                                            }
                                        }
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = Brand)
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(a.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Ink)
                                        Text("${a.district}, ${a.state}", fontSize = 12.sp, color = Soft)
                                    }
                                }
                            }
                        }
                    }

                    2 -> Box(Modifier.fillMaxSize()) {
                        val map = remember {
                            MapView(ctx).apply {
                                setTileSource(TileSourceFactory.MAPNIK)
                                setMultiTouchControls(true)
                                controller.setZoom(17.0)
                                controller.setCenter(GeoPoint(lat, lng))
                                addMapListener(object : MapListener {
                                    override fun onScroll(event: ScrollEvent?): Boolean {
                                        val c = mapCenter
                                        lat = c.latitude
                                        lng = c.longitude
                                        return true
                                    }

                                    override fun onZoom(event: ZoomEvent?): Boolean = false
                                })
                            }
                        }
                        DisposableEffect(Unit) {
                            map.onResume()
                            onDispose {
                                map.onPause()
                                map.onDetach()
                            }
                        }
                        AndroidView(factory = { map }, modifier = Modifier.fillMaxSize())
                        Icon(
                            Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = Brand,
                            modifier = Modifier.align(Alignment.Center).size(46.dp).offset(y = (-23).dp)
                        )
                        Surface(
                            modifier = Modifier.align(Alignment.TopCenter).padding(16.dp),
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xE6000000)
                        ) {
                            Text(
                                "Drag the map to place the pin on your door",
                                color = Color.White,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                        Surface(
                            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
                            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                            color = Color.White,
                            shadowElevation = 12.dp
                        ) {
                            Column(Modifier.padding(20.dp)) {
                                Text(
                                    if (area.isBlank()) "Locating..." else area,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Ink,
                                    maxLines = 2
                                )
                                Text(
                                    listOf(city, state, pincode).filter { it.isNotBlank() }.joinToString(", "),
                                    fontSize = 13.sp,
                                    color = Soft
                                )
                                Spacer(Modifier.height(14.dp))
                                Button(
                                    onClick = { step = 3 },
                                    modifier = Modifier.fillMaxWidth().height(52.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Brand, contentColor = Color.White)
                                ) {
                                    Text("Confirm location", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    else -> Column(
                        Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp).verticalScroll(rememberScrollState())
                    ) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFEAF2FE), RoundedCornerShape(14.dp))
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.LocationOn, contentDescription = null, tint = Brand)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                listOf(area, city, pincode).filter { it.isNotBlank() }.joinToString(", "),
                                fontSize = 13.sp,
                                color = Ink,
                                maxLines = 2
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        OutlinedTextField(
                            value = house,
                            onValueChange = { if (it.length <= 60) house = it },
                            label = { Text("House / flat / floor") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = area,
                            onValueChange = { if (it.length <= 80) area = it },
                            label = { Text("Area / street") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = landmark,
                            onValueChange = { if (it.length <= 60) landmark = it },
                            label = { Text("Landmark (optional)") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = name,
                            onValueChange = { if (it.length <= 40) name = it },
                            label = { Text("Receiver name") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { if (it.length <= 10 && it.all { c -> c.isDigit() }) phone = it },
                            label = { Text("Receiver mobile") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(14.dp))
                        Text("Save as", fontSize = 13.sp, color = Soft)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Home", "Work", "Other").forEach {
                                FilterChip(selected = label == it, onClick = { label = it }, label = { Text(it) })
                            }
                        }
                        if (error.isNotBlank()) {
                            Spacer(Modifier.height(10.dp))
                            Text(error, color = Color(0xFFD32F2F), fontSize = 13.sp)
                        }
                        Spacer(Modifier.height(20.dp))
                        Button(
                            onClick = {
                                when {
                                    house.isBlank() -> error = "Enter your house or flat number"
                                    name.isBlank() -> error = "Enter the receiver name"
                                    phone.length != 10 -> error = "Enter a 10-digit mobile number"
                                    else -> {
                                        error = ""
                                        onSaved(
                                            Address(
                                                label = label,
                                                fullName = name.trim(),
                                                phone = phone,
                                                line1 = listOf(house.trim(), area.trim()).filter { it.isNotBlank() }.joinToString(", "),
                                                line2 = landmark.trim(),
                                                city = city,
                                                state = state,
                                                pincode = pincode,
                                                lat = lat,
                                                lng = lng
                                            )
                                        )
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Brand, contentColor = Color.White)
                        ) {
                            Text("Save address", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}