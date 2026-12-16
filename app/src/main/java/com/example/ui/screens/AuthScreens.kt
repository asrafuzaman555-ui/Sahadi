package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.auth.AuthStep
import com.example.auth.CountryCatalog
import com.example.auth.CountryCode
import com.example.data.VerveSampleData
import com.example.i18n.LocalMakeChatStrings
import com.example.ui.components.ContactAvatar
import com.example.ui.components.MakeChatBrandLockup
import com.example.ui.components.MakeChatLogoMark
import com.example.ui.components.MakeChatLogoVariant
import com.example.ui.components.ServiceConfigBadge
import com.example.ui.theme.MakeChatDarkBackground
import com.example.ui.theme.MakeChatDarkGreen
import com.example.ui.theme.MakeChatPrimaryGreen
import com.example.viewmodel.VerveUiState

@Composable
fun MakeChatAuthFlow(
    uiState: VerveUiState,
    onNavigateStep: (AuthStep) -> Unit,
    onSelectCountry: (CountryCode) -> Unit,
    onPhoneInputChange: (String) -> Unit,
    onRequestOtp: () -> Unit,
    onOtpChange: (String) -> Unit,
    onResendOtp: () -> Unit,
    onSubmitOtp: () -> Unit,
    onEnterLocalWorkspace: () -> Unit,
    onCompleteProfile: (displayName: String, about: String, photoUri: String?) -> Unit,
    onSelectLanguage: (String) -> Unit
) {
    AnimatedContent(
        targetState = uiState.authStep,
        label = "authStepTransition"
    ) { step ->
        when (step) {
            AuthStep.SPLASH -> SplashScreen()
            AuthStep.WELCOME -> WelcomeScreen(
                currentLanguage = uiState.userSettings.language,
                onSelectLanguage = onSelectLanguage,
                onContinueWithPhone = { onNavigateStep(AuthStep.PHONE_INPUT) },
                onEnterLocalWorkspace = onEnterLocalWorkspace
            )
            AuthStep.PHONE_INPUT -> {
                BackHandler { onNavigateStep(AuthStep.WELCOME) }
                PhoneLoginScreen(
                    uiState = uiState,
                    onBack = { onNavigateStep(AuthStep.WELCOME) },
                    onSelectCountry = onSelectCountry,
                    onPhoneInputChange = onPhoneInputChange,
                    onRequestOtp = onRequestOtp,
                    onEnterLocalWorkspace = onEnterLocalWorkspace
                )
            }
            AuthStep.OTP_VERIFY -> {
                BackHandler { onNavigateStep(AuthStep.PHONE_INPUT) }
                OtpVerificationScreen(
                    uiState = uiState,
                    onBack = { onNavigateStep(AuthStep.PHONE_INPUT) },
                    onOtpChange = onOtpChange,
                    onResendOtp = onResendOtp,
                    onSubmitOtp = onSubmitOtp,
                    onEnterLocalWorkspace = onEnterLocalWorkspace
                )
            }
            AuthStep.PROFILE_SETUP -> ProfileSetupScreen(
                initialName = uiState.userSettings.displayName,
                initialAbout = uiState.userSettings.about,
                initialPhotoUri = uiState.userSettings.profilePhotoUri,
                phoneDisplay = uiState.formattedE164.ifBlank { uiState.userSettings.phone },
                onComplete = onCompleteProfile
            )
            AuthStep.AUTHENTICATED_LOCAL -> Unit
        }
    }
}

@Composable
private fun SplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(MakeChatDarkBackground, Color(0xFF0A3D28))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            MakeChatLogoMark(size = 86.dp)
            MakeChatBrandLockup(
                variant = MakeChatLogoVariant.DARK_BACKGROUND,
                showTagline = true,
                iconSize = 48.dp
            )
            Text(
                text = "মেকচ্যাট",
                style = MaterialTheme.typography.titleMedium,
                color = MakeChatPrimaryGreen
            )
        }
    }
}

@Composable
private fun WelcomeScreen(
    currentLanguage: String,
    onSelectLanguage: (String) -> Unit,
    onContinueWithPhone: () -> Unit,
    onEnterLocalWorkspace: () -> Unit
) {
    val strings = LocalMakeChatStrings.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Language switcher row at top
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Language,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    listOf("English", "বাংলা (Bengali)").forEach { lang ->
                        val selected = currentLanguage == lang || (lang.startsWith("বাংলা") && strings.isBengali)
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectLanguage(lang) },
                            label = { Text(if (lang == "English") "English" else "বাংলা") },
                            modifier = Modifier
                                .padding(start = 6.dp)
                                .testTag("welcome_lang_${if (lang == "English") "en" else "bn"}")
                        )
                    }
                }

                // Hero Brand Identity
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(vertical = 20.dp)
                ) {
                    MakeChatLogoMark(size = 88.dp)
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = strings.welcomeTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${strings.tagline}  •  মেকচ্যাট",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = strings.welcomeSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                // Honest integration notice card
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = strings.offlineNoticeTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            ServiceConfigBadge(
                                isConfigured = false,
                                notConfiguredLabel = "Cloud NOT CONFIGURED"
                            )
                        }
                        Text(
                            text = strings.offlineNoticeBody,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Primary & Secondary CTAs
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onContinueWithPhone,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("welcome_phone_button")
                    ) {
                        Icon(Icons.Filled.PhoneAndroid, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.continueWithPhone, style = MaterialTheme.typography.titleSmall)
                    }

                    OutlinedButton(
                        onClick = onEnterLocalWorkspace,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("enter_local_workspace_button")
                    ) {
                        Text(strings.enterLocalWorkspace, style = MaterialTheme.typography.titleSmall)
                    }

                    Text(
                        text = "By continuing you agree to MakeChat's Terms of Service & Privacy Policy.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun PhoneLoginScreen(
    uiState: VerveUiState,
    onBack: () -> Unit,
    onSelectCountry: (CountryCode) -> Unit,
    onPhoneInputChange: (String) -> Unit,
    onRequestOtp: () -> Unit,
    onEnterLocalWorkspace: () -> Unit
) {
    val strings = LocalMakeChatStrings.current
    var showCountrySheet by remember { mutableStateOf(false) }
    val e164Preview = CountryCatalog.formatToE164(uiState.selectedCountry, uiState.phoneInput)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 4.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("phone_login_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Text(strings.phoneLoginTitle, style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = strings.phoneLoginSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Firebase Auth explicit configuration status banner
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            Icons.Filled.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Firebase Phone Auth: NOT CONFIGURED",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Firebase setup was declined, so real SMS OTP codes cannot be sent or verified. You can preview validation below or launch the Local Offline Workspace.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }

                // Country Picker Button (Bangladesh +880 default)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { showCountrySheet = true }
                        .testTag("country_selector_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(uiState.selectedCountry.flagEmoji, fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.selectCountry,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${uiState.selectedCountry.name} (${uiState.selectedCountry.dialCode})",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = "Choose country")
                    }
                }

                // Phone Number Field
                OutlinedTextField(
                    value = uiState.phoneInput,
                    onValueChange = onPhoneInputChange,
                    label = { Text("Phone number") },
                    placeholder = { Text(uiState.selectedCountry.exampleLocal) },
                    prefix = {
                        Text(
                            "${uiState.selectedCountry.dialCode}  ",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    isError = uiState.authErrorMessage != null,
                    supportingText = {
                        if (uiState.authErrorMessage != null) {
                            Text(uiState.authErrorMessage, color = MaterialTheme.colorScheme.error)
                        } else if (uiState.phoneInput.isNotBlank()) {
                            Text("E.164 format: $e164Preview")
                        } else {
                            Text("Example for ${uiState.selectedCountry.name}: ${uiState.selectedCountry.dialCode} ${uiState.selectedCountry.exampleLocal}")
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("phone_number_input")
                )

                Button(
                    onClick = onRequestOtp,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("send_otp_button")
                ) {
                    Icon(Icons.Filled.Sms, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.sendOtpButton, style = MaterialTheme.typography.titleSmall)
                }

                OutlinedButton(
                    onClick = onEnterLocalWorkspace,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("phone_enter_local_button")
                ) {
                    Text(strings.enterLocalWorkspace)
                }
            }
        }
    }

    if (showCountrySheet) {
        CountrySelectorSheet(
            selected = uiState.selectedCountry,
            onSelect = { country ->
                onSelectCountry(country)
                showCountrySheet = false
            },
            onDismiss = { showCountrySheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CountrySelectorSheet(
    selected: CountryCode,
    onSelect: (CountryCode) -> Unit,
    onDismiss: () -> Unit
) {
    var search by remember { mutableStateOf("") }
    val filtered = remember(search) {
        val q = search.trim()
        if (q.isEmpty()) {
            CountryCatalog.allCountries
        } else {
            CountryCatalog.allCountries.filter {
                it.name.contains(q, ignoreCase = true) ||
                    it.nativeName.contains(q, ignoreCase = true) ||
                    it.dialCode.contains(q) ||
                    it.iso.contains(q, ignoreCase = true)
            }
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Select country", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search country or dial code (+880, US...)") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("country_search_input")
            )
            LazyColumn(
                modifier = Modifier.height(380.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(filtered, key = { it.iso }) { country ->
                    val isSelected = country.iso == selected.iso
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                else Color.Transparent
                            )
                            .clickable { onSelect(country) }
                            .padding(horizontal = 12.dp, vertical = 12.dp)
                            .testTag("country_item_${country.iso}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(country.flagEmoji, fontSize = 22.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(country.name, style = MaterialTheme.typography.titleSmall)
                            if (country.nativeName != country.name) {
                                Text(
                                    country.nativeName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = country.dialCode,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        if (isSelected) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.Filled.Check, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OtpVerificationScreen(
    uiState: VerveUiState,
    onBack: () -> Unit,
    onOtpChange: (String) -> Unit,
    onResendOtp: () -> Unit,
    onSubmitOtp: () -> Unit,
    onEnterLocalWorkspace: () -> Unit
) {
    val strings = LocalMakeChatStrings.current
    val masked = CountryCatalog.maskE164(uiState.formattedE164)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 4.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("otp_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Text(strings.otpTitle, style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp)
                )
                Text(
                    text = "${strings.otpSubtitle}\n${uiState.formattedE164.ifBlank { masked }}",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )

                // Honest NOT CONFIGURED banner
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = uiState.authNoticeMessage
                            ?: "Firebase Phone Auth is NOT CONFIGURED. OTP verification will never succeed with fake or hardcoded codes.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(14.dp)
                    )
                }

                // 6-Digit OTP Input Row
                BasicTextField(
                    value = uiState.otpCode,
                    onValueChange = onOtpChange,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("otp_code_input"),
                    decorationBox = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                        ) {
                            repeat(6) { index ->
                                val char = uiState.otpCode.getOrNull(index)?.toString() ?: ""
                                val isFocused = uiState.otpCode.length == index
                                Box(
                                    modifier = Modifier
                                        .size(width = 46.dp, height = 56.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MaterialTheme.colorScheme.surface)
                                        .border(
                                            width = if (isFocused) 2.dp else 1.dp,
                                            color = if (isFocused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                            shape = RoundedCornerShape(14.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = char,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                )

                if (uiState.authErrorMessage != null) {
                    Text(
                        text = uiState.authErrorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                }

                Button(
                    onClick = onSubmitOtp,
                    enabled = uiState.otpCode.length == 6 && !uiState.isAuthLoading,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("verify_otp_button")
                ) {
                    Text(strings.verifyOtpButton)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onBack) {
                        Text(strings.changeNumber)
                    }
                    TextButton(
                        onClick = onResendOtp,
                        enabled = uiState.resendSecondsRemaining == 0,
                        modifier = Modifier.testTag("resend_otp_button")
                    ) {
                        Text(
                            if (uiState.resendSecondsRemaining > 0) {
                                "${strings.resendIn} ${uiState.resendSecondsRemaining}s"
                            } else {
                                strings.resendOtp
                            }
                        )
                    }
                }

                HorizontalDivider()

                OutlinedButton(
                    onClick = onEnterLocalWorkspace,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("otp_enter_local_button")
                ) {
                    Text(strings.enterLocalWorkspace)
                }
            }
        }
    }
}

@Composable
private fun ProfileSetupScreen(
    initialName: String,
    initialAbout: String,
    initialPhotoUri: String?,
    phoneDisplay: String,
    onComplete: (displayName: String, about: String, photoUri: String?) -> Unit
) {
    val strings = LocalMakeChatStrings.current
    var displayName by remember { mutableStateOf(if (initialName == "MakeChat User") "" else initialName) }
    var about by remember { mutableStateOf(initialAbout) }
    var photoUri by remember { mutableStateOf(initialPhotoUri) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            photoUri = uri.toString()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .imePadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = strings.profileSetupTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = strings.profileSetupSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .testTag("profile_setup_photo")
                ) {
                    ContactAvatar(
                        initials = displayName.trim().ifEmpty { "MC" }.take(2).uppercase(),
                        palette = VerveSampleData.paletteEmerald,
                        size = 96.dp,
                        photoUri = photoUri
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(MakeChatDarkGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CameraAlt,
                            contentDescription = "Choose photo",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                if (phoneDisplay.isNotBlank()) {
                    Text(
                        text = phoneDisplay,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("Display name") },
                    placeholder = { Text("e.g. Tariq Hasan") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_setup_name_input")
                )

                OutlinedTextField(
                    value = about,
                    onValueChange = { about = it },
                    label = { Text("About / Bio") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_setup_about_input")
                )

                Spacer(modifier = Modifier.weight(1f, fill = false))

                Button(
                    onClick = { onComplete(displayName, about, photoUri) },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("profile_setup_finish_button")
                ) {
                    Text(strings.finishSetup, style = MaterialTheme.typography.titleSmall)
                }
            }
        }
    }
}
