package com.example.auth

enum class AuthStep {
    SPLASH,
    WELCOME,
    PHONE_INPUT,
    OTP_VERIFY,
    PROFILE_SETUP,
    AUTHENTICATED_LOCAL
}

enum class ServiceConfigState(val label: String) {
    LOCAL_ACTIVE("Active on Device"),
    NOT_CONFIGURED("NOT CONFIGURED")
}

data class BackendIntegrationItem(
    val title: String,
    val state: ServiceConfigState,
    val detail: String
)

data class CountryCode(
    val iso: String,
    val name: String,
    val nativeName: String,
    val dialCode: String,
    val flagEmoji: String,
    val exampleLocal: String,
    val minDigits: Int = 6,
    val maxDigits: Int = 12
)

object CountryCatalog {
    val bangladesh = CountryCode(
        iso = "BD",
        name = "Bangladesh",
        nativeName = "বাংলাদেশ",
        dialCode = "+880",
        flagEmoji = "🇧🇩",
        exampleLocal = "1712 345678",
        minDigits = 10,
        maxDigits = 10
    )

    val allCountries: List<CountryCode> = listOf(
        bangladesh,
        CountryCode("US", "United States", "United States", "+1", "🇺🇸", "415 555 0199", 10, 10),
        CountryCode("GB", "United Kingdom", "United Kingdom", "+44", "🇬🇧", "7700 900123", 10, 10),
        CountryCode("IN", "India", "भारत", "+91", "🇮🇳", "98765 43210", 10, 10),
        CountryCode("CA", "Canada", "Canada", "+1", "🇨🇦", "604 555 0144", 10, 10),
        CountryCode("AE", "United Arab Emirates", "الإمارات", "+971", "🇦🇪", "50 123 4567", 9, 9),
        CountryCode("SA", "Saudi Arabia", "السعودية", "+966", "🇸🇦", "50 123 4567", 9, 9),
        CountryCode("SG", "Singapore", "Singapore", "+65", "🇸🇬", "8123 4567", 8, 8),
        CountryCode("MY", "Malaysia", "Malaysia", "+60", "🇲🇾", "12 345 6789", 9, 10),
        CountryCode("AU", "Australia", "Australia", "+61", "🇦🇺", "412 345 678", 9, 9),
        CountryCode("DE", "Germany", "Deutschland", "+49", "🇩🇪", "1512 3456789", 10, 11),
        CountryCode("FR", "France", "France", "+33", "🇫🇷", "6 12 34 56 78", 9, 9),
        CountryCode("JP", "Japan", "日本", "+81", "🇯🇵", "90 1234 5678", 10, 10),
        CountryCode("KR", "South Korea", "대한민국", "+82", "🇰🇷", "10 1234 5678", 9, 10),
        CountryCode("PK", "Pakistan", "پاکستان", "+92", "🇵🇰", "300 1234567", 10, 10),
        CountryCode("ID", "Indonesia", "Indonesia", "+62", "🇮🇩", "812 3456 7890", 9, 12),
        CountryCode("TH", "Thailand", "ประเทศไทย", "+66", "🇹🇭", "81 234 5678", 9, 9),
        CountryCode("IT", "Italy", "Italia", "+39", "🇮🇹", "312 345 6789", 9, 10),
        CountryCode("ES", "Spain", "España", "+34", "🇪🇸", "612 34 56 78", 9, 9),
        CountryCode("BR", "Brazil", "Brasil", "+55", "🇧🇷", "11 91234 5678", 10, 11),
        CountryCode("NG", "Nigeria", "Nigeria", "+234", "🇳🇬", "802 123 4567", 10, 10),
        CountryCode("KE", "Kenya", "Kenya", "+254", "🇰🇪", "712 123456", 9, 9),
        CountryCode("EG", "Egypt", "مصر", "+20", "🇪🇬", "100 123 4567", 10, 10),
        CountryCode("TR", "Türkiye", "Türkiye", "+90", "🇹🇷", "532 123 4567", 10, 10),
        CountryCode("QA", "Qatar", "قطر", "+974", "🇶🇦", "3312 3456", 8, 8),
        CountryCode("KW", "Kuwait", "الكويت", "+965", "🇰🇼", "501 23456", 8, 8),
        CountryCode("OM", "Oman", "عمان", "+968", "🇴🇲", "9212 3456", 8, 8),
        CountryCode("NL", "Netherlands", "Nederland", "+31", "🇳🇱", "6 12345678", 9, 9),
        CountryCode("SE", "Sweden", "Sverige", "+46", "🇸🇪", "70 123 45 67", 9, 9),
        CountryCode("NZ", "New Zealand", "New Zealand", "+64", "🇳🇿", "21 123 4567", 8, 10)
    )

    fun normalizeLocalDigits(country: CountryCode, rawInput: String): String {
        val digitsOnly = rawInput.filter { it.isDigit() }
        // Strip leading trunk '0' commonly entered for Bangladesh (+880 017...) or UK/DE/etc.
        return if (country.dialCode != "+1" && digitsOnly.startsWith("0") && digitsOnly.length > country.minDigits) {
            digitsOnly.drop(1)
        } else if (country.dialCode == "+880" && digitsOnly.startsWith("01") && digitsOnly.length == 11) {
            digitsOnly.drop(1)
        } else {
            digitsOnly
        }
    }

    fun formatToE164(country: CountryCode, rawInput: String): String {
        val trimmed = rawInput.trim()
        if (trimmed.startsWith("+")) {
            val cleaned = "+" + trimmed.drop(1).filter { it.isDigit() }
            return cleaned
        }
        val normalized = normalizeLocalDigits(country, rawInput)
        return "${country.dialCode}$normalized"
    }

    fun validatePhone(country: CountryCode, rawInput: String): PhoneValidationResult {
        val normalized = normalizeLocalDigits(country, rawInput)
        if (normalized.isBlank()) {
            return PhoneValidationResult(false, "", "Please enter your phone number.")
        }
        if (normalized.length < country.minDigits || normalized.length > country.maxDigits) {
            val expected = if (country.minDigits == country.maxDigits) {
                "${country.minDigits} digits"
            } else {
                "${country.minDigits}–${country.maxDigits} digits"
            }
            return PhoneValidationResult(
                isValid = false,
                e164 = "",
                errorMessage = "Enter a valid ${country.name} number ($expected, e.g. ${country.exampleLocal})."
            )
        }
        val e164 = "${country.dialCode}$normalized"
        val e164Regex = Regex("^\\+[1-9]\\d{6,14}$")
        return if (e164Regex.matches(e164)) {
            PhoneValidationResult(true, e164, null)
        } else {
            PhoneValidationResult(false, "", "Invalid international E.164 phone number format.")
        }
    }

    fun maskE164(e164: String): String {
        if (e164.length <= 6) return e164
        val prefix = e164.take(4)
        val suffix = e164.takeLast(3)
        return "$prefix •••• $suffix"
    }

    fun buildIntegrationAudit(): List<BackendIntegrationItem> = listOf(
        BackendIntegrationItem(
            title = "Firebase Phone Authentication (SMS OTP)",
            state = ServiceConfigState.NOT_CONFIGURED,
            detail = "Firebase setup was declined. Real SMS OTP delivery requires Firebase Console setup, google-services.json, SHA-1/SHA-256, and Play Integrity."
        ),
        BackendIntegrationItem(
            title = "Cloud Firestore Real-Time Sync",
            state = ServiceConfigState.NOT_CONFIGURED,
            detail = "Using local Room SQLite database on device. Cloud Firestore multi-user messaging requires Firebase provisioning."
        ),
        BackendIntegrationItem(
            title = "Firebase Storage (Private Media)",
            state = ServiceConfigState.NOT_CONFIGURED,
            detail = "Media picked from device is stored/referenced locally. Cloud upload requires Firebase Storage + security rules."
        ),
        BackendIntegrationItem(
            title = "Firebase Cloud Messaging (Push Alerts)",
            state = ServiceConfigState.NOT_CONFIGURED,
            detail = "Local Android notification channels are active. Remote background push requires FCM + Cloud Functions."
        ),
        BackendIntegrationItem(
            title = "WebRTC / TURN Real-Time Calling",
            state = ServiceConfigState.NOT_CONFIGURED,
            detail = "Call UI and local call history are active. Live remote audio/video calls require WebRTC signaling + STUN/TURN servers."
        ),
        BackendIntegrationItem(
            title = "Local Device Keypair & AES-GCM Crypto",
            state = ServiceConfigState.LOCAL_ACTIVE,
            detail = "Standard JCA EC secp256r1 identity key & AES/GCM/NoPadding self-test active locally; server prekey bundle exchange is NOT CONFIGURED."
        )
    )
}

data class PhoneValidationResult(
    val isValid: Boolean,
    val e164: String,
    val errorMessage: String?
)
