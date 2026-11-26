package com.example.campuslostfound

import com.example.campuslostfound.model.DemoItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ItemFilterAndMatchingTest {

    private val sampleLostItems = listOf(
        DemoItem(
            name = "Blue Backpack",
            location = "Library",
            date = "2026-11-20",
            description = "Dell laptop inside blue Nike bag",
            owner = "Alex",
            contact = "alex@campus.edu",
            documentId = "1"
        ),
        DemoItem(
            name = "Black iPhone 14",
            location = "Science Block",
            date = "2026-11-21",
            description = "Black case with cracked screen protector",
            owner = "Sarah",
            contact = "sarah@campus.edu",
            documentId = "2"
        )
    )

    private val sampleFoundItems = listOf(
        DemoItem(
            name = "Black iPhone",
            location = "Cafeteria",
            date = "2026-11-21",
            description = "Found near table 4",
            owner = "Campus Security",
            contact = "security@campus.edu",
            documentId = "3"
        )
    )

    @Test
    fun testSearchFilteringByKeyword() {
        val query = "Backpack"
        val filtered = sampleLostItems.filter { item ->
            item.name.contains(query, ignoreCase = true) ||
                    item.description.contains(query, ignoreCase = true)
        }

        assertEquals(1, filtered.size)
        assertEquals("Blue Backpack", filtered.first().name)
    }

    @Test
    fun testItemMatchingAlgorithm() {
        val lostItem = sampleLostItems[1]
        val potentialMatch = sampleFoundItems.find { found ->
            lostItem.name.contains(found.name, ignoreCase = true) ||
                    found.name.contains(lostItem.name, ignoreCase = true)
        }

        assertNotNull(potentialMatch)
        assertEquals("Black iPhone", potentialMatch?.name)
        assertEquals("Cafeteria", potentialMatch?.location)
    }
}
