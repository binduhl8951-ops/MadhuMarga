package com.example.madhumarga.data.repository

import com.example.madhumarga.data.model.Harvest
import com.example.madhumarga.data.model.Hive
import com.example.madhumarga.data.model.Inspection
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class FirestoreRepository {

    private val db = FirebaseFirestore.getInstance()
    private val hivesCol get() = db.collection("hives")

    // ── Hives ──────────────────────────────────────────────────────────────

    suspend fun getHives(): List<Hive> = runCatching {
        hivesCol.get().await().documents.map { doc ->
            Hive(
                id = doc.id,
                name = doc.getString("name") ?: "",
                location = doc.getString("location") ?: ""
            )
        }
    }.getOrDefault(emptyList())

    suspend fun addHive(hive: Hive) {
        hivesCol.add(mapOf("name" to hive.name, "location" to hive.location)).await()
    }

    // ── Inspections ────────────────────────────────────────────────────────

    suspend fun addInspection(hiveId: String, inspection: Inspection) {
        hivesCol.document(hiveId).collection("inspections").add(
            mapOf(
                "date" to inspection.date,
                "queenSeen" to inspection.queenSeen,
                "pestsSeen" to inspection.pestsSeen,
                "activityLevel" to inspection.activityLevel,
                "honeyFlow" to inspection.honeyFlow
            )
        ).await()
    }

    suspend fun getInspections(hiveId: String): List<Inspection> = runCatching {
        hivesCol.document(hiveId).collection("inspections")
            .orderBy("date", Query.Direction.DESCENDING)
            .get().await().documents.map { doc ->
                Inspection(
                    id = doc.id,
                    date = doc.getString("date") ?: "",
                    queenSeen = doc.getBoolean("queenSeen") ?: false,
                    pestsSeen = doc.getBoolean("pestsSeen") ?: false,
                    activityLevel = doc.getString("activityLevel") ?: "Medium",
                    honeyFlow = doc.getBoolean("honeyFlow") ?: false
                )
            }
    }.getOrDefault(emptyList())

    suspend fun getLatestInspection(hiveId: String): Inspection? = runCatching {
        hivesCol.document(hiveId).collection("inspections")
            .orderBy("date", Query.Direction.DESCENDING)
            .limit(1)
            .get().await().documents.firstOrNull()?.let { doc ->
                Inspection(
                    id = doc.id,
                    date = doc.getString("date") ?: "",
                    queenSeen = doc.getBoolean("queenSeen") ?: false,
                    pestsSeen = doc.getBoolean("pestsSeen") ?: false,
                    activityLevel = doc.getString("activityLevel") ?: "Medium",
                    honeyFlow = doc.getBoolean("honeyFlow") ?: false
                )
            }
    }.getOrNull()

    // ── Harvests ───────────────────────────────────────────────────────────

    suspend fun addHarvest(hiveId: String, harvest: Harvest) {
        hivesCol.document(hiveId).collection("harvests").add(
            mapOf(
                "date" to harvest.date,
                "quantityKg" to harvest.quantityKg
            )
        ).await()
    }

    suspend fun getHarvests(hiveId: String): List<Harvest> = runCatching {
        hivesCol.document(hiveId).collection("harvests")
            .orderBy("date", Query.Direction.DESCENDING)
            .get().await().documents.map { doc ->
                Harvest(
                    id = doc.id,
                    date = doc.getString("date") ?: "",
                    quantityKg = doc.getDouble("quantityKg") ?: 0.0
                )
            }
    }.getOrDefault(emptyList())
}
