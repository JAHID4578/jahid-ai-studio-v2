package com.example.data.repository

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.BlurOn
import androidx.compose.material.icons.outlined.ColorLens
import androidx.compose.material.icons.outlined.Crop
import androidx.compose.material.icons.outlined.Flare
import androidx.compose.material.icons.outlined.LayersClear
import androidx.compose.material.icons.outlined.Wallpaper
import com.example.R
import com.example.data.model.EditorAdjustments
import com.example.data.model.PromptAudience
import com.example.data.model.PromptCategory
import com.example.data.model.PromptItem
import com.example.data.model.StudioTool
import com.example.data.model.StudioToolId
import com.example.data.model.StylePreset

object StudioCatalog {

    val allTools: List<StudioTool> = listOf(
        StudioTool(
            id = StudioToolId.BG_REMOVER,
            title = "Background Remover",
            shortDesc = "Isolate subjects with clean studio separation",
            categoryLabel = "Cutout",
            isFeatured = true,
            isPopular = true,
            badgeText = "Featured",
            icon = Icons.Outlined.LayersClear,
            previewRes = R.drawable.img_tool_bg_remover_1798568586494,
            keywords = listOf("cutout", "transparent", "mask", "background", "remove", "product"),
        ),
        StudioTool(
            id = StudioToolId.PHOTO_ENHANCER,
            title = "AI Photo Enhancer",
            shortDesc = "Boost clarity, tone balance & optical crispness",
            categoryLabel = "Enhance",
            isFeatured = true,
            isPopular = true,
            badgeText = "Popular",
            icon = Icons.Outlined.AutoFixHigh,
            previewRes = R.drawable.img_tool_style_enhance_1798568587347,
            keywords = listOf("upscale", "sharp", "denoise", "enhance", "hd", "clarity", "portrait"),
        ),
        StudioTool(
            id = StudioToolId.BG_CHANGER,
            title = "Background Changer",
            shortDesc = "Swap scenes with studio lighting backdrops",
            categoryLabel = "Backdrop",
            isFeatured = true,
            isPopular = true,
            badgeText = "Studio",
            icon = Icons.Outlined.Wallpaper,
            previewRes = null,
            keywords = listOf("scene", "backdrop", "swap", "replace", "background", "studio"),
        ),
        StudioTool(
            id = StudioToolId.STYLE_EDITOR,
            title = "AI Style Editor",
            shortDesc = "Apply editorial violet & cinema color grades",
            categoryLabel = "Style",
            isFeatured = true,
            isPopular = true,
            badgeText = "Live",
            icon = Icons.Outlined.AutoAwesome,
            previewRes = null,
            keywords = listOf("filter", "style", "grade", "cinematic", "neon", "purple", "edit"),
        ),
        StudioTool(
            id = StudioToolId.PORTRAIT_RELIGHT,
            title = "Portrait Relight",
            shortDesc = "Sculpt rim lights across moody studio portraits",
            categoryLabel = "Lighting",
            isFeatured = false,
            isPopular = true,
            badgeText = null,
            icon = Icons.Outlined.Flare,
            keywords = listOf("light", "rim", "key", "portrait", "glow"),
        ),
        StudioTool(
            id = StudioToolId.COLOR_GRADE,
            title = "Color Grade",
            shortDesc = "Fine-tune contrast, saturation & violet wash",
            categoryLabel = "Color",
            isFeatured = false,
            isPopular = true,
            badgeText = "Live",
            icon = Icons.Outlined.ColorLens,
            keywords = listOf("color", "lut", "grade", "tone", "contrast"),
        ),
        StudioTool(
            id = StudioToolId.SHADOW_STUDIO,
            title = "Shadow Studio",
            shortDesc = "Balance deep obsidian blacks & soft falloff",
            categoryLabel = "Tone",
            isFeatured = false,
            isPopular = false,
            badgeText = null,
            icon = Icons.Outlined.BlurOn,
            keywords = listOf("shadow", "depth", "contrast", "dark", "mood"),
        ),
        StudioTool(
            id = StudioToolId.SMART_CROP,
            title = "Smart Framing",
            shortDesc = "Preview social & editorial aspect ratios",
            categoryLabel = "Frame",
            isFeatured = false,
            isPopular = false,
            badgeText = null,
            icon = Icons.Outlined.Crop,
            keywords = listOf("crop", "frame", "ratio", "grid", "resize"),
        ),
    )

    val featuredTools: List<StudioTool> = allTools.filter { it.isFeatured }
    val popularTools: List<StudioTool> = allTools.filter { it.isPopular }

    val stylePresets: List<StylePreset> = listOf(
        StylePreset("original", "Original", EditorAdjustments("Original", 0f, 1f, 1f, 0f)),
        StylePreset("obsidian_violet", "Obsidian Violet", EditorAdjustments("Obsidian Violet", -0.05f, 1.24f, 1.15f, 0.22f)),
        StylePreset("editorial_crisp", "Editorial Crisp", EditorAdjustments("Editorial Crisp", 0.04f, 1.22f, 1.08f, 0.04f)),
        StylePreset("neon_lilac", "Neon Lilac", EditorAdjustments("Neon Lilac", 0.06f, 1.18f, 1.38f, 0.28f)),
        StylePreset("silver_noir", "Silver Noir", EditorAdjustments("Silver Noir", -0.02f, 1.35f, 0.0f, 0.06f)),
        StylePreset("soft_studio", "Soft Studio", EditorAdjustments("Soft Studio", 0.09f, 0.96f, 0.92f, 0.12f)),
    )

    // Bonus editorial presets unlocked optionally for the session via Rewarded Video Ad
    val bonusProPresets: List<StylePreset> = listOf(
        StylePreset("pro_cyber_orchid", "Pro Cyber Orchid", EditorAdjustments("Pro Cyber Orchid", 0.03f, 1.30f, 1.48f, 0.30f)),
        StylePreset("pro_velvet_dusk", "Pro Velvet Dusk", EditorAdjustments("Pro Velvet Dusk", -0.07f, 1.28f, 1.18f, 0.25f)),
        StylePreset("pro_prism_glow", "Pro Prism Glow", EditorAdjustments("Pro Prism Glow", 0.08f, 1.16f, 1.32f, 0.19f)),
    )

    val aspectRatioOptions: List<String> = listOf("1:1", "4:5", "3:4", "16:9", "9:16")

    val curatedPrompts: List<PromptItem> = listOf(
        // =========================== BOYS PROMPTS ===========================
        PromptItem(
            id = "b_cinematic_portrait",
            title = "Midnight Rim Cinematic Boy",
            promptText = "Keep the exact facial identity and natural hair texture. Create a moody cinematic portrait of a young man in a tailored matte black jacket, deep obsidian studio background, crisp electric violet rim light along shoulders and jawline, soft cool key light, 85mm f/1.4 shallow depth of field, subtle film grain, luxury editorial color grading.",
            audience = PromptAudience.BOYS,
            category = PromptCategory.CINEMATIC_PORTRAIT,
            aspectRatio = "3:4",
            recommendedTool = StudioToolId.PORTRAIT_RELIGHT,
            previewRes = R.drawable.img_hero_studio_1798568586522,
            accentStyleIndex = 0,
            keywords = listOf("boy", "cinematic", "portrait", "violet", "rim", "moody", "jacket"),
        ),
        PromptItem(
            id = "b_traditional_look",
            title = "Royal Panjabi Heritage Glow",
            promptText = "Preserve the subject's exact face and expression. Dress him in an embroidered deep plum and charcoal traditional Panjabi standing beneath arched courtyard columns at dusk, warm golden lanterns glowing softly in the background, crisp textured fabric detail, gentle DSLR bokeh, balanced natural skin tone.",
            audience = PromptAudience.BOYS,
            category = PromptCategory.TRADITIONAL_LOOK,
            aspectRatio = "4:5",
            recommendedTool = StudioToolId.COLOR_GRADE,
            previewRes = R.drawable.img_tool_bg_remover_1798568586494,
            accentStyleIndex = 1,
            keywords = listOf("boy", "traditional", "panjabi", "kurta", "heritage", "ethnic"),
        ),
        PromptItem(
            id = "b_casual_style",
            title = "Urban Rooftop Casual Vibe",
            promptText = "Keep the exact face and hairstyle intact. Place a stylish young man wearing an oversized charcoal knit hoodie and clean white sneakers leaning against a glass rooftop rail at blue hour, soft violet city skyline lights blurred behind, authentic candid pose, crisp street-fashion photography lighting.",
            audience = PromptAudience.BOYS,
            category = PromptCategory.CASUAL_STYLE,
            aspectRatio = "4:5",
            recommendedTool = StudioToolId.BG_CHANGER,
            previewRes = R.drawable.img_tool_style_enhance_1798568587347,
            accentStyleIndex = 2,
            keywords = listOf("boy", "casual", "street", "hoodie", "rooftop", "urban"),
        ),
        PromptItem(
            id = "b_wedding",
            title = "Classic Groom Sherwani Portrait",
            promptText = "Maintain authentic facial likeness. Render a refined wedding portrait of a groom wearing a dark ivory and subtle silver-threaded sherwani in a grand hall decorated with warm fairy lights and white florals, soft diffused key light, creamy 85mm bokeh, timeless luxury wedding magazine finish.",
            audience = PromptAudience.BOYS,
            category = PromptCategory.WEDDING,
            aspectRatio = "3:4",
            recommendedTool = StudioToolId.PHOTO_ENHANCER,
            previewRes = R.drawable.img_empty_studio_1798568587981,
            accentStyleIndex = 3,
            keywords = listOf("boy", "wedding", "groom", "sherwani", "royal", "lights"),
        ),
        PromptItem(
            id = "b_nature",
            title = "Misty Highland Trail Explorer",
            promptText = "Keep the subject's real facial features and posture. Frame a serene outdoor portrait of a young man standing beside a mossy pine ridge wrapped in soft morning mist, layered distant mountains illuminated by cool lavender dawn sunlight, crisp natural textures, calm atmospheric depth.",
            audience = PromptAudience.BOYS,
            category = PromptCategory.NATURE,
            aspectRatio = "16:9",
            recommendedTool = StudioToolId.BG_CHANGER,
            previewRes = R.drawable.img_hero_studio_1798568586522,
            accentStyleIndex = 4,
            keywords = listOf("boy", "nature", "mountain", "mist", "outdoor", "morning"),
        ),
        PromptItem(
            id = "b_dslr_photography",
            title = "Crisp 85mm DSLR Street Shot",
            promptText = "Preserve full natural identity and texture. Capture an ultra-sharp DSLR portrait photographed on a full-frame camera with an 85mm f/1.2 prime lens, gentle overcast directional window light, natural skin pores, rich micro-contrast, velvety circular background bokeh, zero artificial smoothing.",
            audience = PromptAudience.BOYS,
            category = PromptCategory.DSLR_PHOTOGRAPHY,
            aspectRatio = "4:5",
            recommendedTool = StudioToolId.PHOTO_ENHANCER,
            previewRes = R.drawable.img_tool_bg_remover_1798568586494,
            accentStyleIndex = 5,
            keywords = listOf("boy", "dslr", "85mm", "bokeh", "sharp", "camera", "portrait"),
        ),
        PromptItem(
            id = "b_couple_portrait",
            title = "Twilight Couple Editorial Walk",
            promptText = "Preserve both natural faces and expressions. Frame an elegant couple walking hand in hand beneath soft glowing string lights along a quiet twilight promenade, coordinated dark indigo and lavender outfits, gentle golden-violet rim light, shallow depth of field, intimate candid cinema composition.",
            audience = PromptAudience.BOYS,
            category = PromptCategory.COUPLE_PORTRAIT,
            aspectRatio = "3:4",
            recommendedTool = StudioToolId.STYLE_EDITOR,
            previewRes = R.drawable.img_tool_style_enhance_1798568587347,
            accentStyleIndex = 0,
            keywords = listOf("boy", "couple", "portrait", "twilight", "romantic", "walk"),
        ),
        PromptItem(
            id = "b_festival_look",
            title = "Festive Lantern Night Elegance",
            promptText = "Retain natural facial identity completely. Dress the subject in a tailored royal violet silk festive kurta with minimal embroidery standing on a glowing terrace filled with warm hanging paper lanterns and soft sparkler bokeh, crisp celebratory atmosphere, balanced rich highlights and deep shadows.",
            audience = PromptAudience.BOYS,
            category = PromptCategory.FESTIVAL_LOOK,
            aspectRatio = "4:5",
            recommendedTool = StudioToolId.PORTRAIT_RELIGHT,
            previewRes = R.drawable.img_empty_studio_1798568587981,
            accentStyleIndex = 1,
            keywords = listOf("boy", "festival", "eid", "lantern", "celebration", "night"),
        ),

        // =========================== GIRLS PROMPTS ===========================
        PromptItem(
            id = "g_cinematic_portrait",
            title = "Lilac Prism Cinematic Portrait",
            promptText = "Keep the exact natural face, eyes, and expression. Create a dramatic high-fashion cinematic portrait illuminated by sculpted electric violet and soft lilac prism rim lights against a velvety obsidian background, delicate lens flare reflection, crisp optical clarity, editorial beauty magazine color grade.",
            audience = PromptAudience.GIRLS,
            category = PromptCategory.CINEMATIC_PORTRAIT,
            aspectRatio = "3:4",
            recommendedTool = StudioToolId.PORTRAIT_RELIGHT,
            previewRes = R.drawable.img_tool_style_enhance_1798568587347,
            accentStyleIndex = 2,
            keywords = listOf("girl", "cinematic", "lilac", "prism", "portrait", "purple", "studio"),
        ),
        PromptItem(
            id = "g_traditional_look",
            title = "Silk Saree Courtyard Grace",
            promptText = "Preserve the subject's authentic likeness completely. Render a graceful portrait wearing a flowing royal amethyst silk saree with delicate gold border accents on a sunlit heritage veranda, soft floating floral petals, warm golden bounce light, crisp saree drape texture, rich natural skin tone.",
            audience = PromptAudience.GIRLS,
            category = PromptCategory.TRADITIONAL_LOOK,
            aspectRatio = "4:5",
            recommendedTool = StudioToolId.COLOR_GRADE,
            previewRes = R.drawable.img_hero_studio_1798568586522,
            accentStyleIndex = 3,
            keywords = listOf("girl", "traditional", "saree", "ethnic", "silk", "heritage"),
        ),
        PromptItem(
            id = "g_casual_style",
            title = "Minimalist Cafe Aesthetic Portrait",
            promptText = "Maintain exact facial identity and natural hair. Style a relaxed daylight portrait of a young woman wearing a crisp lavender linen shirt seated beside a sunlit minimalist cafe window, soft sheer curtains diffusing gentle afternoon light, creamy background bokeh, airy editorial lifestyle grade.",
            audience = PromptAudience.GIRLS,
            category = PromptCategory.CASUAL_STYLE,
            aspectRatio = "4:5",
            recommendedTool = StudioToolId.STYLE_EDITOR,
            previewRes = R.drawable.img_empty_studio_1798568587981,
            accentStyleIndex = 4,
            keywords = listOf("girl", "casual", "cafe", "aesthetic", "lifestyle", "soft"),
        ),
        PromptItem(
            id = "g_wedding",
            title = "Royal Bridal Pearl Glow",
            promptText = "Preserve authentic face and natural grace. Craft a luxury bridal portrait wearing an intricately embroidered champagne-and-lavender lehenga with delicate pearl jewelry, softly lit palace arch backdrop blurred with glowing chandeliers, gentle diffused softbox lighting, refined timeless bridal photography.",
            audience = PromptAudience.GIRLS,
            category = PromptCategory.WEDDING,
            aspectRatio = "3:4",
            recommendedTool = StudioToolId.PHOTO_ENHANCER,
            previewRes = R.drawable.img_tool_bg_remover_1798568586494,
            accentStyleIndex = 5,
            keywords = listOf("girl", "wedding", "bridal", "lehenga", "pearl", "luxury"),
        ),
        PromptItem(
            id = "g_nature",
            title = "Golden Lavender Meadow Breeze",
            promptText = "Keep natural facial likeness unchanged. Place the subject gracefully in a sweeping twilight meadow filled with soft lavender blooms and tall grass, gentle pastel violet and golden-hour horizon sky, soft backlit hair glow, crisp natural lens clarity, serene poetic atmosphere.",
            audience = PromptAudience.GIRLS,
            category = PromptCategory.NATURE,
            aspectRatio = "16:9",
            recommendedTool = StudioToolId.BG_CHANGER,
            previewRes = R.drawable.img_hero_studio_1798568586522,
            accentStyleIndex = 0,
            keywords = listOf("girl", "nature", "lavender", "meadow", "golden hour", "outdoor"),
        ),
        PromptItem(
            id = "g_dslr_photography",
            title = "Natural Window Light DSLR Close-Up",
            promptText = "Preserve authentic facial details and crisp eye catchlights. Shoot a clean close-up DSLR portrait on a 50mm f/1.2 prime lens beside soft directional daylight, velvety shallow background blur, balanced neutral shadows, natural skin texture with refined micro-contrast.",
            audience = PromptAudience.GIRLS,
            category = PromptCategory.DSLR_PHOTOGRAPHY,
            aspectRatio = "4:5",
            recommendedTool = StudioToolId.PHOTO_ENHANCER,
            previewRes = R.drawable.img_tool_style_enhance_1798568587347,
            accentStyleIndex = 1,
            keywords = listOf("girl", "dslr", "50mm", "closeup", "bokeh", "sharp", "natural"),
        ),
        PromptItem(
            id = "g_couple_portrait",
            title = "Evening Garden Couple Silhouette",
            promptText = "Preserve both authentic faces naturally. Create a romantic evening garden portrait of a couple standing under soft violet-lit botanical arches surrounded by warm floating bokeh lights, graceful posing, harmonious soft dark attire, crisp rim light, classic cinematic editorial tone.",
            audience = PromptAudience.GIRLS,
            category = PromptCategory.COUPLE_PORTRAIT,
            aspectRatio = "3:4",
            recommendedTool = StudioToolId.STYLE_EDITOR,
            previewRes = R.drawable.img_empty_studio_1798568587981,
            accentStyleIndex = 2,
            keywords = listOf("girl", "couple", "portrait", "garden", "evening", "romantic"),
        ),
        PromptItem(
            id = "g_festival_look",
            title = "Festive Sparkle Evening Glow",
            promptText = "Retain natural facial features completely. Dress her in a shimmering plum-and-gold festive anarkali gown with soft translucent dupatta, glowing warm decorative string lights cascading behind in silky bokeh, radiant key light, crisp intricate fabric detail, joyful luxury celebration mood.",
            audience = PromptAudience.GIRLS,
            category = PromptCategory.FESTIVAL_LOOK,
            aspectRatio = "4:5",
            recommendedTool = StudioToolId.PORTRAIT_RELIGHT,
            previewRes = R.drawable.img_tool_bg_remover_1798568586494,
            accentStyleIndex = 3,
            keywords = listOf("girl", "festival", "eid", "anarkali", "sparkle", "lights"),
        ),
    )

    val galleryFilterCategories: List<PromptCategory> = PromptCategory.entries

    fun toolById(id: StudioToolId): StudioTool = allTools.first { it.id == id }
}
