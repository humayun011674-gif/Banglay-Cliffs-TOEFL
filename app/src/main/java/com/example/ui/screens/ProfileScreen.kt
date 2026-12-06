package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.UserProfile
import com.example.ui.components.AuthorFooterCard
import com.example.ui.theme.LocalStudyBlockPalette

@Composable
fun ProfileScreen(
    userEmail: String?,
    userDisplayName: String?,
    profile: UserProfile?,
    customPhotoPath: String?,
    photoVersion: Long,
    onSaveProfile: (UserProfile) -> Unit,
    onUpdateAuthorPhoto: (Uri) -> Unit,
    onResetAuthorPhoto: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalStudyBlockPalette.current

    var examTarget by remember { mutableStateOf(profile?.examTarget ?: "51st BCS Preliminary") }
    var daysLeftText by remember { mutableStateOf((profile?.daysLeft ?: 90).toString()) }
    var levelAndSubject by remember { mutableStateOf(profile?.levelAndSubject ?: "Honours Graduate, University of Dhaka") }
    var campus by remember { mutableStateOf(profile?.campus ?: "Curzon Hall, Amtala, Central Library, DU") }
    var homeDistrict by remember { mutableStateOf(profile?.homeDistrict ?: "Dhaka") }
    var strengths by remember { mutableStateOf(profile?.strengths ?: "Analytical reasoning, causal timelines") }
    var hobbies by remember { mutableStateOf(profile?.hobbies ?: "Cricket, Bengali literature") }
    var avoidAnchors by remember { mutableStateOf(profile?.avoidAnchors ?: "None") }

    LaunchedEffect(profile?.updatedAt, profile?.userId) {
        if (profile != null) {
            examTarget = profile.examTarget
            daysLeftText = profile.daysLeft.toString()
            levelAndSubject = profile.levelAndSubject
            campus = profile.campus
            homeDistrict = profile.homeDistrict
            strengths = profile.strengths
            hobbies = profile.hobbies
            avoidAnchors = profile.avoidAnchors
        }
    }

    val authorPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onUpdateAuthorPhoto(uri)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("profile_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "profile_header") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "LEARNER ANCHOR PROFILE & ACCOUNT",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "Personalize Neural Web Anchors",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "AI stories, analogies, and spaced revision schedules automatically adapt to these familiar anchors.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Signed-in Google Account Card
        item(key = "account_card") {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, palette.hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = userDisplayName?.takeIf { it.isNotBlank() } ?: "Google Account",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = userEmail ?: "Synced via Google Sign-In",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier.testTag("sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Logout,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sign Out")
                    }
                }
            }
        }

        // Author Portrait Customization Card
        item(key = "author_portrait_control") {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.storyBg,
                border = BorderStroke(1.dp, palette.hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Author Footer Portrait (All Pages)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.storyBar
                    )
                    Text(
                        text = "HUMAYUN KABIR | UNIVERSITY OF DHAKA | 01924943474 appears at the end of every page. Tap below if you want to select your gallery photo directly.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                authorPhotoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("update_author_photo_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PhotoCamera,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Update Author Photo")
                        }
                        if (customPhotoPath != null) {
                            OutlinedButton(
                                onClick = onResetAuthorPhoto,
                                modifier = Modifier.testTag("reset_author_photo_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.RestartAlt,
                                    contentDescription = "Restore default portrait",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Learner Anchor Profile Fields
        item(key = "anchor_fields") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, palette.hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = examTarget,
                        onValueChange = { examTarget = it },
                        label = { Text("Exam Target (e.g., 51st BCS Preliminary / BB-AD)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = daysLeftText,
                        onValueChange = { daysLeftText = it.filter { ch -> ch.isDigit() }.take(3) },
                        label = { Text("Days Left Until Exam (1–730)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = levelAndSubject,
                        onValueChange = { levelAndSubject = it },
                        label = { Text("Academic Background & Subject") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = campus,
                        onValueChange = { campus = it },
                        label = { Text("Familiar Campus / Landmarks") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = homeDistrict,
                        onValueChange = { homeDistrict = it },
                        label = { Text("Home District") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = strengths,
                        onValueChange = { strengths = it },
                        label = { Text("Learning Strengths") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = hobbies,
                        onValueChange = { hobbies = it },
                        label = { Text("Hobbies & Familiar Analogies") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = avoidAnchors,
                        onValueChange = { avoidAnchors = it },
                        label = { Text("Avoid Anchors (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {
                            val parsedDays = daysLeftText.toIntOrNull()?.coerceIn(1, 730) ?: 90
                            val updated = (profile ?: UserProfile()).copy(
                                examTarget = examTarget.trim().ifEmpty { "51st BCS Preliminary" },
                                daysLeft = parsedDays,
                                levelAndSubject = levelAndSubject.trim(),
                                campus = campus.trim(),
                                homeDistrict = homeDistrict.trim(),
                                strengths = strengths.trim(),
                                hobbies = hobbies.trim(),
                                avoidAnchors = avoidAnchors.trim()
                            )
                            onSaveProfile(updated)
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("save_profile_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Save,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Save Anchor Profile", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Mandatory Author Footer on ProfileScreen
        item(key = "author_footer") {
            AuthorFooterCard(
                customPhotoPath = customPhotoPath,
                photoVersion = photoVersion
            )
        }
    }
}
