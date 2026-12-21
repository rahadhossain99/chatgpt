package com.rahat.glasschat.data

import androidx.compose.runtime.Immutable
import java.util.UUID

@Immutable
data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val isUser: Boolean,
    val timestampMillis: Long = System.currentTimeMillis()
)

@Immutable
data class ChatThread(
    val id: String,
    val title: String,
    val preview: String,
    val messages: List<ChatMessage>,
    val isPinned: Boolean = false,
    val isLocked: Boolean = false,
    val isArchived: Boolean = false
)

enum class BottomTab(val label: String) {
    HOME("Home"),
    DOTS("Dots"),
    MORE("More")
}

enum class MenuAction(
    val label: String,
    val hasChevron: Boolean = false,
    val isDestructive: Boolean = false
) {
    NEW_CHAT("New chat"),
    SHARE("Share"),
    PIN("Pin"),
    LOCK("Lock chat"),
    ADD_TO_PROJECT("Add to project", hasChevron = true),
    PLUGINS("Plugins", hasChevron = true),
    UPLOADED_FILES("Uploaded files"),
    FIND_IN_CHAT("Find in chat"),
    ADD_TO_HOME("Add to home"),
    ARCHIVE("Archive"),
    DELETE("Delete", isDestructive = true)
}

object SampleChatRepository {
    fun initialThreads(): List<ChatThread> {
        val now = System.currentTimeMillis()
        val greetingMessages = listOf(
            ChatMessage(
                id = "m-1",
                text = "হেই! \uD83D\uDC4B কেমন আছো? আজ কী নিয়ে কথা বলবে? \uD83D\uDE0A",
                isUser = false,
                timestampMillis = now - 120_000L
            ),
            ChatMessage(
                id = "m-2",
                text = "how are you",
                isUser = true,
                timestampMillis = now - 60_000L
            ),
            ChatMessage(
                id = "m-3",
                text = "I'm doing great! Thanks for asking. \uD83D\uDE0A How about you? How's your day going?",
                isUser = false,
                timestampMillis = now - 45_000L
            )
        )
        return listOf(
            ChatThread("t-01", "Greeting in Bengali", "হেই! কেমন আছো?", greetingMessages),
            thread("t-02", "ইমেজ জেনারেশন অনুরোধ", "আপনার পছন্দের স্টাইল বলুন, আমি প্রম্পট সাজিয়ে দিচ্ছি।", now - 300_000L),
            thread("t-03", "সাদা পৃষ্ঠে লিকুইড গ্লাস বোঝা যায় না কেন", "হালকা ব্যাকগ্রাউন্ডে সূক্ষ্ম আউটার ডার্ক রিম ও স্পেকুলার হাইলাইট দিলে গভীরতা স্পষ্ট হয়।", now - 600_000L),
            thread("t-04", "আয়াতভিত্তিক ডিজাইন", "মিনিমাল টাইপোগ্রাফি ও নরম পেস্টেল গ্রেডিয়েন্ট ব্যবহার করুন।", now - 900_000L),
            thread("t-05", "চকলেটের অতিরিক্ত টুকরা ব্যাখ্যা", "চকলেট কাটার জ্যামিতিক বিভ্রমের পেছনে ক্ষেত্রফলের সূক্ষ্ম পরিবর্তন কাজ করে।", now - 1_200_000L),
            thread("t-06", "খিচুড়িতে মসলা দেওয়া", "ভাজা মুগডাল, তেজপাতা, দারুচিনি ও সামান্য ঘি স্বাদ দ্বিগুণ করে।", now - 1_500_000L),
            thread("t-07", "কোড ডিকোড ব্যাখ্যা", "লাইন বাই লাইন বিশ্লেষণ করলে লুপ ও কন্ডিশন বুঝতে সহজ হয়।", now - 1_800_000L),
            thread("t-08", "হিন্দু ধর্মীয় ইমেজ তৈরি", "ঐতিহ্যবাহী নকশা ও উষ্ণ আলোর ব্যবহারে ছবিটি সুন্দর হবে।", now - 2_100_000L),
            thread("t-09", "TTL পরিবর্তন করলে কী হয়", "DNS TTL কমালে আপডেট দ্রুত ছড়ায়, তবে কোয়েরি লোড বাড়ে।", now - 2_400_000L),
            thread("t-10", "Movie recommendations like 12th Fail", "Try Super 30, Udaan, Nil Battey Sannata, and Chhichhore.", now - 2_700_000L),
            thread("t-11", "অর্থ নাকি ক্যাপশন", "কোনটি বেশি উপযোগী তা নির্ভর করে ছবির কনটেক্সটের ওপর।", now - 3_000_000L),
            thread("t-12", "ছবি 4K উন্নয়ন", "ডিটেইল সংরক্ষণ করে শার্পনেস ও ডিনয়েজ ব্যালান্স করা জরুরি।", now - 3_300_000L),
            thread("t-13", "Create Bird GIF", "Here is a looping 12-fps wing-flap keyframe breakdown.", now - 3_600_000L),
            thread("t-14", "ফুটবল আইপিটিভি পিডিএফ তালিকা", "বৈধ ব্রডকাস্টার ও অফিশিয়াল স্ট্রিমিং লিংক ব্যবহার করুন।", now - 3_900_000L),
            thread("t-15", "এডিট নির্দেশনা", "প্রথমে ক্রপ ও এক্সপোজার ঠিক করে পরে কালার গ্রেডিং করুন।", now - 4_200_000L),
            thread("t-16", "ফুটবল শুটআউট নিয়ম", "প্রতি দল ৫টি করে শট নেয়; সমতা থাকলে সাডেন ডেথে নিষ্পত্তি হয়।", now - 4_500_000L),
            thread("t-17", "ছবি তৈরি করে বোঝাও", "সহজ ডায়াগ্রাম ও লেবেল দিলে ধারণা দ্রুত পরিষ্কার হয়।", now - 4_800_000L),
            thread("t-18", "বক্তব্য পুনরাবৃত্তি", "মূল পয়েন্টগুলো ছোট বাক্যে সাজিয়ে দিলাম।", now - 5_100_000L),
            thread("t-19", "সংলাপ লিখুন", "দুই বন্ধুর মধ্যে স্বাভাবিক ও প্রাণবন্ত একটি সংলাপ প্রস্তুত।", now - 5_400_000L),
            thread("t-20", "রোনালদোকে চোর বলা", "খেলোয়াড়দের সমালোচনা যুক্তি ও খেলার তথ্যের ভিত্তিতে হওয়া উচিত।", now - 5_700_000L),
            thread("t-21", "সেরা গোলকিপার নির্বাচন", "সেভ শতাংশ, পজিশনিং ও বিগ-ম্যাচ পারফরম্যান্স দেখা হয়।", now - 6_000_000L)
        )
    }

    private fun thread(id: String, title: String, reply: String, timestamp: Long) = ChatThread(
        id = id,
        title = title,
        preview = reply,
        messages = listOf(
            ChatMessage(id = "$id-u", text = title, isUser = true, timestampMillis = timestamp - 15_000L),
            ChatMessage(id = "$id-a", text = reply, isUser = false, timestampMillis = timestamp)
        )
    )
}

object OfflineResponder {
    private val bengaliRegex = Regex("[\\u0980-\\u09FF]")

    fun generateReply(userInput: String): String {
        val text = userInput.trim()
        val lower = text.lowercase()
        val isBengali = bengaliRegex.containsMatchIn(text)
        return when {
            isBengali && (text.contains("কেমন") || text.contains("হাই") || text.contains("হেই")) ->
                "আমি দারুণ আছি! ধন্যবাদ জিজ্ঞেস করার জন্য। \uD83D\uDE0A তুমি কেমন আছো? আজ কী নিয়ে কাজ করবে?"
            isBengali && (text.contains("লিকুইড গ্লাস") || text.contains("ব্লার")) ->
                "সাদা পৃষ্ঠে Liquid Glass ফুটিয়ে তুলতে সূক্ষ্ম ১dp আউটার ডার্ক রিম, স্পেকুলার হাইলাইট ও AGSL লেন্স রিফ্র্যাকশন একসাথে কাজ করে।"
            isBengali ->
                "দারুণ প্রশ্ন! \"$text\" নিয়ে আমি ধাপে ধাপে সহজভাবে ব্যাখ্যা দিতে পারি। সংক্ষেপে বলব নাকি বিস্তারিত?"
            lower.contains("how are you") ->
                "I'm doing great! Thanks for asking. \uD83D\uDE0A How about you? How's your day going?"
            lower.contains("hello") || lower.contains("hi") || lower.contains("hey") ->
                "Hey there! \uD83D\uDC4B Good to see you. What would you like to explore today?"
            else ->
                "Got it — \"$text\". Here's a quick response from 6 Instant running smoothly at 120Hz with Liquid Glass motion physics."
        }
    }
}
