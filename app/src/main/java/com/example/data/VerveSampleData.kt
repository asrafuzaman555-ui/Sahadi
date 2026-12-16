package com.example.data

import com.example.R
import com.example.model.AvatarPalette
import com.example.model.CallDirection
import com.example.model.CallRecord
import com.example.model.ChannelItem
import com.example.model.ChatMessage
import com.example.model.ChatThread
import com.example.model.Community
import com.example.model.CommunityGroup
import com.example.model.Contact
import com.example.model.GroupMember
import com.example.model.MessageType
import com.example.model.ReceiptStatus
import com.example.model.StatusItem

object VerveSampleData {

    val paletteEmerald = AvatarPalette(0xFF16A765, 0xFF087F50)
    val paletteOcean = AvatarPalette(0xFF0EA5E9, 0xFF0369A1)
    val paletteAmber = AvatarPalette(0xFFF59E0B, 0xFFB45309)
    val paletteCoral = AvatarPalette(0xFFF43F5E, 0xFFBE123C)
    val paletteViolet = AvatarPalette(0xFF8B5CF6, 0xFF5B21B6)
    val paletteTeal = AvatarPalette(0xFF14B8A6, 0xFF0F766E)
    val paletteIndigo = AvatarPalette(0xFF6366F1, 0xFF3730A3)

    val contacts: List<Contact> = listOf(
        Contact(
            id = "c_elena",
            name = "Elena Vance",
            phone = "+1 (415) 602-1934",
            about = "Product Lead • Coffee & Alpine trails",
            initials = "EV",
            palette = paletteTeal,
            isOnline = true,
            lastSeenText = "online",
            isVerified = true
        ),
        Contact(
            id = "c_marcus",
            name = "Marcus Chen",
            phone = "+1 (650) 418-8820",
            about = "Building mobile audio experiences",
            initials = "MC",
            palette = paletteOcean,
            isOnline = true,
            lastSeenText = "online"
        ),
        Contact(
            id = "c_sofia",
            name = "Sofia Alvarez",
            phone = "+1 (212) 734-5501",
            about = "Available for studio collaborations",
            initials = "SA",
            palette = paletteCoral,
            isOnline = false,
            lastSeenText = "last seen today at 6:42 PM"
        ),
        Contact(
            id = "c_liam",
            name = "Liam O'Connor",
            phone = "+1 (312) 990-1143",
            about = "At the gym 🏋️",
            initials = "LO",
            palette = paletteAmber,
            isOnline = false,
            lastSeenText = "last seen today at 4:10 PM"
        ),
        Contact(
            id = "c_priya",
            name = "Priya Nair",
            phone = "+1 (206) 519-7732",
            about = "Reading, sketching, stargazing",
            initials = "PN",
            palette = paletteViolet,
            isOnline = true,
            lastSeenText = "online"
        ),
        Contact(
            id = "c_noah",
            name = "Noah Brooks",
            phone = "+1 (512) 840-3329",
            about = "Weekend cyclist & espresso nerd",
            initials = "NB",
            palette = paletteIndigo,
            isOnline = false,
            lastSeenText = "last seen yesterday at 11:05 PM"
        )
    )

    val initialChats: List<ChatThread> = listOf(
        ChatThread(
            id = "chat_elena",
            title = "Elena Vance",
            contactId = "c_elena",
            initials = "EV",
            palette = paletteTeal,
            isPinned = true,
            isFavorite = true,
            isOnline = true,
            lastSeenText = "online",
            unreadCount = 2,
            lastMessagePreview = "Sent the sunrise ridge photos from the pass!",
            lastMessageTime = "7:48 PM",
            description = "Product Lead • Coffee & Alpine trails"
        ),
        ChatThread(
            id = "chat_studio",
            title = "MakeChat Design Studio",
            contactId = null,
            initials = "VD",
            palette = paletteEmerald,
            isGroup = true,
            isPinned = true,
            isFavorite = true,
            unreadCount = 4,
            lastMessagePreview = "Marcus: Check out the new voice waveform polish",
            lastMessageTime = "7:32 PM",
            description = "Core design critique, typography tokens, and motion specs.",
            communityId = "comm_design",
            members = listOf(
                GroupMember("me", "Maya Lin (You)", "Admin", "Designing calm digital spaces", "ML", paletteEmerald),
                GroupMember("c_elena", "Elena Vance", "Admin", "Product Lead", "EV", paletteTeal),
                GroupMember("c_marcus", "Marcus Chen", "Moderator", "Mobile audio", "MC", paletteOcean),
                GroupMember("c_priya", "Priya Nair", "Member", "Visual designer", "PN", paletteViolet),
                GroupMember("c_sofia", "Sofia Alvarez", "Member", "Art director", "SA", paletteCoral)
            )
        ),
        ChatThread(
            id = "chat_marcus",
            title = "Marcus Chen",
            contactId = "c_marcus",
            initials = "MC",
            palette = paletteOcean,
            isOnline = true,
            lastSeenText = "online",
            unreadCount = 0,
            lastMessagePreview = "Voice message (0:18)",
            lastMessageTime = "6:15 PM",
            lastReceiptStatus = ReceiptStatus.READ,
            description = "Building mobile audio experiences"
        ),
        ChatThread(
            id = "chat_sofia",
            title = "Sofia Alvarez",
            contactId = "c_sofia",
            initials = "SA",
            palette = paletteCoral,
            isFavorite = true,
            isOnline = false,
            lastSeenText = "last seen today at 6:42 PM",
            unreadCount = 1,
            lastMessagePreview = "Are we still meeting at Blue Bottle tomorrow?",
            lastMessageTime = "5:20 PM",
            description = "Available for studio collaborations"
        ),
        ChatThread(
            id = "chat_trail",
            title = "Cascade Trail Crew",
            contactId = null,
            initials = "CT",
            palette = paletteAmber,
            isGroup = true,
            isMuted = true,
            unreadCount = 0,
            lastMessagePreview = "Liam: Trailhead parking opens at 6:30 AM",
            lastMessageTime = "3:04 PM",
            lastReceiptStatus = ReceiptStatus.DELIVERED,
            description = "Weekend alpine hikes, route GPX files, and carpool coordination.",
            communityId = "comm_runners",
            members = listOf(
                GroupMember("me", "Maya Lin (You)", "Member", "Weekend hiker", "ML", paletteEmerald),
                GroupMember("c_liam", "Liam O'Connor", "Admin", "Route captain", "LO", paletteAmber),
                GroupMember("c_noah", "Noah Brooks", "Member", "Trail runner", "NB", paletteIndigo),
                GroupMember("c_elena", "Elena Vance", "Member", "Alpine trails", "EV", paletteTeal)
            )
        ),
        ChatThread(
            id = "chat_priya",
            title = "Priya Nair",
            contactId = "c_priya",
            initials = "PN",
            palette = paletteViolet,
            isOnline = true,
            lastSeenText = "online",
            unreadCount = 0,
            lastMessagePreview = "Shared the PDF specification",
            lastMessageTime = "Yesterday",
            lastReceiptStatus = ReceiptStatus.READ,
            description = "Reading, sketching, stargazing"
        ),
        ChatThread(
            id = "chat_noah",
            title = "Noah Brooks",
            contactId = "c_noah",
            initials = "NB",
            palette = paletteIndigo,
            isOnline = false,
            lastSeenText = "last seen yesterday at 11:05 PM",
            unreadCount = 0,
            lastMessagePreview = "Sounds great! Catch you Saturday morning.",
            lastMessageTime = "Yesterday",
            lastReceiptStatus = ReceiptStatus.SENT,
            description = "Weekend cyclist & espresso nerd"
        )
    )

    val initialMessages: Map<String, List<ChatMessage>> = mapOf(
        "chat_elena" to listOf(
            ChatMessage(
                id = "m_e1",
                chatId = "chat_elena",
                senderId = "c_elena",
                senderName = "Elena Vance",
                isFromMe = false,
                text = "Made it up to the ridge just before sunrise! The clouds filled the entire valley below.",
                timestamp = "7:44 PM",
                type = MessageType.TEXT
            ),
            ChatMessage(
                id = "m_e2",
                chatId = "chat_elena",
                senderId = "me",
                senderName = "Maya Lin",
                isFromMe = true,
                text = "No way! Please tell me you got a photo of that view.",
                timestamp = "7:45 PM",
                type = MessageType.TEXT,
                receiptStatus = ReceiptStatus.READ,
                reactions = listOf("🔥")
            ),
            ChatMessage(
                id = "m_e3",
                chatId = "chat_elena",
                senderId = "c_elena",
                senderName = "Elena Vance",
                isFromMe = false,
                text = "Sent the sunrise ridge photos from the pass!",
                timestamp = "7:48 PM",
                type = MessageType.IMAGE,
                mediaDrawableRes = R.drawable.img_status_mountain,
                replyToId = "m_e2",
                replyToSender = "Maya Lin",
                replyToPreview = "No way! Please tell me you got a photo of that view.",
                reactions = listOf("❤️", "🏔️")
            )
        ),
        "chat_studio" to listOf(
            ChatMessage(
                id = "m_s1",
                chatId = "chat_studio",
                senderId = "c_priya",
                senderName = "Priya Nair",
                isFromMe = false,
                text = "Uploaded the refreshed emerald palette tokens and typography scale.",
                timestamp = "7:18 PM",
                type = MessageType.DOCUMENT,
                attachmentTitle = "MakeChat_Brand_Tokens_v3.pdf",
                attachmentSubtitle = "2.4 MB • PDF Document"
            ),
            ChatMessage(
                id = "m_s2",
                chatId = "chat_studio",
                senderId = "me",
                senderName = "Maya Lin",
                isFromMe = true,
                text = "Love how clean the contrast looks in both light and dark themes!",
                timestamp = "7:25 PM",
                type = MessageType.TEXT,
                receiptStatus = ReceiptStatus.READ,
                isStarred = true
            ),
            ChatMessage(
                id = "m_s3",
                chatId = "chat_studio",
                senderId = "c_marcus",
                senderName = "Marcus Chen",
                isFromMe = false,
                text = "Check out the new voice waveform polish",
                timestamp = "7:32 PM",
                type = MessageType.VOICE,
                voiceDurationSeconds = 14,
                waveformBars = listOf(0.25f, 0.6f, 0.9f, 0.45f, 0.8f, 1.0f, 0.55f, 0.3f, 0.7f, 0.85f, 0.5f, 0.65f, 0.4f, 0.2f)
            )
        ),
        "chat_marcus" to listOf(
            ChatMessage(
                id = "m_m1",
                chatId = "chat_marcus",
                senderId = "c_marcus",
                senderName = "Marcus Chen",
                isFromMe = false,
                text = "Hey Maya! Here is the quick audio note about the weekend studio session.",
                timestamp = "6:12 PM",
                type = MessageType.TEXT
            ),
            ChatMessage(
                id = "m_m2",
                chatId = "chat_marcus",
                senderId = "me",
                senderName = "Maya Lin",
                isFromMe = true,
                text = "Voice message",
                timestamp = "6:15 PM",
                type = MessageType.VOICE,
                receiptStatus = ReceiptStatus.READ,
                voiceDurationSeconds = 18,
                waveformBars = listOf(0.3f, 0.5f, 0.85f, 0.7f, 0.4f, 0.95f, 0.6f, 0.75f, 0.35f, 0.8f, 0.55f, 0.9f, 0.45f, 0.3f)
            )
        ),
        "chat_sofia" to listOf(
            ChatMessage(
                id = "m_so1",
                chatId = "chat_sofia",
                senderId = "c_sofia",
                senderName = "Sofia Alvarez",
                isFromMe = false,
                text = "Morning light at the cafe was unbeatable today.",
                timestamp = "5:18 PM",
                type = MessageType.IMAGE,
                mediaDrawableRes = R.drawable.img_status_coffee
            ),
            ChatMessage(
                id = "m_so2",
                chatId = "chat_sofia",
                senderId = "c_sofia",
                senderName = "Sofia Alvarez",
                isFromMe = false,
                text = "Are we still meeting at Blue Bottle tomorrow?",
                timestamp = "5:20 PM",
                type = MessageType.TEXT
            )
        ),
        "chat_trail" to listOf(
            ChatMessage(
                id = "m_t1",
                chatId = "chat_trail",
                senderId = "c_liam",
                senderName = "Liam O'Connor",
                isFromMe = false,
                text = "Trailhead parking opens at 6:30 AM. Dropped the pin below!",
                timestamp = "3:04 PM",
                type = MessageType.LOCATION,
                attachmentTitle = "Mirror Lake Trailhead",
                attachmentSubtitle = "45.2974° N, 121.7918° W • Shared live route"
            )
        ),
        "chat_priya" to listOf(
            ChatMessage(
                id = "m_p1",
                chatId = "chat_priya",
                senderId = "me",
                senderName = "Maya Lin",
                isFromMe = true,
                text = "Shared the PDF specification",
                timestamp = "Yesterday",
                type = MessageType.TEXT,
                receiptStatus = ReceiptStatus.READ
            )
        ),
        "chat_noah" to listOf(
            ChatMessage(
                id = "m_n1",
                chatId = "chat_noah",
                senderId = "me",
                senderName = "Maya Lin",
                isFromMe = true,
                text = "Sounds great! Catch you Saturday morning.",
                timestamp = "Yesterday",
                type = MessageType.TEXT,
                receiptStatus = ReceiptStatus.SENT
            )
        )
    )

    val initialStatuses: List<StatusItem> = listOf(
        StatusItem(
            id = "st_elena",
            authorId = "c_elena",
            authorName = "Elena Vance",
            initials = "EV",
            palette = paletteTeal,
            timestamp = "18 minutes ago",
            caption = "Above the cloud line at 6:12 AM — nothing beats crisp mountain air.",
            backgroundStart = 0xFF0A3D2E,
            backgroundEnd = 0xFF14532D,
            imageRes = R.drawable.img_status_mountain,
            isViewed = false
        ),
        StatusItem(
            id = "st_sofia",
            authorId = "c_sofia",
            authorName = "Sofia Alvarez",
            initials = "SA",
            palette = paletteCoral,
            timestamp = "1 hour ago",
            caption = "Sketching the new campaign layout over an oat latte ☕",
            backgroundStart = 0xFF4A2511,
            backgroundEnd = 0xFF78350F,
            imageRes = R.drawable.img_status_coffee,
            isViewed = false
        ),
        StatusItem(
            id = "st_marcus",
            authorId = "c_marcus",
            authorName = "Marcus Chen",
            initials = "MC",
            palette = paletteOcean,
            timestamp = "3 hours ago",
            caption = "Just shipped lossless voice note playback in MakeChat Audio Engine! 🎧",
            backgroundStart = 0xFF075985,
            backgroundEnd = 0xFF0F766E,
            isViewed = false
        ),
        StatusItem(
            id = "st_priya",
            authorId = "c_priya",
            authorName = "Priya Nair",
            initials = "PN",
            palette = paletteViolet,
            timestamp = "Today, 11:20 AM",
            caption = "Reminder: good typography is invisible until it makes you smile.",
            backgroundStart = 0xFF4C1D95,
            backgroundEnd = 0xFF065F46,
            isViewed = true
        )
    )

    val initialChannels: List<ChannelItem> = listOf(
        ChannelItem(
            id = "ch_makechat",
            name = "MakeChat Official",
            followersText = "1.4M followers",
            latestPost = "Connect Simply. Chat Freely. Introducing the new MakeChat visual identity.",
            time = "6:40 PM",
            initials = "VO",
            palette = paletteEmerald,
            isFollowing = true,
            unreadCount = 2
        ),
        ChannelItem(
            id = "ch_alpine",
            name = "Alpine Explorer Weekly",
            followersText = "428K followers",
            latestPost = "Top 5 misty ridge hikes to catch golden hour this autumn.",
            time = "4:12 PM",
            initials = "AE",
            palette = paletteTeal,
            isFollowing = true,
            unreadCount = 0
        ),
        ChannelItem(
            id = "ch_android",
            name = "Material Design Craft",
            followersText = "890K followers",
            latestPost = "Motion choreography tips for responsive Compose layouts.",
            time = "Yesterday",
            initials = "MD",
            palette = paletteIndigo,
            isFollowing = false,
            unreadCount = 0
        )
    )

    val initialCommunities: List<Community> = listOf(
        Community(
            id = "comm_design",
            name = "Design Systems Guild",
            description = "A collaborative space for product designers, Compose engineers, and motion specialists.",
            memberCount = 148,
            initials = "DS",
            palette = paletteEmerald,
            groups = listOf(
                CommunityGroup(
                    chatId = "chat_studio",
                    name = "Announcements",
                    description = "Weekly release notes and design critiques.",
                    lastMessage = "Maya: Love how clean the contrast looks!",
                    time = "7:32 PM",
                    unreadCount = 4,
                    isAnnouncement = true
                ),
                CommunityGroup(
                    chatId = "chat_studio",
                    name = "MakeChat Design Studio",
                    description = "Typography, spacing, and Material 3 components.",
                    lastMessage = "Marcus: Check out the new voice waveform polish",
                    time = "7:30 PM",
                    unreadCount = 2
                ),
                CommunityGroup(
                    chatId = "chat_priya",
                    name = "Accessibility & Contrast",
                    description = "TalkBack semantics and adaptive layouts.",
                    lastMessage = "Priya: Shared the PDF specification",
                    time = "Yesterday",
                    unreadCount = 0
                )
            )
        ),
        Community(
            id = "comm_runners",
            name = "Pacific Trail Runners",
            description = "Weekend trail runs, elevation maps, and gear recommendations across the Pacific Northwest.",
            memberCount = 86,
            initials = "PT",
            palette = paletteAmber,
            groups = listOf(
                CommunityGroup(
                    chatId = "chat_trail",
                    name = "Trail Announcements",
                    description = "Weather alerts & meetup parking pins.",
                    lastMessage = "Liam: Trailhead parking opens at 6:30 AM",
                    time = "3:04 PM",
                    unreadCount = 0,
                    isAnnouncement = true
                ),
                CommunityGroup(
                    chatId = "chat_elena",
                    name = "Sunrise Ridge Photos",
                    description = "Share summit snapshots and trail conditions.",
                    lastMessage = "Elena: Sent the sunrise ridge photos from the pass!",
                    time = "7:48 PM",
                    unreadCount = 2
                )
            )
        )
    )

    val initialCalls: List<CallRecord> = listOf(
        CallRecord(
            id = "call_1",
            contactId = "c_elena",
            name = "Elena Vance",
            initials = "EV",
            palette = paletteTeal,
            timestamp = "Today, 6:52 PM",
            durationText = "12m 40s",
            direction = CallDirection.OUTGOING,
            isVideo = true
        ),
        CallRecord(
            id = "call_2",
            contactId = "c_liam",
            name = "Liam O'Connor",
            initials = "LO",
            palette = paletteAmber,
            timestamp = "Today, 2:18 PM",
            durationText = "Missed",
            direction = CallDirection.MISSED,
            isVideo = false,
            count = 2
        ),
        CallRecord(
            id = "call_3",
            contactId = "c_marcus",
            name = "Marcus Chen",
            initials = "MC",
            palette = paletteOcean,
            timestamp = "Yesterday, 8:05 PM",
            durationText = "24m 15s",
            direction = CallDirection.INCOMING,
            isVideo = false
        ),
        CallRecord(
            id = "call_4",
            contactId = "c_sofia",
            name = "Sofia Alvarez",
            initials = "SA",
            palette = paletteCoral,
            timestamp = "Yesterday, 4:30 PM",
            durationText = "8m 04s",
            direction = CallDirection.OUTGOING,
            isVideo = true
        ),
        CallRecord(
            id = "call_5",
            contactId = "c_noah",
            name = "Noah Brooks",
            initials = "NB",
            palette = paletteIndigo,
            timestamp = "Dec 12, 9:15 AM",
            durationText = "Missed",
            direction = CallDirection.MISSED,
            isVideo = true
        )
    )
}
