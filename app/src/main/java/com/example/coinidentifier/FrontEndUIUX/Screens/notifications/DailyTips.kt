package com.example.coinidentifier.FrontEndUIUX.Screens.notifications

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * ============================================
 * DAILY TIPS DATA FILE
 * ============================================
 *
 * This file contains ALL daily tips for the app.
 *
 * HOW TO ADD NEW TIPS:
 * 1. Scroll to the bottom of the list
 * 2. Copy the template below
 * 3. Paste it before the closing )
 * 4. Fill in your tip details
 * 5. Save the file - DONE!
 *
 * TEMPLATE:
 * DailyTip(
 *     title = "Your Tip Title",
 *     message = "Your tip message here.",
 *     icon = Icons.Filled.Lightbulb,
 *     category = "Tips"
 * ),
 *
 * ============================================
 */

data class DailyTip(
    val title: String,
    val message: String,
    val icon: ImageVector,
    val category: String
)

/**
 * All daily tips are stored here
 * The app automatically picks one tip per day
 */
val allDailyTips = listOf(

    // ============================================
    // HISTORICAL TIPS
    // ============================================

    DailyTip(
        title = "₱20 Peso Coin Feature",
        message = "The 20-Piso coin features Manuel L. Quezon, the 2nd President of the Philippines. He is known as the 'Father of the National Language'.",
        icon = Icons.Filled.Lightbulb,
        category = "History"
    ),

    DailyTip(
        title = "₱10 Peso Coin Design",
        message = "The ₱10 coin features Apolinario Mabini, known as the 'Brains of the Revolution'. He served as the first Prime Minister of the Philippines.",
        icon = Icons.Filled.Lightbulb,
        category = "History"
    ),

    DailyTip(
        title = "₱5 Peso Coin Symbol",
        message = "The ₱5 coin features Emilio Aguinaldo, the first President of the Philippines. The reverse shows the Malayan Pit Viper, an endemic species.",
        icon = Icons.Filled.Lightbulb,
        category = "History"
    ),

    DailyTip(
        title = "₱1 Peso Coin Hero",
        message = "The ₱1 coin features Dr. José Rizal, our national hero. The reverse side displays a pitcher plant, representing Philippine biodiversity.",
        icon = Icons.Filled.Lightbulb,
        category = "History"
    ),

    DailyTip(
        title = "Apolinario Mabini's Legacy",
        message = "Known as 'The Sublime Paralytic,' Mabini on the ₱10 coin was the chief adviser during the Philippine Revolution despite being paralyzed.",
        icon = Icons.Filled.History,
        category = "History"
    ),

    DailyTip(
        title = "José Rizal's Contribution",
        message = "Dr. José Rizal (₱1 coin) wrote 'Noli Me Tangere' and 'El Filibusterismo,' novels that inspired the Philippine Revolution.",
        icon = Icons.Filled.MenuBook,
        category = "History"
    ),

    DailyTip(
        title = "Emilio Aguinaldo's Role",
        message = "Emilio Aguinaldo (₱5 coin) proclaimed Philippine independence on June 12, 1898, making us the first republic in Asia!",
        icon = Icons.Filled.Flag,
        category = "History"
    ),

    // ============================================
    // IDENTIFICATION TIPS
    // ============================================

    DailyTip(
        title = "Coin Sizes Matter",
        message = "₱10 coins are 26mm in diameter, ₱5 coins are 24mm, and ₱1 coins are 22mm. The size difference helps in quick identification!",
        icon = Icons.Filled.Straighten,
        category = "Tips"
    ),

    DailyTip(
        title = "Identifying Similar Coins",
        message = "The ₱1, ₱5, and ₱10 coins look similar! Check the portrait, size, and edge design to tell them apart quickly.",
        icon = Icons.Filled.RemoveRedEye,
        category = "Tips"
    ),

    DailyTip(
        title = "Color Differences",
        message = "While all NGC coins are silver-colored, the ₱5 coin has a slightly more yellowish tint due to its specific alloy composition.",
        icon = Icons.Filled.Palette,
        category = "Tips"
    ),

    DailyTip(
        title = "Feel the Weight",
        message = "₱10 coins (7.3g) feel heavier than ₱5 (6.1g) and ₱1 (5.35g). With practice, you can identify coins by weight alone!",
        icon = Icons.Filled.FitnessCenter,
        category = "Tips"
    ),

    DailyTip(
        title = "Edge Pattern Secrets",
        message = "Close your eyes and feel the coin edge: Intermittent ridges = ₱10, Continuous ridges = ₱5, Smooth = ₱1. Perfect for dark environments!",
        icon = Icons.Filled.TouchApp,
        category = "Tips"
    ),

    DailyTip(
        title = "Lightning Fast Identification",
        message = "Quick ID trick: Larger diameter + Heavier weight + Intermittent edge = ₱10. Memorize this formula for instant recognition!",
        icon = Icons.Filled.Speed,
        category = "Tips"
    ),

    DailyTip(
        title = "Diameter Differences",
        message = "Line up ₱1 (22mm), ₱5 (24mm), and ₱10 (26mm) coins side by side. The 2mm difference per step helps with visual identification!",
        icon = Icons.Filled.Straighten,
        category = "Tips"
    ),

    DailyTip(
        title = "Subtle Color Variations",
        message = "Under bright light, ₱5 coins appear slightly more golden/yellow, while ₱1 and ₱10 are more silver. This helps with quick sorting!",
        icon = Icons.Filled.Palette,
        category = "Tips"
    ),

    // ============================================
    // SECURITY & AUTHENTICATION
    // ============================================

    DailyTip(
        title = "Security Features",
        message = "Philippine peso coins have micro-printed text and precise edge designs that are difficult to counterfeit. Always check these details!",
        icon = Icons.Filled.Security,
        category = "Security"
    ),

    DailyTip(
        title = "Spotting Fake Coins",
        message = "Genuine coins have precise weight, size, and edge patterns. Use Sinsilyo to verify details that counterfeiters often get wrong!",
        icon = Icons.Filled.Verified,
        category = "Security"
    ),

    DailyTip(
        title = "Micro-Text Security",
        message = "Use a magnifying glass to see micro-printed text on NGC coins. This security feature is nearly impossible to counterfeit!",
        icon = Icons.Filled.Security,
        category = "Security"
    ),

    DailyTip(
        title = "Authentic Coin Sounds",
        message = "Genuine coins make a clear 'ping' sound when dropped on a hard surface. Fake coins produce a dull 'thud' instead.",
        icon = Icons.Filled.MusicNote,
        category = "Security"
    ),

    // ============================================
    // GENERAL INFORMATION
    // ============================================

    DailyTip(
        title = "New Generation Currency",
        message = "The NGC (New Generation Currency) coin series was launched in 2018 to improve security features and design consistency across all denominations.",
        icon = Icons.Filled.Stars,
        category = "Info"
    ),

    DailyTip(
        title = "Coin Composition",
        message = "Most Philippine coins are made of copper-nickel alloy, making them durable and resistant to corrosion. They can last for decades!",
        icon = Icons.Filled.Info,
        category = "Info"
    ),

    DailyTip(
        title = "Bangko Sentral ng Pilipinas",
        message = "The BSP logo appears on all Philippine coins. It represents the institution responsible for maintaining the integrity of our currency.",
        icon = Icons.Filled.AccountBalance,
        category = "Info"
    ),

    DailyTip(
        title = "Coin Lifespan",
        message = "A typical Philippine peso coin can remain in circulation for 15-25 years! That's why you might still find older coins mixed with new ones.",
        icon = Icons.Filled.Schedule,
        category = "Info"
    ),

    DailyTip(
        title = "Copper-Nickel Alloy",
        message = "NGC coins are made of 75% copper and 25% nickel, giving them durability, corrosion resistance, and that distinctive silver color.",
        icon = Icons.Filled.Science,
        category = "Info"
    ),

    DailyTip(
        title = "The BSP Seal",
        message = "The Bangko Sentral ng Pilipinas seal on every coin symbolizes monetary stability and the institution's role in protecting our currency.",
        icon = Icons.Filled.AccountBalance,
        category = "Info"
    ),

    // ============================================
    // NATURE & BIODIVERSITY
    // ============================================

    DailyTip(
        title = "Flora on Coins",
        message = "Each coin features endemic Philippine flora on the reverse: Pitcher Plant (₱1), Malayan Pit Viper plant (₱5), and others representing our biodiversity.",
        icon = Icons.Filled.Yard,
        category = "Nature"
    ),

    DailyTip(
        title = "Philippine Flora Heritage",
        message = "The pitcher plant on the ₱1 coin is endemic to the Philippines, found only in our mountains. It's a carnivorous plant!",
        icon = Icons.Filled.Yard,
        category = "Nature"
    ),

    // ============================================
    // COIN CARE & MAINTENANCE
    // ============================================

    DailyTip(
        title = "Coin Care",
        message = "Store coins in a dry place to prevent tarnishing. Never use harsh chemicals to clean them - warm water and soft cloth work best!",
        icon = Icons.Filled.CleaningServices,
        category = "Care"
    ),

    DailyTip(
        title = "Proper Coin Cleaning",
        message = "Never scrub coins harshly! Gently rinse with distilled water and pat dry with a soft cloth to maintain their original appearance.",
        icon = Icons.Filled.CleaningServices,
        category = "Care"
    ),

    DailyTip(
        title = "Proper Storage Containers",
        message = "Store coins in individual flips or albums with archival-quality pages. Avoid storing different metals together to prevent chemical reactions.",
        icon = Icons.Filled.Inventory,
        category = "Care"
    ),

    // ============================================
    // ACCESSIBILITY FEATURES
    // ============================================

    DailyTip(
        title = "Visually Impaired Features",
        message = "NGC coins have distinct sizes and edge patterns to help visually impaired individuals identify them by touch. Count the edge grooves!",
        icon = Icons.Filled.Accessibility,
        category = "Accessibility"
    ),

    DailyTip(
        title = "Tactile Identification Method",
        message = "For visually impaired users: Count edge ridges while rotating the coin. Different patterns indicate different denominations!",
        icon = Icons.Filled.Accessibility,
        category = "Accessibility"
    ),

    DailyTip(
        title = "Emergency Identification",
        message = "In poor lighting, you can identify coins by feeling their edge patterns. ₱10 has intermittent ridges, ₱5 has continuous ridges, ₱1 is smooth.",
        icon = Icons.Filled.AccessibilityNew,
        category = "Accessibility"
    ),

    // ============================================
    // APP USAGE TIPS
    // ============================================

    DailyTip(
        title = "Voice Assistance Feature",
        message = "Enable voice assistance in settings to hear the coin value announced automatically after scanning. Perfect for multitasking!",
        icon = Icons.Filled.VolumeUp,
        category = "App Tips"
    ),

    DailyTip(
        title = "Perfect Scan Position",
        message = "Hold your phone 15-20cm above the coin and keep it steady for 2 seconds. The app will auto-detect and identify automatically!",
        icon = Icons.Filled.CameraAlt,
        category = "App Tips"
    ),

    DailyTip(
        title = "Works Anywhere, Anytime",
        message = "Sinsilyo's AI runs entirely on your device. No internet needed! Identify coins even in remote areas without signal.",
        icon = Icons.Filled.CloudOff,
        category = "App Tips"
    ),

    DailyTip(
        title = "Best Lighting for Scanning",
        message = "For best results, scan coins under natural daylight or bright white LED light. Avoid yellow lighting and shadows.",
        icon = Icons.Filled.CameraAlt,
        category = "App Tips"
    ),

    DailyTip(
        title = "Help for Tourists",
        message = "Tourist? Confused by similar-looking coins? Just scan with Sinsilyo to avoid payment mistakes. Works instantly in any lighting!",
        icon = Icons.Filled.Flight,
        category = "App Tips"
    ),

    DailyTip(
        title = "Batch Scanning",
        message = "Need to sort many coins? Use Sinsilyo to quickly scan each one. The history feature keeps track of all your identifications!",
        icon = Icons.Filled.CameraAlt,
        category = "App Tips"
    ),

    DailyTip(
        title = "High Contrast Mode",
        message = "Enable high contrast mode in settings for better visibility. All text becomes bolder and clearer for easier reading!",
        icon = Icons.Filled.Contrast,
        category = "App Tips"
    ),

    // ============================================
    // COLLECTING & HOBBY
    // ============================================

    DailyTip(
        title = "Coin Collecting",
        message = "Collecting Philippine coins is a great hobby! Look for commemorative editions and coins from different years - they tell our nation's story.",
        icon = Icons.Filled.Collections,
        category = "Hobby"
    ),

    DailyTip(
        title = "Start Your Collection",
        message = "Begin with one coin from each denomination. Look for different years and mint marks to make your collection more interesting!",
        icon = Icons.Filled.Collections,
        category = "Hobby"
    ),

    DailyTip(
        title = "Rare Coin Years",
        message = "Some years have fewer coins minted. Check your collection for coins from 2020-2021 during the pandemic period!",
        icon = Icons.Filled.Star,
        category = "Hobby"
    ),

    // ============================================
    // ENVIRONMENT & SUSTAINABILITY
    // ============================================

    DailyTip(
        title = "Coins vs Bills",
        message = "Coins last 30+ years compared to 4-15 years for paper bills, making them more cost-effective and environmentally friendly!",
        icon = Icons.Filled.Eco,
        category = "Environment"
    ),

    DailyTip(
        title = "Environmental Impact",
        message = "Metal coins are more environmentally friendly than paper bills - they can be recycled and last much longer!",
        icon = Icons.Filled.Eco,
        category = "Environment"
    ),

    DailyTip(
        title = "Coin Recycling",
        message = "Damaged coins can be returned to banks for recycling. The metal is melted down and used to mint new coins!",
        icon = Icons.Filled.Recycling,
        category = "Environment"
    ),

    // ============================================
    // CULTURE & HERITAGE
    // ============================================

    DailyTip(
        title = "Cultural Heritage",
        message = "Philippine coins are more than currency - they're pieces of art celebrating our heroes, culture, and natural beauty.",
        icon = Icons.Filled.Museum,
        category = "Culture"
    ),

    DailyTip(
        title = "National Heroes on Coins",
        message = "Philippine coins feature our greatest heroes: Rizal (₱1), Aguinaldo (₱5), Mabini (₱10), Quezon (₱20). Each fought for our freedom!",
        icon = Icons.Filled.Museum,
        category = "Culture"
    ),

    DailyTip(
        title = "Historical Figures",
        message = "All portraits on Philippine coins face left, a tradition dating back to Spanish colonial currency. This represents looking toward the future.",
        icon = Icons.Filled.Person,
        category = "Culture"
    ),

    // ============================================
    // COMMUNITY & EDUCATION
    // ============================================

    DailyTip(
        title = "Share Knowledge",
        message = "Teach others about Philippine coins! Share what you learn from Sinsilyo with friends and family.",
        icon = Icons.Filled.Share,
        category = "Community"
    ),

    DailyTip(
        title = "Educational Value",
        message = "Teaching children about coins helps them learn history, mathematics, and cultural heritage all at once!",
        icon = Icons.Filled.School,
        category = "Education"
    ),

    DailyTip(
        title = "Teach Kids About Money",
        message = "Use Sinsilyo to teach children coin identification, basic math, and Philippine history all at once. Learning made fun and interactive!",
        icon = Icons.Filled.School,
        category = "Education"
    ),

    DailyTip(
        title = "Share Your Knowledge",
        message = "Found an interesting coin? Use Sinsilyo to learn about it, then share what you learned with friends and family!",
        icon = Icons.Filled.Share,
        category = "Community"
    ),

    // ============================================
    // PRACTICAL INFORMATION
    // ============================================

    DailyTip(
        title = "Coin Exchange",
        message = "Banks are required to accept worn or damaged coins for exchange. Don't discard old coins - they still have value!",
        icon = Icons.Filled.CurrencyExchange,
        category = "Info"
    ),

    DailyTip(
        title = "Tourism Tip",
        message = "Tourists often confuse Philippine coins! Sinsilyo helps you quickly identify each denomination to avoid payment mistakes.",
        icon = Icons.Filled.Flight,
        category = "Tips"
    ),

    DailyTip(
        title = "Coin Years",
        message = "The year stamped on a coin indicates when it was minted, not when it entered circulation. Some coins might sit in vaults for years!",
        icon = Icons.Filled.CalendarMonth,
        category = "Info"
    ),

    DailyTip(
        title = "Digital Payments",
        message = "While digital payments are growing, coins remain essential for small transactions and areas without internet connectivity.",
        icon = Icons.Filled.PhoneAndroid,
        category = "Info"
    ),

    // ============================================
    // ADD NEW TIPS BELOW THIS LINE
    // ============================================

    // Copy this template and fill in details:
    /*
    DailyTip(
        title = "Your Tip Title",
        message = "Your tip message here.",
        icon = Icons.Filled.Lightbulb,
        category = "Tips"
    ),
    */

    // ============================================
    // LAST ITEM (NO COMMA!)
    // ============================================

    DailyTip(
        title = "Edge Pattern Guide",
        message = "₱10 coins have intermittent reeding (grooves), ₱5 have continuous reeding, and ₱1 coins are plain. This is a quick identification method!",
        icon = Icons.Filled.GraphicEq,
        category = "Tips"
    )
)