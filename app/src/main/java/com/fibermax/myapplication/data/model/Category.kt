package com.fibermax.myapplication.data.model

enum class Category(val displayName: String, val icon: String) {
    FOOD("Food", "restaurant"),
    TRAVEL("Travel", "flight"),
    SHOPPING("Shopping", "shopping_bag"),
    BILLS("Bills", "receipt_long"),
    ENTERTAINMENT("Entertainment", "movie"),
    HEALTH("Health", "local_hospital"),
    EDUCATION("Education", "school"),
    GROCERIES("Groceries", "local_grocery_store"),
    RENT("Rent", "home"),
    OTHER("Other", "more_horiz")
}
