package com.planto.domain.recurrence

import java.io.Serializable

data class Recurrence(
	val rule: RepetitionRule,
	val missedPolicy: MissedPolicy = MissedPolicy.SKIP
) : Serializable
