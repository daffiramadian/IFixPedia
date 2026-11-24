package com.ifixpedia.app.core.notification

import com.ifixpedia.app.feature.service_order.domain.model.AppNotificationItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationPolicyTest {

    private fun sampleChatNotif(
        id: String = "notif-1",
        chatId: String? = "room-101",
        category: String = "chat",
        relatedEntityType: String? = "chat",
        isRead: Boolean = false
    ) = AppNotificationItem(
        id = id,
        category = category,
        title = "Pesan baru dari Teknisi",
        body = "Laptop sudah bisa diambil.",
        relatedEntityType = relatedEntityType,
        relatedEntityId = chatId,
        isRead = isRead
    )

    @Test
    fun `isChatNotification and extractChatIdToOpen identify chat notifications safely`() {
        assertTrue(isChatNotification(sampleChatNotif()))
        assertEquals("room-101", extractChatIdToOpen(sampleChatNotif()))

        val entityOnlyChat = sampleChatNotif(category = "pesan", relatedEntityType = "chat")
        assertTrue(isChatNotification(entityOnlyChat))
        assertEquals("room-101", extractChatIdToOpen(entityOnlyChat))

        val blankIdChat = sampleChatNotif(chatId = "  ")
        assertNull(extractChatIdToOpen(blankIdChat))

        val orderNotif = sampleChatNotif(category = "servis", relatedEntityType = "service_request")
        assertFalse(isChatNotification(orderNotif))
        assertNull(extractChatIdToOpen(orderNotif))
    }

    @Test
    fun `shouldShowSystemNotification suppresses seen read disabled and active foreground chat`() {
        val item = sampleChatNotif()

        assertFalse(
            shouldShowSystemNotification(
                item = item,
                seenIds = setOf("notif-1"),
                activeChatId = null,
                isAppInForeground = false,
                notificationsEnabled = true
            )
        )
        assertFalse(
            shouldShowSystemNotification(
                item = sampleChatNotif(isRead = true),
                seenIds = emptySet(),
                activeChatId = null,
                isAppInForeground = false,
                notificationsEnabled = true
            )
        )
        assertFalse(
            shouldShowSystemNotification(
                item = item,
                seenIds = emptySet(),
                activeChatId = null,
                isAppInForeground = false,
                notificationsEnabled = false
            )
        )
        assertFalse(
            shouldShowSystemNotification(
                item = item,
                seenIds = emptySet(),
                activeChatId = "room-101",
                isAppInForeground = true,
                notificationsEnabled = true
            )
        )
    }

    @Test
    fun `shouldShowSystemNotification allows background other room and non-chat notifications`() {
        val chatItem = sampleChatNotif()
        assertTrue(
            shouldShowSystemNotification(
                item = chatItem,
                seenIds = emptySet(),
                activeChatId = "room-101",
                isAppInForeground = false,
                notificationsEnabled = true
            )
        )
        assertTrue(
            shouldShowSystemNotification(
                item = chatItem,
                seenIds = emptySet(),
                activeChatId = "room-202",
                isAppInForeground = true,
                notificationsEnabled = true
            )
        )

        val priceOfferNotif = sampleChatNotif(
            id = "notif-2",
            category = "servis",
            relatedEntityType = "service_request",
            chatId = "room-101"
        )
        assertTrue(
            shouldShowSystemNotification(
                item = priceOfferNotif,
                seenIds = emptySet(),
                activeChatId = "room-101",
                isAppInForeground = true,
                notificationsEnabled = true
            )
        )
    }
}
