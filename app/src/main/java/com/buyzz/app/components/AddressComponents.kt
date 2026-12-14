package com.buyzz.app.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buyzz.app.data.Address
import com.buyzz.app.data.UserDataStore

private val Orange = Color(0xFFFF4D2E)

@Composable
fun AddressRow(
    address: Address,
    selected: Boolean,
    onClick: () -> Unit,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = null,
            colors = RadioButtonDefaults.colors(selectedColor = Orange)
        )
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(address.label, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111111))
            val who = listOf(address.fullName, address.phone).filter { it.isNotBlank() }.joinToString(" · ")
            if (who.isNotBlank()) Text(who, fontSize = 12.sp, color = Color(0xFF777777))
            Text(
                address.full(),
                fontSize = 12.sp,
                color = Color(0xFF555555),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (onEdit != null) {
            IconButton(onClick = onEdit) {
                Icon(Icons.Filled.Edit, contentDescription = null, tint = Color(0xFF777777))
            }
        }
        if (onDelete != null) {
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = null, tint = Color(0xFFD32F2F))
            }
        }
    }
}

@Composable
private fun AddressField(
    label: String,
    value: String,
    max: Int,
    onChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = { if (it.length <= max) onChange(it) },
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun AddressEditorDialog(
    initial: Address?,
    onDismiss: () -> Unit,
    onSave: (Address) -> Unit
) {
    var label by remember { mutableStateOf(initial?.label ?: "Home") }
    var fullName by remember { mutableStateOf(initial?.fullName ?: "") }
    var phone by remember { mutableStateOf(initial?.phone ?: "") }
    var line1 by remember { mutableStateOf(initial?.line1 ?: "") }
    var line2 by remember { mutableStateOf(initial?.line2 ?: "") }
    var city by remember { mutableStateOf(initial?.city ?: "") }
    var state by remember { mutableStateOf(initial?.state ?: "") }
    var pincode by remember { mutableStateOf(initial?.pincode ?: "") }
    var error by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "New address" else "Edit address") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Home", "Work", "Other").forEach {
                        FilterChip(selected = label == it, onClick = { label = it }, label = { Text(it) })
                    }
                }
                AddressField("Full name", fullName, 40, { fullName = it })
                AddressField("Mobile", phone, 10, { phone = it.filter { c -> c.isDigit() } }, KeyboardType.Phone)
                AddressField("House, street, area", line1, 80, { line1 = it })
                AddressField("Landmark (optional)", line2, 60, { line2 = it })
                AddressField("City", city, 40, { city = it })
                AddressField("State", state, 40, { state = it })
                AddressField("Pincode", pincode, 6, { pincode = it.filter { c -> c.isDigit() } }, KeyboardType.Number)
                if (error.isNotBlank()) Text(error, color = Color(0xFFD32F2F), fontSize = 12.sp)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                when {
                    line1.isBlank() -> error = "Enter house, street and area"
                    city.isBlank() -> error = "Enter city"
                    pincode.length != 6 -> error = "Enter a 6-digit pincode"
                    else -> onSave(
                        (initial ?: Address()).copy(
                            label = label,
                            fullName = fullName.trim(),
                            phone = phone,
                            line1 = line1.trim(),
                            line2 = line2.trim(),
                            city = city.trim(),
                            state = state.trim(),
                            pincode = pincode
                        )
                    )
                }
            }) { Text("Save", color = Orange, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = Color(0xFF555555)) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddressBar(
    modifier: Modifier = Modifier,
    textColor: Color = Color(0xFF111111)
) {
    var showSheet by remember { mutableStateOf(false) }
    var showEditor by remember { mutableStateOf(false) }
    val selected = UserDataStore.selectedAddress()

    Row(
        modifier = modifier
            .clickable { showSheet = true }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = textColor, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(
            text = if (selected != null) "${selected.label} · ${selected.summary()}" else "Add delivery address",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
        Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = textColor, modifier = Modifier.size(16.dp))
    }

    if (showSheet) {
        ModalBottomSheet(onDismissRequest = { showSheet = false }, containerColor = Color.White) {
            Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
                Text("Choose delivery address", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111111))
                Spacer(Modifier.size(8.dp))
                if (UserDataStore.addresses.isEmpty()) {
                    Text("No saved addresses yet", fontSize = 13.sp, color = Color(0xFF777777))
                }
                Column(Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState())) {
                    UserDataStore.addresses.forEach { a ->
                        AddressRow(
                            address = a,
                            selected = a.id == selected?.id,
                            onClick = {
                                UserDataStore.selectAddress(a.id)
                                showSheet = false
                            }
                        )
                    }
                }
                Spacer(Modifier.size(12.dp))
                Button(
                    onClick = { showEditor = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Orange, contentColor = Color.White)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add new address")
                }
            }
        }
    }

    if (showEditor) {
        AddressFlowDialog(
            onDismiss = { showEditor = false },
            onSaved = {
                UserDataStore.saveAddress(it)
                UserDataStore.selectAddress(it.id)
                showEditor = false
                showSheet = false
            }
        )
    }
}