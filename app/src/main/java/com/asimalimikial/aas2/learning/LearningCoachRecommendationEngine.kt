package com.asimalimikial.aas2.learning

import com.asimalimikial.aas2.content.ActivityDefinition
import com.asimalimikial.aas2.content.SkillDefinition
import com.asimalimikial.aas2.data.LearningAttemptEntity

/** A transparent, learner-scoped next-step suggestion derived only from reviewed local data. */
object LearningCoachRecommendationEngine {
    enum class Action {
        REVIEW_MISSED_ACTIVITY,
        REVIEW_DUE_SKILL,
        START_UNSEEN_SKILL,
        PRACTICE_DEVELOPING_SKILL
    }

    data class Recommendation(
        val skillId: String,
        val action: Action,
        val activityId: String
    )

    /**
     * Priority: activities missed twice → due skill reviews → unseen skills → lowest-accuracy
     * non-mastered skills. The result is deterministic and never compares siblings.
     */
    fun recommend(
        learnerId: String,
        contentPackId: String,
        skills: List<SkillDefinition>,
        activities: List<ActivityDefinition>,
        attempts: List<LearningAttemptEntity>,
        nowEpochMillis: Long
    ): Recommendation? {
        require(learnerId.isNotBlank()) { "learnerId must not be blank" }
        require(contentPackId.isNotBlank()) { "contentPackId must not be blank" }

        val eligibleSkills = skills.filter { skill ->
            activities.any { it.language == "en" && it.skillId == skill.skillId }
        }
        if (eligibleSkills.isEmpty()) return null

        val learnerAttempts = attempts.filter {
            it.learnerId == learnerId && it.contentPackId == contentPackId && it.isCorrect != null
        }
        val englishActivities = activities.filter { it.language == "en" }
        val activitiesBySkill = englishActivities.groupBy { it.skillId }

        val missed = ReviewQueueCalculator.activitiesNeedingReview(
            learnerId = learnerId,
            contentPackId = contentPackId,
            activities = englishActivities,
            attempts = learnerAttempts
        )
        missed.firstOrNull()?.let { activity ->
            return Recommendation(
                skillId = activity.skillId,
                action = Action.REVIEW_MISSED_ACTIVITY,
                activityId = activity.activityId
            )
        }

        val dueSkill = eligibleSkills.mapNotNull { skill ->
            val schedule = SpacedReviewScheduler.scheduleForSkill(
                learnerId = learnerId,
                skillId = skill.skillId,
                attempts = learnerAttempts,
                nowEpochMillis = nowEpochMillis
            ) ?: return@mapNotNull null
            if (schedule.nextReviewAtEpochMillis <= nowEpochMillis) skill to schedule else null
        }.minWithOrNull(
            compareBy<Pair<SkillDefinition, SpacedReviewScheduler.Schedule>> { it.second.nextReviewAtEpochMillis }
                .thenBy { eligibleSkills.indexOf(it.first) }
        )
        if (dueSkill != null) {
            val activity = leastPracticedActivity(
                dueSkill.first.skillId,
                activitiesBySkill,
                learnerAttempts
            ) ?: return null
            return Recommendation(
                skillId = dueSkill.first.skillId,
                action = Action.REVIEW_DUE_SKILL,
                activityId = activity.activityId
            )
        }

        val unseenSkill = eligibleSkills.firstOrNull { skill ->
            learnerAttempts.none { it.skillId == skill.skillId }
        }
        if (unseenSkill != null) {
            val activity = activitiesBySkill[unseenSkill.skillId]?.firstOrNull() ?: return null
            return Recommendation(
                skillId = unseenSkill.skillId,
                action = Action.START_UNSEEN_SKILL,
                activityId = activity.activityId
            )
        }

        val developingSkill = eligibleSkills.mapNotNull { skill ->
            val progress = LearnerProgressCalculator.summarize(
                learnerId = learnerId,
                skillId = skill.skillId,
                attempts = learnerAttempts
            )
            if (progress.masteryLevel == MasteryLevel.MASTERED) null else skill to progress
        }.minWithOrNull(
            compareBy<Pair<SkillDefinition, SkillProgressSnapshot>> { it.second.accuracyPercent }
                .thenBy { eligibleSkills.indexOf(it.first) }
        ) ?: return null

        val activity = leastPracticedActivity(
            developingSkill.first.skillId,
            activitiesBySkill,
            learnerAttempts
        ) ?: return null
        return Recommendation(
            skillId = developingSkill.first.skillId,
            action = Action.PRACTICE_DEVELOPING_SKILL,
            activityId = activity.activityId
        )
    }

    private fun leastPracticedActivity(
        skillId: String,
        activitiesBySkill: Map<String, List<ActivityDefinition>>,
        attempts: List<LearningAttemptEntity>
    ): ActivityDefinition? {
        val activityAttempts = attempts.groupingBy { it.activityId }.eachCount()
        return activitiesBySkill[skillId]
            ?.withIndex()
            ?.minWithOrNull(
                compareBy<IndexedValue<ActivityDefinition>> { activityAttempts[it.value.activityId] ?: 0 }
                    .thenBy { it.index }
            )
            ?.value
    }
}
