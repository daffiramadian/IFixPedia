package com.ifixpedia.app.data

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.Serializable

@Serializable
data class ConnectionTest(
    val id: Long,
    val message: String
)

suspend fun testSupabaseConnection(
    supabase: SupabaseClient
): String {
    val result = supabase
        .from("connection_test")
        .select ()
        .decodeList<ConnectionTest>()

    return result.firstOrNull()?.message
        ?: "Terhubung, tetapi data tes kosong"
}
