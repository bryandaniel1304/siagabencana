package app.siagabencana.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ContactPhone
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sos
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.siagabencana.data.Contact
import app.siagabencana.data.EmergencyNumber
import app.siagabencana.data.emergencyNumbers
import app.siagabencana.ui.components.ClayButton
import app.siagabencana.ui.components.ClayButtonVariant
import app.siagabencana.ui.components.ClayCard
import app.siagabencana.ui.components.ClayIconButton
import app.siagabencana.ui.components.SectionHeader
import app.siagabencana.ui.theme.AlertRed
import app.siagabencana.ui.theme.LocalExtraColors

@Composable
fun EmergencyScreen(
    contacts: List<Contact>,
    onAddContact: (name: String, phone: String) -> Unit,
    onDeleteContact: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalExtraColors.current
    val context = LocalContext.current
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var contactToDelete by remember { mutableStateOf<Contact?>(null) }
    val gridItems = remember { emergencyNumbers.filterNot { it.featured }.chunked(2) }
    val featured = remember { emergencyNumbers.firstOrNull { it.featured } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "header") {
            Column {
                Text(
                    text = "Darurat",
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.onBackground,
                    modifier = Modifier.semantics { heading() },
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Tetap tenang. Hubungi bantuan yang tepat.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
        }
        if (featured != null) {
            item(key = "featured") {
                FeaturedEmergencyCard(item = featured, onCall = { dial(context, featured.number) })
            }
        }
        items(gridItems, key = { row -> "grid_" + row.joinToString("_") { it.number } }) { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                row.forEach { item ->
                    EmergencyTile(
                        item = item,
                        onClick = { dial(context, item.number) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
                if (row.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
        item(key = "contacts_header") {
            SectionHeader(
                title = "Kontak keluarga",
                actionText = "Tambah",
                onAction = { showAddDialog = true },
                modifier = Modifier.padding(top = 8.dp),
            )
        }
        if (contacts.isEmpty()) {
            item(key = "contacts_empty") {
                ClayCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(extras.infoSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContactPhone,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "Belum ada kontak keluarga",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.onSurface,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Tambahkan nomor yang bisa dihubungi saat darurat. Tersimpan di HP ini.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        } else {
            items(contacts, key = { "contact_${it.id}" }) { contact ->
                ContactRow(
                    contact = contact,
                    onCall = { dial(context, contact.phone) },
                    onDelete = { contactToDelete = contact },
                )
            }
        }
        item(key = "share") {
            ClayCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(extras.infoSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "Kabar baik untuk keluarga",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.onSurface,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Kirim pesan bahwa kamu aman lewat SMS, WhatsApp, atau aplikasi lain.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    ClayButton(
                        text = "Bagikan status aman",
                        onClick = { shareSafeStatus(context) },
                        variant = ClayButtonVariant.Ghost,
                        modifier = Modifier.fillMaxWidth(),
                        leading = {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                    )
                }
            }
        }
        item(key = "footer") {
            Text(
                text = "Aplikasi akan membuka aplikasi telepon — tekan tombol telepon untuk menghubungi. Kamu juga bisa menghubungi BPBD atau kantor desa/kelurahan setempat.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
            )
        }
    }

    if (showAddDialog) {
        AddContactDialog(
            onDismiss = { showAddDialog = false },
            onSave = { name, phone ->
                onAddContact(name, phone)
                showAddDialog = false
            },
        )
    }

    val deleting = contactToDelete
    if (deleting != null) {
        AlertDialog(
            onDismissRequest = { contactToDelete = null },
            containerColor = colors.surface,
            titleContentColor = colors.onSurface,
            textContentColor = colors.onSurfaceVariant,
            title = {
                Text(
                    text = "Hapus kontak?",
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            text = {
                Text(
                    text = "Kontak ${deleting.name} (${deleting.phone}) akan dihapus dari daftar.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteContact(deleting.id)
                        contactToDelete = null
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(
                        text = "Hapus",
                        style = MaterialTheme.typography.labelLarge,
                        color = extras.dangerDeep,
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { contactToDelete = null },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(
                        text = "Batal",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.primary,
                    )
                }
            },
        )
    }
}

@Composable
private fun FeaturedEmergencyCard(item: EmergencyNumber, onCall: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalExtraColors.current
    ClayCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 28.dp,
        containerColor = extras.dangerSoft,
        borderColor = extras.danger.copy(alpha = 0.3f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(AlertRed),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp),
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = extras.dangerDeep,
                    )
                    Text(
                        text = item.number,
                        style = MaterialTheme.typography.displayMedium,
                        color = extras.dangerDeep,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = item.description,
                style = MaterialTheme.typography.bodyMedium,
                color = extras.dangerDeep,
            )
            Spacer(Modifier.height(14.dp))
            ClayButton(
                text = "Telepon ${item.number}",
                onClick = onCall,
                variant = ClayButtonVariant.Danger,
                modifier = Modifier.fillMaxWidth(),
                leading = {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                },
            )
        }
    }
}

@Composable
private fun EmergencyTile(
    item: EmergencyNumber,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalExtraColors.current
    ClayCard(
        modifier = modifier,
        onClick = onClick,
        cornerRadius = 22.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(extras.dangerSoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = extras.danger,
                    modifier = Modifier.size(21.dp),
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = item.number,
                style = MaterialTheme.typography.headlineMedium,
                color = colors.onSurface,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall,
                color = colors.onSurface,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = item.description,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ContactRow(
    contact: Contact,
    onCall: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalExtraColors.current
    val initials = contact.name
        .trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "?" }

    ClayCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(extras.infoSoft),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.primary,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = contact.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = contact.phone,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            ClayIconButton(
                icon = Icons.Rounded.Call,
                contentDescription = "Telepon ${contact.name}",
                onClick = onCall,
                containerColor = extras.successSoft,
                tint = extras.successDeep,
                borderColor = extras.success.copy(alpha = 0.4f),
            )
            Spacer(Modifier.width(6.dp))
            ClayIconButton(
                icon = Icons.Rounded.Delete,
                contentDescription = "Hapus kontak ${contact.name}",
                onClick = onDelete,
                containerColor = extras.dangerSoft,
                tint = extras.dangerDeep,
                borderColor = extras.danger.copy(alpha = 0.35f),
            )
        }
    }
}

@Composable
private fun AddContactDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, phone: String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var name by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var nameError by rememberSaveable { mutableStateOf(false) }
    var phoneError by rememberSaveable { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        titleContentColor = colors.onSurface,
        textContentColor = colors.onSurfaceVariant,
        title = {
            Text(
                text = "Tambah kontak keluarga",
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (nameError && it.isNotBlank()) nameError = false
                    },
                    label = { Text("Nama") },
                    singleLine = true,
                    isError = nameError,
                    supportingText = if (nameError) {
                        { Text("Nama wajib diisi") }
                    } else {
                        null
                    },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = {
                        phone = it
                        if (phoneError && it.count { ch -> ch.isDigit() } >= 6) phoneError = false
                    },
                    label = { Text("Nomor telepon") },
                    placeholder = { Text("08xx xxxx xxxx") },
                    singleLine = true,
                    isError = phoneError,
                    supportingText = {
                        Text(
                            if (phoneError) "Nomor minimal 6 digit angka" else "Contoh: 0812 3456 7890",
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val cleanName = name.trim()
                    val digitCount = phone.count { it.isDigit() }
                    nameError = cleanName.isEmpty()
                    phoneError = digitCount < 6
                    if (!nameError && !phoneError) {
                        onSave(cleanName, phone.trim())
                    }
                },
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(
                    text = "Simpan",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.primary,
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(
                    text = "Batal",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurfaceVariant,
                )
            }
        },
    )
}

private fun dial(context: Context, raw: String) {
    val cleaned = raw.filter { it.isDigit() || it == '+' }
    if (cleaned.isBlank()) return
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleaned"))
    runCatching { context.startActivity(intent) }
}

private fun shareSafeStatus(context: Context) {
    val text = "Saya dalam keadaan aman. Tetap tenang dan ikuti arahan petugas ya. Kabari saya juga kalau kamu baik-baik saja."
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    runCatching {
        context.startActivity(Intent.createChooser(intent, "Bagikan status aman"))
    }
}
