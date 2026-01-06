package com.example.coinidentifier.data

import com.example.coinidentifier.R
/**
 * ═══════════════════════════════════════════════════════════════════
 * SINSILYO - CONTENT DATA MANAGER
 * ═══════════════════════════════════════════════════════════════════
 *
 * INSTRUCTIONS FOR KNOWLEDGE ENGINEERS:
 *
 * 1. ADDING IMAGES:
 *    - Place images in res/drawable/
 *    - Update imageUrl fields with: R.drawable.your_image_name
 *    - Example: imageUrl = R.drawable.coin_20_peso
 *
 * 2. UPDATING CONTENT:
 *    - Replace "PLACEHOLDER" text with actual content
 *    - Keep HTML-like tags (<h2>, <p>, <strong>) for formatting
 *    - Maintain the structure for proper rendering
 *
 * 3. CONTENT GUIDELINES:
 *    - Guide articles: 300-500 words with clear sections
 *    - Coin articles: Technical specs + historical context
 *    - Trivia articles: 150-250 words, engaging and fun
 *
 * ═══════════════════════════════════════════════════════════════════
 */

// Data Models
data class GuideArticle(
    val id: String,
    val title: String,
    val description: String,
    val content: String = "",
    val imageUrl: Int? = null, // R.drawable.xxx
    val readTime: String = "3 min read"
)

data class CoinArticle(
    val id: String,
    val name: String,
    val figure: String,
    val year: String,
    val composition: String,
    val description: String,
    val content: String? = null,
    val diameter: String? = null,
    val weight: String? = null,
    val imageUrl: Int? = null, // R.drawable.xxx
    val imageRes: Int? = null // For compatibility
)

data class TriviaArticle(
    val id: String,
    val title: String,
    val description: String,
    val content: String? = null,
    val imageUrl: Int? = null, // R.drawable.xxx
    val category: String = "Did You Know?"
)

object ContentDataManager {

    // ==================== GUIDE ARTICLES ====================
    // Add 6-8 guide articles here
    val guideArticles = listOf(
        GuideArticle(
            id = "guide1",
            title = "How to Tell ₱1, ₱5, and ₱10 Apart",
            description = "Learn the size, weight, edge patterns, and color distinctions between similar-looking Philippine coins.",
            content = """
                <h2>Identifying the Coins Apart!</h2>                
                <p>₱1, ₱5, and ₱10 coins may look similar at first, but they have clear physical differences. The ₱1 coin is the smallest and lightest, while the ₱10 coin is the largest and heaviest. The ₱5 coin falls in between.</p>
                <p>Edge patterns are the easiest way to identify them. The ₱1 coin has interrupted or segmented grooves, the ₱5 coin has a smooth edge and a slightly angled shape, and the ₱10 coin has fine, continuous grooves around its edge.</p>
                <p>All three coins are silver in color due to their nickel-plated steel composition. Because of this, size and edge texture are more reliable than color when identifying coins.</p>

                <h2>Size Comparison</h2>
                <p>• ₱1 Coin: 24mm diameter (smallest)</p>
                <p>• ₱5 Coin: 26mm diameter (medium)</p>
                <p>• ₱10 Coin: 27mm diameter (largest)</p>
                
                <h2>Weight Differences</h2>
                <p>• ₱1 Coin: 5.35 grams</p>
                <p>• ₱5 Coin: 6.5 grams</p>
                <p>• ₱10 Coin: 7.7 grams</p>
                
                <h2>Edge Patterns (Most Reliable Method)</h2>
                <p>• ₱1 Coin: SMOOTH edge</p>
                <p>• ₱5 Coin: SMOOTH edge</p>
                <p>• ₱10 Coin: REEDED edge (ridged/grooved)</p>
                
                <p><strong>Pro Tip:</strong> Feel the edge! If it has grooves, it's definitely a ₱10 coin.</p>
                
                <h2>Featured Figures</h2>
                <p>• ₱1 Coin: José Rizal (national hero)</p>
                <p>• ₱5 Coin: Emilio Aguinaldo (first president)</p>
                <p>• ₱10 Coin: Apolinario Mabini (political philosopher)</p>
                
                <h2>Quick Identification Tips</h2>
                <p>1. Check the edge first - reeded means ₱10</p>
                <p>2. Compare sizes if you have multiple coins</p>
                <p>3. Read the denomination on the coin face</p>
                <p>4. Look at the back - each has a unique native plant</p>
            """.trimIndent(),
            readTime = "4 min read",
            imageUrl = R.drawable.guide_coin_id_1
        ),

        GuideArticle(
            id = "guide2",
            title = "New Generation Currency Coins Explained",
            description = "Understand what NGC is, why BSP redesigned coins, and the security features overview.",
            content = """
                <h2>What is New Generation Currency (NGC)?</h2>
                <p>The New Generation Currency (NGC) coins are the current coins used in the Philippines. They were introduced by the Bangko Sentral ng Pilipinas starting in 2017.</p>
                <p>These coins were redesigned to last longer, resist counterfeiting, and reduce confusion between denominations. The designs are more consistent and easier for machines to read.</p>
                <p>NGC coins feature national heroes and local plants, combining security with Philippine identity. Compared to older coins, they are more durable, modern, and secure for daily use.</p>

                <h2>Why BSP Redesigned Coins</h2>
                <p>• Old coins were too similar in appearance</p>
                <p>• Accessibility issues for visually impaired individuals</p>
                <p>• Need for enhanced security features</p>
                <p>• Align with international best practices</p>
                
                <h2>Key Changes in NGC Coins</h2>
                <p><strong>₱20 Coin (NEW!)</strong></p>
                <p>• First bi-metallic coin in Philippine circulation</p>
                <p>• Bronze center with nickel outer ring</p>
                <p>• Largest denomination coin currently in use</p>
                
                <p><strong>Enhanced Features Across All Coins:</strong></p>
                <p>• Clearer, larger denominations</p>
                <p>• Indigenous flora designs on reverse</p>
                <p>• Improved tactile differences</p>
                <p>• Better size progression</p>
                
                <h2>Security Features</h2>
                <p>• Bi-metallic construction (₱20)</p>
                <p>• Edge variations for tactile identification</p>
                <p>• Magnetic properties (nickel-plated steel)</p>
                <p>• Micro-text details</p>
                
                <h2>How NGC Differs from Old BSP Series</h2>
                <p>• Brighter, more distinct designs</p>
                <p>• Easier to distinguish by touch</p>
                <p>• Features historical heroes (not just Rizal)</p>
                <p>• Native plants replace old symbols</p>
            """.trimIndent(),
            readTime = "5 min read",
            imageUrl = R.drawable.guide_coin_id_2
        ),

        GuideArticle(
            id = "guide3",
            title = "Why Philippine Coins Look Similar",
            description = "Discover the design philosophy behind nickel-plated coins and how to quickly identify them.",
            content = """
                <h2>The Silver Look: Why All Coins Appear Similar</h2>
                <p>Most Philippine coins (₱1, ₱5, ₱10) are made from nickel-plated steel, giving them a uniform silver appearance.</p>              
                <p>Their sizes increase gradually, making differences harder to notice without comparison. This design helps reduce production costs and improves durability.</p>
                <p>To quickly identify coins, users should check the edge pattern, then compare the size, and finally read the value printed on the coin.</p>

                <h2>Material Choice Reasons</h2>
                <p><strong>Cost Efficiency:</strong> Nickel-plated steel is affordable for mass production</p>
                <p><strong>Durability:</strong> Resistant to corrosion and wear</p>
                <p><strong>Security:</strong> Magnetic properties help prevent counterfeiting</p>
                
                <h2>Design Philosophy</h2>
                <p>The BSP followed these principles:</p>
                <p>• Consistency in material for lower denominations</p>
                <p>• Size progression to indicate value</p>
                <p>• Tactile differences (edge patterns)</p>
                <p>• Visual cues (denomination numbers, heroes, plants)</p>
                
                <h2>How to Quickly Identify Similar Coins</h2>
                <p>1. <strong>Feel the edge</strong> - Smooth vs. Reeded</p>
                <p>2. <strong>Check the size</strong> - Larger usually means higher value</p>
                <p>3. <strong>Read the number</strong> - Denominations are clearly marked</p>
                <p>4. <strong>Look at the hero</strong> - Each coin has a different figure</p>
                
                <h2>The Exception: ₱20 Coin</h2>
                <p>The ₱20 coin breaks the mold with its:</p>
                <p>• Bi-metallic construction (two colors)</p>
                <p>• Gold-colored center</p>
                <p>• Silver outer ring</p>
                <p>• Larger size than ₱10</p>
            """.trimIndent(),
            readTime = "3 min read",
            imageUrl = R.drawable.guide_coin_id_3
        ),

        GuideArticle(
            id = "guide4",
            title = "Common Mistakes When Identifying Peso Coins",
            description = "Avoid confusing ₱1 and ₱5, mistaking ₱5 for ₱10, and other common identification errors.",
            content = """
                <p>A common mistake is confusing the ₱1 coin with the ₱5 coin due to their similar color and size. Another frequent error is mistaking the ₱5 coin for the ₱10 coin.</p>
                <p>Many people assume that a heavier coin always has a higher value, which is not always easy to judge by touch alone.</p>
                <p>To avoid mistakes, always check the edge design and read the denomination printed on the coin.</p>

                <h2>Mistake #1: Confusing ₱1 and ₱5 Coins</h2>
                <p><strong>Why it happens:</strong> Both have smooth edges and similar color</p>
                <p><strong>Solution:</strong> ₱5 is slightly larger (26mm vs 24mm). Check the hero - Rizal is on ₱1, Aguinaldo is on ₱5</p>
                
                <h2>Mistake #2: Mistaking ₱5 for ₱10</h2>
                <p><strong>Why it happens:</strong> Similar sizes (26mm vs 27mm)</p>
                <p><strong>Solution:</strong> Feel the edge! ₱10 has REEDED (grooved) edge, ₱5 is SMOOTH</p>
                
                <h2>Mistake #3: Assuming Size = Value</h2>
                <p><strong>Why it happens:</strong> People expect bigger coins to be worth more</p>
                <p><strong>Reality:</strong> The ₱20 coin is actually smaller than some older ₱10 coins</p>
                <p><strong>Solution:</strong> Always check the denomination number, not just size</p>
                
                <h2>Mistake #4: Using Old BSP Coins</h2>
                <p><strong>Why it happens:</strong> Old coins are still legal tender</p>
                <p><strong>Solution:</strong> Familiarize yourself with both old and new designs</p>
                
                <h2>Mistake #5: Poor Lighting Conditions</h2>
                <p><strong>Why it happens:</strong> All nickel-plated coins look identical in dim light</p>
                <p><strong>Solution:</strong> Use touch (edge pattern) instead of sight alone</p>
                
                <h2>Pro Tips to Avoid Errors</h2>
                <p>✓ Develop a habit of feeling coin edges</p>
                <p>✓ Organize coins by size in your wallet</p>
                <p>✓ Keep ₱20 coins separate (they're bi-metallic)</p>
                <p>✓ Use this app to verify when unsure!</p>
            """.trimIndent(),
            readTime = "4 min read",
            imageUrl = R.drawable.guide_coin_id_4
        ),

        GuideArticle(
            id = "guide5",
            title = "How Peso Coins Help Prevent Counterfeiting",
            description = "Explore security features in NGC coins, bi-metallic construction, and material choices.",
            content = """
                <h2>Security Features Overview</h2>
                <p>Philippine coins include features that help prevent counterfeiting. These include precise engravings, special edge designs, and standardized metal materials.</p>
                <p>The ₱20 coin uses two different metals, making it easier to identify and harder to copy. Edge grooves and inscriptions also help users recognize genuine coins. These features protect the value of coins and maintain trust in daily transactions.</p>

                
                <h2>Bi-metallic Construction (₱20 Coin)</h2>
                <p><strong>What it is:</strong> Two different metals bonded together</p>
                <p><strong>Why it works:</strong></p>
                <p>• Expensive and complex to replicate</p>
                <p>• Requires specialized equipment</p>
                <p>• Easy to verify authenticity</p>
                <p>• Distinct weight and magnetic properties</p>
                
                <h2>Edge Reeding Purpose</h2>
                <p><strong>Historical Context:</strong> Originally used to prevent "clipping" (shaving off precious metal)</p>
                <p><strong>Modern Use:</strong> Makes coins easier to distinguish by touch</p>
                <p><strong>Security Benefit:</strong> Difficult to replicate precisely</p>
                
                <h2>Material Choice: Nickel-Plated Steel</h2>
                <p><strong>Magnetic Properties:</strong></p>
                <p>• All NGC coins (except ₱20 center) are magnetic</p>
                <p>• Simple magnet test can verify authenticity</p>
                <p>• Counterfeiters often use non-magnetic metals</p>
                
                <h2>Micro-Text and Fine Details</h2>
                <p>• Tiny text visible under magnification</p>
                <p>• BSP logo with intricate details</p>
                <p>• Fine lines in hero portraits</p>
                <p>• Plant designs with precise features</p>
                
                <h2>How to Spot Fake Coins</h2>
                <p>1. <strong>Weight Test:</strong> Real coins have specific weights</p>
                <p>2. <strong>Magnet Test:</strong> Should be magnetic (except ₱20 center)</p>
                <p>3. <strong>Visual Inspection:</strong> Check for blurry details</p>
                <p>4. <strong>Edge Examination:</strong> Reeding should be uniform</p>
                <p>5. <strong>Sound Test:</strong> Real coins have a distinct ring</p>
            """.trimIndent(),
            readTime = "5 min read",
            imageUrl = R.drawable.guide_coin_id_5
        ),

        GuideArticle(
            id = "guide6",
            title = "A Beginner's Guide to Philippine Coins",
            description = "Complete overview of all denominations with quick identification chart and handling tips.",
            content = """
                <h2>Welcome to Philippine Coins!</h2>
                <p>This comprehensive guide will help you understand and identify all Philippine peso coins currently in circulation.</p>
                <p>The most commonly used Philippine coins today are ₱1, ₱5, ₱10, and ₱20. Each coin has unique features such as size, weight, shape, and edge texture.</p>
                <p>Proper care helps coins last longer. Keep them dry, avoid scratching, and store them properly when not in use. All Philippine coins are issued and minted under the authority of the Bangko Sentral ng Pilipinas, ensuring quality and security.</p>

                <h2>Current Denominations</h2>
                <p><strong>₱20 - Twenty Piso</strong></p>
                <p>• Size: 28mm • Material: Bi-metallic • Edge: Reeded</p>
                <p>• Hero: Manuel L. Quezon • Plant: Philippine Eagle</p>
                
                <p><strong>₱10 - Ten Piso</strong></p>
                <p>• Size: 27mm • Material: Nickel-plated steel • Edge: Reeded</p>
                <p>• Hero: Apolinario Mabini • Plant: Date Palm</p>
                
                <p><strong>₱5 - Five Piso</strong></p>
                <p>• Size: 26mm • Material: Nickel-plated steel • Edge: Smooth</p>
                <p>• Hero: Emilio Aguinaldo • Plant: Tayabak</p>
                
                <p><strong>₱1 - One Piso</strong></p>
                <p>• Size: 24mm • Material: Nickel-plated steel • Edge: Smooth</p>
                <p>• Hero: José Rizal • Plant: Pitcher Plant</p>
                
                <p><strong>25 Sentimo</strong></p>
                <p>• Size: 20mm • Material: Nickel-plated steel • Edge: Plain</p>
                <p>• Design: Katipunan flag • Plant: Kapa-kapa</p>
                
                <p><strong>5 Sentimo</strong></p>
                <p>• Size: 16mm • Material: Copper-plated steel • Edge: Plain</p>
                <p>• Design: BSP logo • Plant: Kapa-kapa</p>
                
                <h2>Quick Identification Chart</h2>
                <p>Biggest to Smallest:</p>
                <p>₱20 (28mm) > ₱10 (27mm) > ₱5 (26mm) > ₱1 (24mm) > 25¢ (20mm) > 5¢ (16mm)</p>
                
                <h2>Handling and Care Tips</h2>
                <p>✓ Store coins in a dry place</p>
                <p>✓ Avoid excessive handling to prevent wear</p>
                <p>✓ Clean with soap and water only (no chemicals)</p>
                <p>✓ Organize by denomination for easy access</p>
                
                <h2>Where Philippine Coins Are Minted</h2>
                <p>Philippine coins are minted at the Security Plant Complex (SPC) operated by the Bangko Sentral ng Pilipinas in Quezon City.</p>
            """.trimIndent(),
            readTime = "6 min read",
            imageUrl = R.drawable.guide_coin_id_6
        )
    )

    // ==================== COIN ARTICLES ====================
    // Add 6 coin encyclopedia articles here
    val coinArticles = listOf(
        CoinArticle(
            id = "coin1",
            name = "₱20 Coin",
            figure = "Manuel L. Quezon",
            year = "2019",
            composition = "Bi-metallic",
            description = "First Philippine circulation coin with advanced security features and Philippine eagle design.",
            content = """
                <h2>Overview</h2>
                <p>The ₱20 coin is the highest-value coin currently issued by the Bangko Sentral ng Pilipinas (BSP). 
                It was introduced to replace the ₱20 banknote, which wore out quickly due to frequent use. Coins last longer than paper bills, making the ₱20 coin more practical for daily transactions.</p>
                
                <h2>Design & Symbolism</h2>
                <p>The obverse side features Manuel L. Quezon, the first President of the Commonwealth of the Philippines. His image represents leadership and the early development of Philippine self-governance. The reverse side displays the Philippine eagle, one of the strongest symbols of national pride, power, and freedom. The eagle also reflects the country’s rich wildlife.</p>

                <p><strong>Obverse (Front):</strong></p>
                <p>• Features Manuel L. Quezon, first president of the Philippine Commonwealth</p>
                <p>• Quezon was instrumental in establishing Filipino as the national language</p>
                <p>• His vision helped shape modern Philippine democracy</p>
                
                <p><strong>Reverse (Back):</strong></p>
                <p>• Philippine Eagle, the country's national bird</p>
                <p>• One of the world's largest and most powerful eagles</p>
                <p>• Symbolizes strength, freedom, and Filipino pride</p>
                
                <h2>Material & Physical Specifications</h2>
                <p>The ₱20 coin is bi-metallic, meaning it is made of two different metals. This gives the coin a silver outer ring and a gold-colored center. The two-metal design makes the coin durable and easy to recognize.</p>
                <p>• Diameter: 28mm</p>
                <p>• Weight: 9.2 grams</p>
                <p>• Material: Bi-metallic (bronze center, nickel outer ring)</p>
                <p>• Edge: Reeded (grooved)</p>
                <p>• Thickness: 2.15mm</p>
                
                <h2>Year Introduced</h2>
                <p>Officially released on December 18, 2019, marking a significant milestone in Philippine numismatic history.</p>
                
                <h2>How to Distinguish from Similar Coins</h2>
                <p>✓ Only bi-metallic coin (two-toned: bronze center, silver ring)</p>
                <p>✓ Largest diameter among current circulation coins</p>
                <p>✓ Heaviest coin at 9.2 grams</p>
                <p>✓ Distinctive reeded edge</p>
                <p>✓ Bronze center is non-magnetic, outer ring is magnetic</p>
                
                <h2>Fun Facts</h2>
                <p>First Philippine coin to feature the Philippine Eagle</p>
                <p>Most valuable circulating coin in the Philippines</p>
                <p>Bi-metallic construction makes it extremely difficult to counterfeit</p>
                <p>Took over 5 years to design and develop</p>
                <p>Cost vs. security trade-off: expensive to produce but extremely secure</p>
            """.trimIndent(),
            diameter = "28 mm",
            weight = "9.2 g",
            imageUrl = R.drawable.coin_1,
            
        ),

        CoinArticle(
            id = "coin2",
            name = "₱10 Coin",
            figure = "Apolinario Mabini",
            year = "2018",
            composition = "Nickel-Plated Steel",
            description = "Features reeded edge and date palm design. Known for its distinct edge pattern.",
            content = """
                <h2>Overview</h2>
                <p>The ₱10 coin honors Apolinario Mabini, known as the "Brains of the Revolution" and features a distinct reeded edge that makes it easy to distinguish from the ₱5 coin.</p>
                
                <h2>Design & Symbolism</h2>
                <p>The obverse side features Apolinario Mabini, widely known as the “Brains of the Revolution.” Despite his physical disability, Mabini contributed greatly to the Philippine independence movement through his writings and leadership. His presence on the coin represents intelligence, patriotism, and moral strength.</p>
                <p>The reverse side displays the date palm, a plant that symbolizes endurance and the ability to thrive even in harsh conditions, reflecting the resilience of the Filipino people.</p>
                
                <p><strong>Obverse (Front):</strong></p>
                <p>• Features Apolinario Mabini, political philosopher and statesman</p>
                <p>• First Prime Minister of the Philippines</p>
                <p>• Author of the Malolos Constitution</p>
                <p>• Despite being paralyzed, he was a brilliant mind behind the revolution</p>
                
                <p><strong>Reverse (Back):</strong></p>
                <p>• Date Palm (scientific name: Phoenix dactylifera)</p>
                <p>• Symbolizes resilience and longevity</p>
                <p>• Palm trees are deeply rooted in Filipino culture</p>
                
                <h2>Material & Physical Specifications</h2>
                <p>• Diameter: 27mm</p>
                <p>• Weight: 7.7 grams</p>
                <p>• Material: Nickel-plated steel</p>
                <p>• Edge: REEDED (grooved/ridged)</p>
                <p>• Thickness: 2.0mm</p>
                <p>• Magnetic: Yes</p>
                
                <h2>Year Introduced</h2>
                <p>Introduced in 2018 as part of the New Generation Currency series, replacing the older BSP series ₱10 coin.</p>
                
                <h2>How to Distinguish from ₱5 Coin</h2>
                <p>✓ REEDED edge (feel the grooves) vs. smooth edge on ₱5</p>
                <p>✓ Slightly larger (27mm vs 26mm)</p>
                <p>✓ Heavier (7.7g vs 6.5g)</p>
                <p>✓ Features Mabini, not Aguinaldo</p>
                <p>✓ Date Palm on back vs. Tayabak flower</p>
                
                <h2>Fun Facts</h2>
                <p>Mabini was called "The Sublime Paralytic" due to his brilliance despite disability</p>
                <p>Date palms can live for over 100 years</p>
                <p>The reeded edge was originally used to prevent coin clipping</p>
                <p>Mabini's presence honors persons with disabilities</p>
            """.trimIndent(),
            diameter = "27 mm",
            weight = "7.7 g",
            imageUrl = R.drawable.coin_2
            
        ),

        CoinArticle(
            id = "coin3",
            name = "₱5 Coin",
            figure = "Emilio Aguinaldo",
            year = "2017",
            composition = "Nickel-Plated Steel",
            description = "Smooth edge with Tayabak flower. Often confused with ₱1 and ₱10 coins.",
            content = """
                <h2>Overview</h2>
                <p>The ₱5 coin features Emilio Aguinaldo, the first President of the Philippines, and is one of the most commonly confused coins due to its similar appearance to ₱1 and ₱10.</p>
                
                <h2>Design & Symbolism</h2>
                <p><strong>Obverse (Front):</strong></p>
                <p>• Features Emilio Aguinaldo, first President of the Philippines</p>
                <p>• Led the Philippine Revolution against Spain</p>
                <p>• Declared Philippine Independence on June 12, 1898</p>
                
                <p><strong>Reverse (Back):</strong></p>
                <p>• Tayabak (Vanda sanderiana) - a rare Philippine orchid</p>
                <p>• Known as "Waling-waling" in Visayan</p>
                <p>• Considered the "Queen of Philippine Orchids"</p>
                <p>• Symbolizes beauty and rarity</p>
                
                <h2>Material & Physical Specifications</h2>
                <p>• Diameter: 26mm</p>
                <p>• Weight: 6.5 grams</p>
                <p>• Material: Nickel-plated steel</p>
                <p>• Edge: SMOOTH (plain, no grooves)</p>
                <p>• Thickness: 1.9mm</p>
                <p>• Magnetic: Yes</p>
                
                <h2>Common Confusion Points</h2>
                <p><strong>Often mistaken for ₱1 because:</strong></p>
                <p>• Both have smooth edges</p>
                <p>• Similar silver color</p>
                <p>• Only 2mm size difference</p>
                
                <p><strong>Often mistaken for ₱10 because:</strong></p>
                <p>• Very close in size (26mm vs 27mm)</p>
                <p>• Identical color</p>
                
                <h2>How to Identify</h2>
                <p>✓ SMOOTH edge (no grooves) - distinguishes from ₱10</p>
                <p>✓ Medium size - between ₱1 and ₱10</p>
                <p>✓ Look for Aguinaldo's face</p>
                <p>✓ Tayabak orchid on reverse</p>
                <p>✓ Large "5" on the reverse</p>
                
                <h2>Fun Facts</h2>
                <p>Aguinaldo lived to 94 years old (1869-1964)</p>
                <p>Tayabak can sell for thousands of pesos per plant</p>
                <p>This is the "middle child" of NGC coins in size</p>
                <p>Most commonly confused coin in circulation</p>
            """.trimIndent(),
            diameter = "26 mm",
            weight = "6.5 g",
            imageUrl = R.drawable.coin_3
            
        ),

        CoinArticle(
            id = "coin4",
            name = "₱1 Coin",
            figure = "José Rizal",
            year = "2020",
            composition = "Nickel-Plated Steel",
            description = "National hero tribute featuring pitcher plant design. Smallest among similar coins.",
            content = """
                <h2>Overview</h2>
                <p>The ₱1 coin is the smallest of the similar-looking nickel-plated coins and honors José Rizal, the Philippines' national hero.</p>
                
                <h2>Design & Symbolism</h2>
                <p><strong>Obverse (Front):</strong></p>
                <p>• Features Dr. José Rizal, national hero of the Philippines</p>
                <p>• Writer, poet, ophthalmologist, and revolutionary</p>
                <p>• Executed by the Spanish in 1896</p>
                <p>• His novels inspired the Philippine Revolution</p>
                
                <p><strong>Reverse (Back):</strong></p>
                <p>• Pitcher Plant (Nepenthes alata)</p>
                <p>• Carnivorous plant native to the Philippines</p>
                <p>• Symbolizes uniqueness and adaptability</p>
                <p>• Found in high-altitude areas</p>
                
                <h2>Material & Physical Specifications</h2>
                <p>• Diameter: 24mm (smallest NGC coin in this series)</p>
                <p>• Weight: 5.35 grams</p>
                <p>• Material: Nickel-plated steel</p>
                <p>• Edge: SMOOTH (plain)</p>
                <p>• Thickness: 1.8mm</p>
                <p>• Magnetic: Yes</p>
                
                <h2>Year Introduced</h2>
                <p>The NGC ₱1 coin was introduced in 2020, making it one of the most recent updates to the series.</p>
                
                <h2>How to Distinguish from ₱5</h2>
                <p>✓ Smallest diameter (24mm vs 26mm for ₱5)</p>
                <p>✓ Lightest weight (5.35g vs 6.5g)</p>
                <p>✓ Both have smooth edges</p>
                <p>✓ Features Rizal, not Aguinaldo</p>
                <p>✓ Pitcher plant vs. Tayabak orchid</p>
                <p>✓ Large "1" on reverse</p>
                
                <h2>Size Comparison Tip</h2>
                <p>When in doubt, place coins side by side:</p>
                <p>₱1 (24mm) < ₱5 (26mm) < ₱10 (27mm)</p>
                
                <h2>Fun Facts</h2>
                <p>Rizal wrote "Noli Me Tangere" and "El Filibusterismo"</p>
                <p>Pitcher plants "eat" insects to get nutrients</p>
                <p>Most commonly used coin for small purchases</p>
                <p>Rizal spoke 22 languages</p>
                <p>He was a licensed ophthalmologist (eye doctor)</p>
            """.trimIndent(),
            diameter = "24 mm",
            weight = "5.35 g",
            imageUrl = R.drawable.coin_4
            
        ),

        CoinArticle(
            id = "coin5",
            name = "25 Sentimo",
            figure = "Katipunan Flag",
            year = "2019",
            composition = "Nickel-Plated Steel",
            description = "Smallest NGC coin featuring Kapa-kapa plant. Often overlooked but vital for change.",
            content = """
                <h2>Overview</h2>
                <p>The 25 sentimo coin is the smallest nickel-plated coin in the NGC series and features the historic Katipunan flag.</p>
                
                <h2>Design & Symbolism</h2>
                <p><strong>Obverse (Front):</strong></p>
                <p>• Features the Katipunan flag with a stylized "K"</p>
                <p>• Katipunan was the revolutionary society that fought for independence</p>
                
                <p><strong>Reverse (Back):</strong></p>
                <p>• Kapa-kapa plant (Medinilla magnifica)</p>
                <p>• Endemic to the Philippines</p>
                <p>• Pink flowering plant found in forests</p>
                
                <h2>Material & Physical Specifications</h2>
                <p>• Diameter: 20mm</p>
                <p>• Weight: 3.6 grams</p>
                <p>• Material: Nickel-plated steel</p>
                <p>• Edge: Plain</p>
                <p>• Magnetic: Yes</p>
                
                <h2>Practical Use</h2>
                <p>• Essential for exact change</p>
                <p>• Commonly used in public transportation fare</p>
                <p>• Important for market purchases</p>
            """.trimIndent(),
            diameter = "20 mm",
            weight = "3.6 g",
            imageUrl = R.drawable.coin_5
            
        ),

        CoinArticle(
            id = "coin6",
            name = "5 Sentimo",
            figure = "BSP Logo",
            year = "2018",
            composition = "Copper-Plated Steel",
            description = "Smallest Philippine coin with distinct copper color. Rare in circulation.",
            content = """
                <h2>Overview</h2>
                <p>The 5 sentimo coin is the smallest denomination in Philippine currency and has a distinctive copper color.</p>
                
                <h2>Design & Symbolism</h2>
                <p><strong>Obverse (Front):</strong></p>
                <p>• Features the BSP (Bangko Sentral ng Pilipinas) logo</p>
                <p>• Represents the central bank of the Philippines</p>
                
                <p><strong>Reverse (Back):</strong></p>
                <p>• Kapa-kapa plant design</p>
                <p>• Matches the 25 sentimo reverse</p>
                
                <h2>Material & Physical Specifications</h2>
                <p>• Diameter: 16mm (smallest Philippine coin)</p>
                <p>• Weight: 2.5 grams</p>
                <p>• Material: Copper-plated steel</p>
                <p>• Edge: Plain</p>
                <p>• Color: Copper/bronze (distinguishes from other coins)</p>
                
                <h2>Interesting Facts</h2>
                <p>• Rarely seen in daily transactions</p>
                <p>• Often kept by collectors</p>
                <p>• Distinctive copper color makes it easy to identify</p>
                <p>• Only copper-colored coin in NGC series</p>
            """.trimIndent(),
            diameter = "16 mm",
            weight = "2.5 g",
            imageUrl = R.drawable.coin_6
            
        )
    )

    // ═══════════════════════════════════════════════════════════════
    // 💡 DID YOU KNOW? / TRIVIA ARTICLES (10 Required)
    // ═══════════════════════════════════════════════════════════════

    val didYouKnowArticles = listOf(
        TriviaArticle(
            id = "trivia1",
            title = "₱20 Coin Security Feature",
            description = "First Philippine coin with advanced bi-metallic construction to prevent counterfeiting.",
            content = """
                <h2>Advanced Security Technology</h2>
                <p>The ₱20 coin represents a major leap in Philippine currency security. Its bi-metallic construction - combining bronze and nickel - makes it extremely difficult to counterfeit.</p>
                
                <h2>Why Bi-metallic?</h2>
                <p>Creating a bi-metallic coin requires specialized equipment and precise engineering. Counterfeiters would need to replicate:</p>
                <p>• The exact bonding process between two different metals</p>
                <p>• Specific weight and magnetic properties</p>
                <p>• Perfect alignment of the center and outer ring</p>
                
                <h2>Cost vs. Security</h2>
                <p>While more expensive to produce than regular coins, the ₱20's security features justify the cost. It's designed to remain in circulation for 25-30 years, making the initial investment worthwhile.</p>
                
                <p><strong>Fun Fact:</strong> The ₱20 coin can be tested with a simple magnet - the outer ring is magnetic, but the bronze center is not!</p>
            """.trimIndent(),
            imageUrl = R.drawable.trivia_1
        ),
        TriviaArticle(
            id = "trivia2",
            title = "Philippine Coins Feature Indigenous Flora",
            description = "Each NGC coin showcases a native Philippine plant.",
            content = """
            <h2>Celebrating Local Biodiversity</h2>
            <p>The New Generation Currency (NGC) coins highlight indigenous Philippine plants, reinforcing national identity and environmental awareness.</p>

            <h2>Symbolism Matters</h2>
            <p>Each plant was carefully chosen to represent strength, resilience, and cultural heritage.</p>

            <h2>A Conservation Message</h2>
            <p>By placing native flora on everyday currency, the BSP subtly promotes conservation and appreciation of local ecosystems.</p>
        """.trimIndent(),
            imageUrl = R.drawable.trivia_2
        ),

        TriviaArticle(
            id = "trivia3",
            title = "Why BSP Redesigned Coins in 2018",
            description = "The redesign focused on accessibility, security, and global standards.",
            content = """
            <h2>The Problem with Old Coins</h2>
            <p>Previous coin designs were similar in size and appearance, making them confusing for users.</p>

            <h2>Accessibility First</h2>
            <p>The redesign improved size progression and edge patterns to help the elderly and visually impaired.</p>

            <h2>Modern Standards</h2>
            <p>The BSP aligned Philippine coins with international best practices in currency design.</p>
        """.trimIndent(),
            imageUrl = R.drawable.trivia_3
        ),

        TriviaArticle(
            id = "trivia4",
            title = "Coins Last Longer Than Bills",
            description = "Coins are more durable and cost-efficient than paper money.",
            content = """
            <h2>Longer Lifespan</h2>
            <p>Coins last an average of 25–30 years, while paper bills typically last only 1–3 years.</p>

            <h2>Lower Replacement Costs</h2>
            <p>Although coins cost more to mint, they save money over time due to reduced replacement needs.</p>

            <h2>Why ₱20 Became a Coin</h2>
            <p>The ₱20 denomination was converted to a coin to reduce long-term production costs.</p>
        """.trimIndent(),
            imageUrl = R.drawable.trivia_4
        ),

        TriviaArticle(
            id = "trivia5",
            title = "Why Some Philippine Coins Are Magnetic",
            description = "Magnetism is intentional and part of the coin’s design.",
            content = """
            <h2>Nickel-Plated Steel</h2>
            <p>Some coins use nickel-plated steel, which reacts to magnets.</p>

            <h2>Not a Defect</h2>
            <p>Magnetism helps vending machines and coin validators identify genuine coins.</p>

            <h2>Try It Yourself</h2>
            <p>Test your coin with a magnet—magnetism does not mean it’s fake!</p>
        """.trimIndent(),
            imageUrl = R.drawable.trivia_5
        ),

        TriviaArticle(
            id = "trivia6",
            title = "How Coin Size Helps the Visually Impaired",
            description = "Coins are designed to be identified by touch.",
            content = """
            <h2>Size Progression</h2>
            <p>Coins increase in size as value increases, making them easier to distinguish.</p>

            <h2>Edge Patterns</h2>
            <p>Smooth and reeded edges help users identify denominations without looking.</p>

            <h2>Inclusive Design</h2>
            <p>The NGC series follows international accessibility standards.</p>
        """.trimIndent(),
            imageUrl = R.drawable.trivia_6
        ),

        TriviaArticle(
            id = "trivia7",
            title = "Why the ₱20 Coin Is Bigger Than ₱10",
            description = "Coin size is about usability, not just value.",
            content = """
            <h2>Size ≠ Value</h2>
            <p>The BSP balances ergonomics, accessibility, and security when deciding coin sizes.</p>

            <h2>Design Rationale</h2>
            <p>The ₱20 coin is larger for easier identification and to accommodate its bi-metallic design.</p>

            <h2>Global Practice</h2>
            <p>Many countries also separate coin size from strict value scaling.</p>
        """.trimIndent(),
            imageUrl = R.drawable.trivia_7
        ),

        TriviaArticle(
            id = "trivia8",
            title = "Philippine Coin Edges Have a Purpose",
            description = "Smooth and reeded edges are intentional design choices.",
            content = """
            <h2>Smooth vs. Reeded</h2>
            <p>₱1 and ₱5 coins have smooth edges, while ₱10 and ₱20 coins are reeded.</p>

            <h2>Anti-Counterfeiting</h2>
            <p>Reeded edges were historically used to prevent shaving metal from coins.</p>

            <h2>Tactile Identification</h2>
            <p>Edge texture helps users identify coins by touch.</p>
        """.trimIndent(),
            imageUrl = R.drawable.trivia_8
        ),

        TriviaArticle(
            id = "trivia9",
            title = "What Happened to Old BSP Coins?",
            description = "Old coins are still valid and usable.",
            content = """
            <h2>Still Legal Tender</h2>
            <p>Old BSP coins can still be used alongside NGC coins.</p>

            <h2>Gradual Phase-Out</h2>
            <p>Old coins are slowly removed from circulation as they wear out.</p>

            <h2>Exchange Options</h2>
            <p>Worn or damaged coins can be exchanged at banks.</p>
        """.trimIndent(),
            imageUrl = R.drawable.trivia_9
        ),

        TriviaArticle(
            id = "trivia10",
            title = "Why NGC Coins Have Different Weights",
            description = "Weight helps identify and authenticate coins.",
            content = """
            <h2>Material Matters</h2>
            <p>Different metals result in different weights across denominations.</p>

            <h2>₱20 Is the Heaviest</h2>
            <p>The bi-metallic ₱20 coin weighs the most among Philippine coins.</p>

            <h2>Another Security Layer</h2>
            <p>Weight helps machines and users verify coin authenticity.</p>
        """.trimIndent(),
            imageUrl = R.drawable.trivia_10
        ),
        TriviaArticle(
            id = "trivia11",
            title = "The Symbolism Behind Each Coin's Hero",
            description = "Why these historical figures appear on Philippine coins.",
            content = """
        <h2>Honoring National Heroes</h2>
        <p>Philippine coins feature national heroes chosen for their contributions to freedom, nation-building, and identity.</p>

        <h2>Why These Figures?</h2>
        <p>Each hero represents values such as courage, leadership, and patriotism.</p>

        <h2>Connection to Denominations</h2>
        <p>Higher denominations often feature figures with wider national impact.</p>
        """.trimIndent(),
            imageUrl = R.drawable.trivia_11
        ),

        TriviaArticle(
            id = "trivia12",
            title = "How Philippine Coins Are Minted",
            description = "A look into how coins are made and quality-checked.",
            content = """
        <h2>Where Coins Are Made</h2>
        <p>Philippine coins are produced under strict supervision to meet BSP standards.</p>

        <h2>The Minting Process</h2>
        <p>Coins are stamped, inspected, and tested for weight, size, and design accuracy.</p>

        <h2>Quality Control</h2>
        <p>Only coins that pass inspection enter circulation.</p>
    """.trimIndent(),
            imageUrl = R.drawable.trivia_12
        ),

        TriviaArticle(
            id = "trivia13",
            title = "Why Philippine Coins Don't Have the President's Face",
            description = "A design choice rooted in history and policy.",
            content = """
        <h2>Heroes Over Leaders</h2>
        <p>Unlike some countries, Philippine coins honor historical heroes instead of sitting presidents.</p>

        <h2>Avoiding Political Bias</h2>
        <p>This policy prevents frequent redesigns and political influence.</p>

        <h2>Global Comparison</h2>
        <p>Some nations change coin portraits with each administration—Philippine coins remain consistent.</p>
    """.trimIndent(),
            imageUrl = R.drawable.trivia_13
        ),

        TriviaArticle(
            id = "trivia14",
            title = "The Hidden Details on NGC Coins",
            description = "Small features that enhance security and authenticity.",
            content = """
        <h2>Micro-Details</h2>
        <p>NGC coins contain fine text and precise markings that are difficult to replicate.</p>

        <h2>BSP Logo Placement</h2>
        <p>The BSP seal is strategically placed for both design and security purposes.</p>

        <h2>Year Markings</h2>
        <p>The mint year helps track production and circulation history.</p>
    """.trimIndent(),
            imageUrl = R.drawable.trivia_14
        ),

        TriviaArticle(
            id = "trivia15",
            title = "How to Spot Fake Philippine Coins",
            description = "Simple ways to check if a coin is genuine.",
            content = """
        <h2>Rare but Possible</h2>
        <p>Fake Philippine coins are uncommon, but awareness helps prevent misuse.</p>

        <h2>Easy Tests</h2>
        <p>• Check the weight and size</p>
        <p>• Use a magnet (when applicable)</p>
        <p>• Inspect details and edges</p>

        <h2>When in Doubt</h2>
        <p>Suspected fake coins can be checked or surrendered at banks.</p>
    """.trimIndent(),
            imageUrl = R.drawable.trivia_15
        )
    )
}
