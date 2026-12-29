package com.example.data.model

data class Subcategory(
    val id: String,
    val name: String,
    val description: String = ""
)

data class ProductCategory(
    val id: String,
    val name: String,
    val description: String,
    val iconName: String,
    val subcategories: List<Subcategory>,
    val productCount: Int = 0
)

object CategoryData {
    val categories = listOf(
        ProductCategory(
            id = "cat_software",
            name = "Software & Apps",
            description = "Desktop software, Mobile applications, SaaS tools, Plugins and Extensions",
            iconName = "Terminal",
            subcategories = listOf(
                Subcategory("sub_desktop", "Desktop Software"),
                Subcategory("sub_mobile", "Mobile Applications"),
                Subcategory("sub_saas", "SaaS Tools"),
                Subcategory("sub_plugins", "Plugins & Addons"),
                Subcategory("sub_extensions", "Browser Extensions")
            ),
            productCount = 142
        ),
        ProductCategory(
            id = "cat_ai",
            name = "AI & Machine Learning",
            description = "AI agents, AI prompts, Automation tools, Fine-tuned models and Workflow templates",
            iconName = "Psychology",
            subcategories = listOf(
                Subcategory("sub_ai_agents", "Autonomous AI Agents"),
                Subcategory("sub_prompts", "System Prompts & Packs"),
                Subcategory("sub_ai_templates", "AI Automation Workflows"),
                Subcategory("sub_models", "Distributable Models")
            ),
            productCount = 215
        ),
        ProductCategory(
            id = "cat_graphic_design",
            name = "Graphic Design",
            description = "Logos, Brand identity kits, Flyers, Vector illustrations, Social media bundles",
            iconName = "Palette",
            subcategories = listOf(
                Subcategory("sub_branding", "Brand Identity Kits"),
                Subcategory("sub_logos", "Logo Templates"),
                Subcategory("sub_illustrations", "Vector Illustrations"),
                Subcategory("sub_social_media", "Social Media Packs")
            ),
            productCount = 380
        ),
        ProductCategory(
            id = "cat_architecture",
            name = "Architecture & 3D",
            description = "BIM architectural plans, CAD drawings, Blender scenes, 3D models and Textures",
            iconName = "ViewInAr",
            subcategories = listOf(
                Subcategory("sub_arch_plans", "Architectural Plans"),
                Subcategory("sub_bim", "BIM & IFC Projects"),
                Subcategory("sub_3d_models", "3D Models (FBX, OBJ)"),
                Subcategory("sub_blender", "Blender Environments"),
                Subcategory("sub_textures", "PBR Textures & Materials")
            ),
            productCount = 190
        ),
        ProductCategory(
            id = "cat_development",
            name = "Development",
            description = "Full-stack source code, Mobile app templates, API components, UI kits",
            iconName = "Code",
            subcategories = listOf(
                Subcategory("sub_code_templates", "Full-Stack Templates"),
                Subcategory("sub_mobile_code", "Mobile Apps (Android/iOS)"),
                Subcategory("sub_ui_kits", "Figma & Jetpack UI Kits"),
                Subcategory("sub_scripts", "Automation Scripts"),
                Subcategory("sub_apis", "APIs & Microservices")
            ),
            productCount = 310
        ),
        ProductCategory(
            id = "cat_education",
            name = "Education & Books",
            description = "Comprehensive e-books, Masterclasses, Specialized PDF guides, Interactive curricula",
            iconName = "School",
            subcategories = listOf(
                Subcategory("sub_ebooks", "Technical E-Books"),
                Subcategory("sub_courses", "Video Courses"),
                Subcategory("sub_guides", "Cheat Sheets & Guides"),
                Subcategory("sub_resources", "Academic Resources")
            ),
            productCount = 165
        ),
        ProductCategory(
            id = "cat_audio",
            name = "Audio & Music",
            description = "Instrumentals, Afrobeats & Hip-hop stems, SFX sound libraries, DAW project files",
            iconName = "MusicNote",
            subcategories = listOf(
                Subcategory("sub_instrumentals", "Beats & Instrumentals"),
                Subcategory("sub_sfx", "Sound Effects Libraries"),
                Subcategory("sub_samples", "Audio Samples & Packs"),
                Subcategory("sub_daw", "FL Studio & Ableton Projects")
            ),
            productCount = 124
        ),
        ProductCategory(
            id = "cat_video",
            name = "Video & Animation",
            description = "Motion graphics, After Effects templates, Premiere LUTs, Cinematic transitions",
            iconName = "Movie",
            subcategories = listOf(
                Subcategory("sub_video_templates", "Video Templates"),
                Subcategory("sub_motion", "Motion Graphics"),
                Subcategory("sub_luts", "Cinematic LUTs"),
                Subcategory("sub_transitions", "Transitions & Overlays")
            ),
            productCount = 98
        ),
        ProductCategory(
            id = "cat_photography",
            name = "Photography",
            description = "Stock photos, African landscape collections, Lightroom presets, Commercial photography",
            iconName = "PhotoCamera",
            subcategories = listOf(
                Subcategory("sub_lightroom", "Lightroom Presets"),
                Subcategory("sub_stock_photos", "High-Res Stock Photos"),
                Subcategory("sub_collections", "Thematic Collections")
            ),
            productCount = 85
        ),
        ProductCategory(
            id = "cat_business",
            name = "Business & Finance",
            description = "Financial models, Pitch decks, Notion systems, Operations management spreadsheets",
            iconName = "TrendingUp",
            subcategories = listOf(
                Subcategory("sub_excel", "Financial Models (Excel)"),
                Subcategory("sub_pitch_decks", "Investor Pitch Decks"),
                Subcategory("sub_notion", "Notion Operating Systems"),
                Subcategory("sub_legal", "Contract Templates")
            ),
            productCount = 230
        ),
        ProductCategory(
            id = "cat_marketing",
            name = "Marketing & Sales",
            description = "Ad creatives, Funnel blueprints, Email sequences, Influencer kits",
            iconName = "Campaign",
            subcategories = listOf(
                Subcategory("sub_ad_templates", "Ad Templates"),
                Subcategory("sub_email_sequences", "Email Copy Sequences"),
                Subcategory("sub_sales_funnels", "Sales Funnels"),
                Subcategory("sub_social_kits", "Social Media Campaigns")
            ),
            productCount = 112
        )
    )
}
