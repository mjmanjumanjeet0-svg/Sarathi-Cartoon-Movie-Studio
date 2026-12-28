package com.sarathi.cartoonstudio

data class ContinuityIssue(
    val severity: String,
    val shotId: String,
    val message: String
)

/**
 * शुरुआती adjacent-shot continuity review.
 * Warning रचनात्मक बदलाव को गलत नहीं बताती; केवल user review माँगती है।
 */
object ShotContinuityAudit {
    fun inspect(scene: StudioScene): List<ContinuityIssue> {
        val issues = mutableListOf<ContinuityIssue>()
        val ordered = scene.shots.sortedBy { it.order }

        val duplicateIds = ordered.groupBy { it.id }.filterValues { it.size > 1 }.keys
        duplicateIds.forEach { id ->
            issues += ContinuityIssue("ERROR", id, "Duplicate shot ID.")
        }

        ordered.zipWithNext().forEach { (before, after) ->
            if (before.locationId != null && after.locationId != null &&
                before.locationId != after.locationId) {
                issues += ContinuityIssue(
                    "REVIEW", after.id,
                    "Location changed between adjacent shots; confirm it is intentional."
                )
            }

            before.characterIds.intersect(after.characterIds.toSet()).forEach { characterId ->
                val oldClothes = before.clothingByCharacter[characterId]
                val newClothes = after.clothingByCharacter[characterId]
                if (oldClothes != null && newClothes != null && oldClothes != newClothes) {
                    issues += ContinuityIssue(
                        "REVIEW", after.id,
                        "Clothing changed for $characterId; confirm the story reason."
                    )
                }
            }

            val removedProps = before.propIds.toSet() - after.propIds.toSet()
            if (removedProps.isNotEmpty()) {
                issues += ContinuityIssue(
                    "REVIEW", after.id,
                    "Props disappeared: ${removedProps.joinToString()}. Confirm the change."
                )
            }
        }
        return issues
    }
}
