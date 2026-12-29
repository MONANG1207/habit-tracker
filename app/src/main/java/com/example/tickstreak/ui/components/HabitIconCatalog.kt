package com.example.tickstreak.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.vector.ImageVector

enum class IconCategory(val label: String) {
    ALL("All"),
    FITNESS("Fitness & sports"),
    HEALTH("Health & care"),
    MIND("Mind & sleep"),
    FOOD("Food & drink"),
    WORK("Work & study"),
    HOME("Home & chores"),
    FINANCE("Finance"),
    SOCIAL("Social & fun"),
    TRAVEL("Travel & outdoors"),
    OTHER("Other"),
}

data class HabitIconDef(
    val key: String,
    val label: String,
    val category: IconCategory,
    val icon: ImageVector,
    val keywords: List<String>,
)

object HabitIconCatalog {
    val allIcons: List<HabitIconDef> = listOf(
        // Fitness & sports
        HabitIconDef("fitness_center", "Gym", IconCategory.FITNESS, Icons.Rounded.FitnessCenter, listOf("gym", "weights", "workout", "lift", "strength", "exercise")),
        HabitIconDef("directions_run", "Running", IconCategory.FITNESS, Icons.AutoMirrored.Rounded.DirectionsRun, listOf("run", "jog", "cardio", "sprint", "marathon")),
        HabitIconDef("directions_walk", "Walking", IconCategory.FITNESS, Icons.AutoMirrored.Rounded.DirectionsWalk, listOf("walk", "steps", "stroll")),
        HabitIconDef("directions_bike", "Cycling", IconCategory.FITNESS, Icons.AutoMirrored.Rounded.DirectionsBike, listOf("bike", "cycle", "cycling", "spin")),
        HabitIconDef("pool", "Swimming", IconCategory.FITNESS, Icons.Rounded.Pool, listOf("swim", "pool", "laps")),
        HabitIconDef("self_improvement", "Yoga", IconCategory.FITNESS, Icons.Rounded.SelfImprovement, listOf("yoga", "stretch", "meditate", "pilates")),
        HabitIconDef("sports_basketball", "Basketball", IconCategory.FITNESS, Icons.Rounded.SportsBasketball, listOf("basketball", "hoops", "sport")),
        HabitIconDef("sports_soccer", "Soccer", IconCategory.FITNESS, Icons.Rounded.SportsSoccer, listOf("soccer", "football", "sport")),
        HabitIconDef("sports_tennis", "Tennis", IconCategory.FITNESS, Icons.Rounded.SportsTennis, listOf("tennis", "racket", "sport")),
        HabitIconDef("sports_golf", "Golf", IconCategory.FITNESS, Icons.Rounded.SportsGolf, listOf("golf", "sport")),
        HabitIconDef("sports_martial_arts", "Martial Arts", IconCategory.FITNESS, Icons.Rounded.SportsMartialArts, listOf("karate", "boxing", "martial", "judo")),
        HabitIconDef("sports_gymnastics", "Stretching", IconCategory.FITNESS, Icons.Rounded.SportsGymnastics, listOf("stretch", "gymnastics", "flexibility")),
        HabitIconDef("hiking", "Hiking", IconCategory.FITNESS, Icons.Rounded.Hiking, listOf("hike", "trail", "walk", "mountain")),
        HabitIconDef("rowing", "Rowing", IconCategory.FITNESS, Icons.Rounded.Rowing, listOf("row", "rowing", "erg")),
        HabitIconDef("skateboarding", "Skateboarding", IconCategory.FITNESS, Icons.Rounded.Skateboarding, listOf("skate", "board")),
        HabitIconDef("surfing", "Surfing", IconCategory.FITNESS, Icons.Rounded.Surfing, listOf("surf", "ocean", "waves")),
        HabitIconDef("snowboarding", "Snowboarding", IconCategory.FITNESS, Icons.Rounded.Snowboarding, listOf("snow", "ski", "winter")),
        HabitIconDef("sports_volleyball", "Volleyball", IconCategory.FITNESS, Icons.Rounded.SportsVolleyball, listOf("volleyball", "sport")),

        // Health & care
        HabitIconDef("favorite", "Heart", IconCategory.HEALTH, Icons.Rounded.Favorite, listOf("heart", "health", "cardio", "love")),
        HabitIconDef("monitor_heart", "Heart Rate", IconCategory.HEALTH, Icons.Rounded.MonitorHeart, listOf("pulse", "bpm", "vitals", "health")),
        HabitIconDef("water_drop", "Hydration", IconCategory.HEALTH, Icons.Rounded.WaterDrop, listOf("water", "hydrate", "drink", "skin")),
        HabitIconDef("medication", "Medication", IconCategory.HEALTH, Icons.Rounded.Medication, listOf("pill", "medicine", "vitamins", "supplement")),
        HabitIconDef("medical_services", "Medical", IconCategory.HEALTH, Icons.Rounded.MedicalServices, listOf("doctor", "health", "first aid")),
        HabitIconDef("healing", "Recovery", IconCategory.HEALTH, Icons.Rounded.Healing, listOf("heal", "bandage", "care", "recovery")),
        HabitIconDef("spa", "Skincare", IconCategory.HEALTH, Icons.Rounded.Spa, listOf("skincare", "spa", "relax", "wellness", "facial")),
        HabitIconDef("face", "Face Care", IconCategory.HEALTH, Icons.Rounded.Face, listOf("face", "skin", "grooming", "wash")),
        HabitIconDef("clean_hands", "Wash Hands", IconCategory.HEALTH, Icons.Rounded.CleanHands, listOf("hygiene", "wash", "clean", "hands")),
        HabitIconDef("sanitizer", "Hygiene", IconCategory.HEALTH, Icons.Rounded.Sanitizer, listOf("sanitizer", "clean", "hygiene")),
        HabitIconDef("shower", "Shower", IconCategory.HEALTH, Icons.Rounded.Shower, listOf("shower", "bath", "cold shower", "clean")),
        HabitIconDef("hot_tub", "Sauna", IconCategory.HEALTH, Icons.Rounded.HotTub, listOf("sauna", "bath", "soak", "relax")),
        HabitIconDef("bloodtype", "Blood", IconCategory.HEALTH, Icons.Rounded.Bloodtype, listOf("blood", "health", "test")),
        HabitIconDef("vaccines", "Shots", IconCategory.HEALTH, Icons.Rounded.Vaccines, listOf("vaccine", "injection", "medical")),
        HabitIconDef("smoke_free", "Quit Smoking", IconCategory.HEALTH, Icons.Rounded.SmokeFree, listOf("quit", "smoke", "no smoking", "vape")),
        HabitIconDef("smoking_rooms", "Smoking", IconCategory.HEALTH, Icons.Rounded.SmokingRooms, listOf("smoke", "cigarette", "quit")),

        // Mind & sleep
        HabitIconDef("bedtime", "Sleep", IconCategory.MIND, Icons.Rounded.Bedtime, listOf("sleep", "night", "bed", "rest")),
        HabitIconDef("nights_stay", "Night Routine", IconCategory.MIND, Icons.Rounded.NightsStay, listOf("night", "moon", "wind down", "sleep")),
        HabitIconDef("wb_sunny", "Early Rise", IconCategory.MIND, Icons.Rounded.WbSunny, listOf("morning", "sun", "wake", "early", "rise")),
        HabitIconDef("wb_twilight", "Sunrise", IconCategory.MIND, Icons.Rounded.WbTwilight, listOf("sunrise", "sunset", "dawn", "dusk")),
        HabitIconDef("alarm", "Wake Up", IconCategory.MIND, Icons.Rounded.Alarm, listOf("alarm", "wake", "early", "clock")),
        HabitIconDef("psychology", "Mindfulness", IconCategory.MIND, Icons.Rounded.Psychology, listOf("mind", "brain", "think", "therapy", "focus")),
        HabitIconDef("mood", "Mood", IconCategory.MIND, Icons.Rounded.Mood, listOf("mood", "happy", "smile", "gratitude")),
        HabitIconDef("sentiment_satisfied", "Gratitude", IconCategory.MIND, Icons.Rounded.SentimentSatisfiedAlt, listOf("gratitude", "happy", "smile")),
        HabitIconDef("air", "Breathing", IconCategory.MIND, Icons.Rounded.Air, listOf("breath", "breathing", "meditate", "calm")),
        HabitIconDef("lightbulb", "Ideas", IconCategory.MIND, Icons.Rounded.Lightbulb, listOf("idea", "creative", "think", "learn")),
        HabitIconDef("auto_awesome", "Sparkle", IconCategory.MIND, Icons.Rounded.AutoAwesome, listOf("magic", "affirmation", "shine")),
        HabitIconDef("visibility", "Focus", IconCategory.MIND, Icons.Rounded.Visibility, listOf("focus", "eye", "screen break", "observe")),
        HabitIconDef("hearing", "Listen", IconCategory.MIND, Icons.Rounded.Hearing, listOf("listen", "audio", "mindful")),
        HabitIconDef("phonelink_off", "Digital Detox", IconCategory.MIND, Icons.Rounded.PhonelinkOff, listOf("detox", "no phone", "screen", "offline")),

        // Food & drink
        HabitIconDef("restaurant", "Healthy Meal", IconCategory.FOOD, Icons.Rounded.Restaurant, listOf("eat", "meal", "food", "diet", "nutrition")),
        HabitIconDef("local_dining", "Dining", IconCategory.FOOD, Icons.Rounded.LocalDining, listOf("food", "eat", "meal")),
        HabitIconDef("local_cafe", "Coffee", IconCategory.FOOD, Icons.Rounded.LocalCafe, listOf("coffee", "tea", "caffeine", "cafe")),
        HabitIconDef("emoji_food_beverage", "Tea", IconCategory.FOOD, Icons.Rounded.EmojiFoodBeverage, listOf("tea", "matcha", "herbal", "cup")),
        HabitIconDef("local_bar", "No Alcohol", IconCategory.FOOD, Icons.Rounded.LocalBar, listOf("alcohol", "drink", "quit", "bar")),
        HabitIconDef("no_drinks", "Drink Free", IconCategory.FOOD, Icons.Rounded.NoDrinks, listOf("sober", "no alcohol", "quit", "drink")),
        HabitIconDef("no_food", "Fasting", IconCategory.FOOD, Icons.Rounded.NoFood, listOf("fast", "fasting", "no junk", "diet")),
        HabitIconDef("fastfood", "Junk Food", IconCategory.FOOD, Icons.Rounded.Fastfood, listOf("fastfood", "junk", "cheat", "quit")),
        HabitIconDef("breakfast_dining", "Breakfast", IconCategory.FOOD, Icons.Rounded.BreakfastDining, listOf("breakfast", "morning", "meal")),
        HabitIconDef("lunch_dining", "Lunch", IconCategory.FOOD, Icons.Rounded.LunchDining, listOf("lunch", "meal")),
        HabitIconDef("dinner_dining", "Dinner", IconCategory.FOOD, Icons.Rounded.DinnerDining, listOf("dinner", "meal")),
        HabitIconDef("bakery_dining", "Baking", IconCategory.FOOD, Icons.Rounded.BakeryDining, listOf("bread", "sugar", "bakery", "sweets")),
        HabitIconDef("icecream", "No Sugar", IconCategory.FOOD, Icons.Rounded.Icecream, listOf("sugar", "dessert", "ice cream", "quit")),
        HabitIconDef("soup_kitchen", "Cooking", IconCategory.FOOD, Icons.Rounded.SoupKitchen, listOf("cook", "meal prep", "soup", "homemade")),
        HabitIconDef("rice_bowl", "Balanced Bowl", IconCategory.FOOD, Icons.Rounded.RiceBowl, listOf("rice", "bowl", "healthy", "food")),
        HabitIconDef("blender", "Smoothie", IconCategory.FOOD, Icons.Rounded.Blender, listOf("smoothie", "shake", "protein", "juice")),
        HabitIconDef("eco", "Plant Based", IconCategory.FOOD, Icons.Rounded.Eco, listOf("vegan", "salad", "veggie", "green", "plant")),

        // Work & study
        HabitIconDef("work", "Work", IconCategory.WORK, Icons.Rounded.Work, listOf("work", "job", "office", "career")),
        HabitIconDef("laptop", "Deep Work", IconCategory.WORK, Icons.Rounded.Laptop, listOf("laptop", "computer", "work", "remote")),
        HabitIconDef("code", "Coding", IconCategory.WORK, Icons.Rounded.Code, listOf("code", "program", "dev", "software", "data")),
        HabitIconDef("terminal", "Terminal", IconCategory.WORK, Icons.Rounded.Terminal, listOf("cli", "tech", "code", "script")),
        HabitIconDef("menu_book", "Reading", IconCategory.WORK, Icons.AutoMirrored.Rounded.MenuBook, listOf("read", "book", "pages", "study")),
        HabitIconDef("auto_stories", "Literature", IconCategory.WORK, Icons.Rounded.AutoStories, listOf("read", "story", "book", "novel")),
        HabitIconDef("school", "Study", IconCategory.WORK, Icons.Rounded.School, listOf("study", "learn", "course", "class", "exam")),
        HabitIconDef("edit_note", "Journaling", IconCategory.WORK, Icons.Rounded.EditNote, listOf("write", "journal", "notes", "diary")),
        HabitIconDef("edit", "Writing", IconCategory.WORK, Icons.Rounded.Edit, listOf("write", "essay", "blog", "draft")),
        HabitIconDef("draw", "Sketching", IconCategory.WORK, Icons.Rounded.Draw, listOf("draw", "art", "sketch", "design")),
        HabitIconDef("calculate", "Math", IconCategory.WORK, Icons.Rounded.Calculate, listOf("math", "numbers", "data", "finance")),
        HabitIconDef("science", "Science", IconCategory.WORK, Icons.Rounded.Science, listOf("science", "lab", "research", "experiment")),
        HabitIconDef("translate", "Languages", IconCategory.WORK, Icons.Rounded.Translate, listOf("language", "spanish", "french", "vocab")),
        HabitIconDef("headphones", "Podcast / Audio", IconCategory.WORK, Icons.Rounded.Headphones, listOf("podcast", "audiobook", "listen")),
        HabitIconDef("checklist", "Plan Day", IconCategory.WORK, Icons.Rounded.Checklist, listOf("todo", "plan", "tasks", "checklist")),
        HabitIconDef("assignment", "Tasks", IconCategory.WORK, Icons.AutoMirrored.Rounded.Assignment, listOf("task", "homework", "report")),

        // Home & chores
        HabitIconDef("home", "Home", IconCategory.HOME, Icons.Rounded.Home, listOf("home", "house", "chore")),
        HabitIconDef("cleaning_services", "Cleaning", IconCategory.HOME, Icons.Rounded.CleaningServices, listOf("clean", "tidy", "sweep", "vacuum")),
        HabitIconDef("local_laundry_service", "Laundry", IconCategory.HOME, Icons.Rounded.LocalLaundryService, listOf("laundry", "wash", "clothes")),
        HabitIconDef("dry_cleaning", "Fold Clothes", IconCategory.HOME, Icons.Rounded.DryCleaning, listOf("clothes", "closet", "organize")),
        HabitIconDef("bed", "Make Bed", IconCategory.HOME, Icons.Rounded.Bed, listOf("bed", "make bed", "morning", "room")),
        HabitIconDef("kitchen", "Kitchen", IconCategory.HOME, Icons.Rounded.Kitchen, listOf("dishes", "fridge", "kitchen")),
        HabitIconDef("delete_sweep", "Declutter", IconCategory.HOME, Icons.Rounded.DeleteSweep, listOf("trash", "declutter", "clean")),
        HabitIconDef("recycling", "Recycle", IconCategory.HOME, Icons.Rounded.Recycling, listOf("recycle", "eco", "trash")),
        HabitIconDef("local_florist", "Water Plants", IconCategory.HOME, Icons.Rounded.LocalFlorist, listOf("plant", "flower", "garden", "water")),
        HabitIconDef("yard", "Gardening", IconCategory.HOME, Icons.Rounded.Yard, listOf("yard", "garden", "lawn")),
        HabitIconDef("pets", "Pet Care", IconCategory.HOME, Icons.Rounded.Pets, listOf("dog", "cat", "pet", "walk")),
        HabitIconDef("build", "Fix / DIY", IconCategory.HOME, Icons.Rounded.Build, listOf("fix", "repair", "tools", "diy")),
        HabitIconDef("shopping_cart", "Groceries", IconCategory.HOME, Icons.Rounded.ShoppingCart, listOf("shop", "groceries", "errands")),

        // Finance
        HabitIconDef("savings", "Savings", IconCategory.FINANCE, Icons.Rounded.Savings, listOf("save", "money", "piggy", "budget")),
        HabitIconDef("attach_money", "Budget", IconCategory.FINANCE, Icons.Rounded.AttachMoney, listOf("money", "dollar", "spend", "no spend")),
        HabitIconDef("account_balance", "Investing", IconCategory.FINANCE, Icons.Rounded.AccountBalance, listOf("bank", "invest", "stocks", "wealth")),
        HabitIconDef("account_balance_wallet", "Expenses", IconCategory.FINANCE, Icons.Rounded.AccountBalanceWallet, listOf("wallet", "expense", "track")),
        HabitIconDef("credit_card", "No Impulse Buy", IconCategory.FINANCE, Icons.Rounded.CreditCard, listOf("card", "spend", "shopping")),
        HabitIconDef("receipt", "Log Receipts", IconCategory.FINANCE, Icons.Rounded.Receipt, listOf("receipt", "tax", "ledger")),
        HabitIconDef("trending_up", "Net Worth", IconCategory.FINANCE, Icons.AutoMirrored.Rounded.TrendingUp, listOf("growth", "stocks", "chart")),
        HabitIconDef("pie_chart", "Allocation", IconCategory.FINANCE, Icons.Rounded.PieChart, listOf("budget", "pie", "stats")),

        // Social & fun
        HabitIconDef("groups", "Community", IconCategory.SOCIAL, Icons.Rounded.Groups, listOf("friends", "social", "club", "team")),
        HabitIconDef("call", "Call Family", IconCategory.SOCIAL, Icons.Rounded.Call, listOf("call", "phone", "family", "mom", "dad")),
        HabitIconDef("chat", "Message", IconCategory.SOCIAL, Icons.AutoMirrored.Rounded.Chat, listOf("chat", "text", "connect", "friend")),
        HabitIconDef("volunteer_activism", "Kindness", IconCategory.SOCIAL, Icons.Rounded.VolunteerActivism, listOf("kind", "charity", "volunteer", "help")),
        HabitIconDef("celebration", "Celebrate", IconCategory.SOCIAL, Icons.Rounded.Celebration, listOf("party", "fun", "celebrate")),
        HabitIconDef("sports_esports", "Gaming", IconCategory.SOCIAL, Icons.Rounded.SportsEsports, listOf("game", "gaming", "console", "quit")),
        HabitIconDef("music_note", "Music", IconCategory.SOCIAL, Icons.Rounded.MusicNote, listOf("music", "practice", "song", "sing")),
        HabitIconDef("piano", "Instrument", IconCategory.SOCIAL, Icons.Rounded.Piano, listOf("piano", "guitar", "instrument", "practice")),
        HabitIconDef("palette", "Painting", IconCategory.SOCIAL, Icons.Rounded.Palette, listOf("paint", "art", "color", "creative")),
        HabitIconDef("photo_camera", "Photography", IconCategory.SOCIAL, Icons.Rounded.PhotoCamera, listOf("photo", "camera", "picture")),
        HabitIconDef("movie", "Movies", IconCategory.SOCIAL, Icons.Rounded.Movie, listOf("movie", "film", "watch")),
        HabitIconDef("tv_off", "No TV", IconCategory.SOCIAL, Icons.Rounded.TvOff, listOf("tv", "screen", "quit")),

        // Travel & outdoors
        HabitIconDef("explore", "Explore", IconCategory.TRAVEL, Icons.Rounded.Explore, listOf("explore", "adventure", "compass")),
        HabitIconDef("park", "Outdoors", IconCategory.TRAVEL, Icons.Rounded.Park, listOf("park", "nature", "outside", "sunlight")),
        HabitIconDef("forest", "Nature", IconCategory.TRAVEL, Icons.Rounded.Forest, listOf("trees", "forest", "nature")),
        HabitIconDef("terrain", "Mountains", IconCategory.TRAVEL, Icons.Rounded.Terrain, listOf("mountain", "climb", "hike")),
        HabitIconDef("beach_access", "Beach", IconCategory.TRAVEL, Icons.Rounded.BeachAccess, listOf("beach", "sun", "vacation")),
        HabitIconDef("flight", "Travel", IconCategory.TRAVEL, Icons.Rounded.Flight, listOf("flight", "trip", "travel")),
        HabitIconDef("directions_car", "Drive", IconCategory.TRAVEL, Icons.Rounded.DirectionsCar, listOf("car", "drive", "commute")),
        HabitIconDef("map", "Map", IconCategory.TRAVEL, Icons.Rounded.Map, listOf("map", "route", "walk")),

        // Other
        HabitIconDef("star", "Star", IconCategory.OTHER, Icons.Rounded.Star, listOf("star", "goal", "priority")),
        HabitIconDef("bolt", "Energy", IconCategory.OTHER, Icons.Rounded.Bolt, listOf("bolt", "energy", "streak", "power")),
        HabitIconDef("whatshot", "Fire", IconCategory.OTHER, Icons.Rounded.Whatshot, listOf("fire", "flame", "streak", "hot")),
        HabitIconDef("flag", "Milestone", IconCategory.OTHER, Icons.Rounded.Flag, listOf("flag", "goal", "start")),
        HabitIconDef("check_circle", "Check", IconCategory.OTHER, Icons.Rounded.CheckCircle, listOf("check", "done", "habit")),
        HabitIconDef("timer", "Timer", IconCategory.OTHER, Icons.Rounded.Timer, listOf("timer", "pomodoro", "minutes")),
        HabitIconDef("hourglass_empty", "Patience", IconCategory.OTHER, Icons.Rounded.HourglassEmpty, listOf("time", "wait", "fast")),
        HabitIconDef("rocket_launch", "Launch", IconCategory.OTHER, Icons.Rounded.RocketLaunch, listOf("rocket", "boost", "goal")),
        HabitIconDef("emoji_events", "Trophy", IconCategory.OTHER, Icons.Rounded.EmojiEvents, listOf("trophy", "win", "reward")),
        HabitIconDef("shield", "Shield", IconCategory.OTHER, Icons.Rounded.Shield, listOf("protect", "quit", "discipline")),
        HabitIconDef("lock", "Lock", IconCategory.OTHER, Icons.Rounded.Lock, listOf("lock", "focus", "block")),
        HabitIconDef("notifications", "Remind", IconCategory.OTHER, Icons.Rounded.Notifications, listOf("bell", "alert", "remind")),
    )

    private val byKey: Map<String, HabitIconDef> = allIcons.associateBy { it.key }

    fun resolve(key: String): ImageVector = byKey[key]?.icon ?: Icons.Rounded.CheckCircle

    fun labelFor(key: String): String = byKey[key]?.label ?: "Habit"
}
