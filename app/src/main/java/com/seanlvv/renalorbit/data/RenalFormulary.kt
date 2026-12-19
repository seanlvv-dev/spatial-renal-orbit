package com.seanlvv.renalorbit.data

/** The action a clinician should consider for the current renal band. */
enum class RenalAction(val label: String, val shortLabel: String) {
    ROUTINE("常规剂量", "常规"),
    REVIEW("核对并调整", "调整"),
    REDUCE("减量或延长间隔", "减量"),
    AVOID("避免使用", "避免"),
}

/**
 * A renal rule is selected when eGFR is strictly below [belowEgfr].
 * Rules are stored from the lowest threshold upward and the first match wins.
 */
data class RenalRule(
    val belowEgfr: Double,
    val action: RenalAction,
    val dose: String,
    val caution: String,
)

data class RenalDrug(
    val name: String,
    val generic: String,
    val category: String,
    val usualAdultDose: String,
    val dialyzable: String,
    val rules: List<RenalRule>,
)

data class RenalAssessment(
    val drug: RenalDrug,
    val egfr: Double,
    val action: RenalAction,
    val recommendation: String,
    val caution: String,
)

enum class RenalBand(val label: String, val rangeText: String) {
    G1_G2("肾功能正常或轻度下降", "eGFR ≥ 90"),
    G3A("轻度至中度下降", "eGFR 60–89"),
    G3B("中重度下降", "eGFR 30–59"),
    G4("重度下降", "eGFR 15–29"),
    G5("肾衰竭", "eGFR < 15"),
}

object RenalFormulary {
    const val MIN_EGFR = 5.0
    const val MAX_EGFR = 120.0

    fun bandFor(egfr: Double): RenalBand = when {
        egfr >= 90.0 -> RenalBand.G1_G2
        egfr >= 60.0 -> RenalBand.G3A
        egfr >= 30.0 -> RenalBand.G3B
        egfr >= 15.0 -> RenalBand.G4
        else -> RenalBand.G5
    }

    fun clampEgfr(value: Double): Double = value.coerceIn(MIN_EGFR, MAX_EGFR)

    fun assess(drug: RenalDrug, egfr: Double): RenalAssessment {
        val safeEgfr = clampEgfr(egfr)
        val match = drug.rules.firstOrNull { safeEgfr < it.belowEgfr }
        return if (match == null) {
            RenalAssessment(
                drug = drug,
                egfr = safeEgfr,
                action = RenalAction.ROUTINE,
                recommendation = drug.usualAdultDose,
                caution = "按常规成人剂量起始；仍需结合适应证、体重、肝功能及其他合并用药复核。",
            )
        } else {
            RenalAssessment(
                drug = drug,
                egfr = safeEgfr,
                action = match.action,
                recommendation = match.dose,
                caution = match.caution,
            )
        }
    }

    fun search(query: String): List<RenalDrug> {
        val q = query.trim()
        if (q.isEmpty()) return drugs
        return drugs.filter {
            it.name.contains(q, ignoreCase = true) ||
                it.generic.contains(q, ignoreCase = true) ||
                it.category.contains(q, ignoreCase = true)
        }
    }

    fun findByGeneric(generic: String): RenalDrug? =
        drugs.firstOrNull { it.generic.equals(generic.trim(), ignoreCase = true) }

    /**
     * Educational, simplified adult outpatient rules. They intentionally do not cover
     * every indication, weight/age criterion, loading dose, dialysis schedule or interaction.
     * Always verify against the current local formulary and product label before prescribing.
     */
    val drugs: List<RenalDrug> = listOf(
        RenalDrug(
            name = "二甲双胍",
            generic = "Metformin",
            category = "降糖 · 双胍类",
            usualAdultDose = "500 mg 每日 1–2 次，随餐；按耐受性缓慢加量",
            dialyzable = "可透析清除；造影或急性肾损伤时需重新评估",
            rules = listOf(
                RenalRule(
                    belowEgfr = 30.0,
                    action = RenalAction.AVOID,
                    dose = "eGFR < 30：禁用",
                    caution = "乳酸酸中毒风险显著升高；急性肾损伤、缺氧或脓毒症时也应暂停。",
                ),
                RenalRule(
                    belowEgfr = 45.0,
                    action = RenalAction.REVIEW,
                    dose = "eGFR 30–44：不建议新起始；已使用者获益明确时可考虑减量并密切监测",
                    caution = "建议最大约 1000 mg/日，减少为每日 2 次；至少每 3–6 个月复核肾功能。",
                ),
            ),
        ),
        RenalDrug(
            name = "利伐沙班",
            generic = "Rivaroxaban",
            category = "抗凝 · Xa 因子抑制剂",
            usualAdultDose = "剂量依适应证差异大；房颤常用 20 mg 每日 1 次，随晚餐",
            dialyzable = "血浆蛋白结合高，透析通常不能有效清除",
            rules = listOf(
                RenalRule(
                    belowEgfr = 15.0,
                    action = RenalAction.AVOID,
                    dose = "eGFR < 15：避免使用",
                    caution = "终末期肾病抗凝方案应由专科医生权衡出血与血栓风险。",
                ),
                RenalRule(
                    belowEgfr = 50.0,
                    action = RenalAction.REDUCE,
                    dose = "eGFR 15–49：房颤/静脉血栓适应证常需减至 15 mg 每日 1 次，随餐",
                    caution = "不同适应证阈值不同；必须结合说明书、体重、出血风险及联合抗血小板药复核。",
                ),
            ),
        ),
        RenalDrug(
            name = "阿哌沙班",
            generic = "Apixaban",
            category = "抗凝 · Xa 因子抑制剂",
            usualAdultDose = "房颤常用 5 mg 每日 2 次；符合年龄/体重/肌酐三项中两项时减量",
            dialyzable = "透析清除比例有限；ESRD 仅在特定适应证下谨慎使用",
            rules = listOf(
                RenalRule(
                    belowEgfr = 15.0,
                    action = RenalAction.AVOID,
                    dose = "eGFR < 15：一般避免；透析患者需专科个体化评估",
                    caution = "需同时核对年龄、体重、血清肌酐及适应证；不可仅凭单一 eGFR 决定。",
                ),
                RenalRule(
                    belowEgfr = 30.0,
                    action = RenalAction.REDUCE,
                    dose = "eGFR 15–29：房颤通常 2.5 mg 每日 2 次",
                    caution = "确认其余减量标准与相互作用；若原本已因年龄/体重/肌酐减量，不应重复减量。",
                ),
            ),
        ),
        RenalDrug(
            name = "达比加群",
            generic = "Dabigatran",
            category = "抗凝 · 直接凝血酶抑制剂",
            usualAdultDose = "房颤常用 150 mg 每日 2 次；依地区与患者因素调整",
            dialyzable = "可部分透析清除；过量或严重出血时可考虑",
            rules = listOf(
                RenalRule(
                    belowEgfr = 15.0,
                    action = RenalAction.AVOID,
                    dose = "eGFR < 15：禁用/避免",
                    caution = "透析患者通常不推荐；若发生出血需紧急评估逆转策略。",
                ),
                RenalRule(
                    belowEgfr = 30.0,
                    action = RenalAction.REDUCE,
                    dose = "eGFR 15–29：房颤通常 75 mg 每日 2 次（依批准适应证）",
                    caution = "高龄、低体重或合用 P-gp 抑制剂时出血风险更高，需专科复核。",
                ),
            ),
        ),
        RenalDrug(
            name = "依诺肝素",
            generic = "Enoxaparin",
            category = "抗凝 · 低分子肝素",
            usualAdultDose = "治疗剂量 1 mg/kg 每 12 小时皮下；预防剂量依手术/内科场景",
            dialyzable = "清除有限；严重肾衰需监测抗 Xa 活性",
            rules = listOf(
                RenalRule(
                    belowEgfr = 15.0,
                    action = RenalAction.AVOID,
                    dose = "eGFR < 15：避免常规治疗剂量；仅在明确指征且可监测抗 Xa 时个体化",
                    caution = "蓄积与出血风险高；必须由血液/肾内科或经验丰富的药师决定。",
                ),
                RenalRule(
                    belowEgfr = 30.0,
                    action = RenalAction.REDUCE,
                    dose = "eGFR 15–29：治疗剂量常改为 1 mg/kg 每日 1 次皮下",
                    caution = "考虑监测抗 Xa 峰/谷浓度；严重肥胖或妊娠时剂量判断另需专科评估。",
                ),
            ),
        ),
        RenalDrug(
            name = "加巴喷丁",
            generic = "Gabapentin",
            category = "神经痛/癫痫 · 钙通道配体",
            usualAdultDose = "神经痛常用滴定至 300 mg 每日 3 次；老年人常需更低起始",
            dialyzable = "可被血液透析显著清除；透析后常需补充剂量",
            rules = listOf(
                RenalRule(
                    belowEgfr = 15.0,
                    action = RenalAction.REDUCE,
                    dose = "eGFR < 15：300 mg 每日 1 次；非透析日按耐受调整",
                    caution = "血液透析日通常约 200–300 mg 透析后补充；嗜睡、共济失调与跌倒风险升高。",
                ),
                RenalRule(
                    belowEgfr = 30.0,
                    action = RenalAction.REDUCE,
                    dose = "eGFR 15–29：300 mg 每日 1 次",
                    caution = "起始更低并缓慢滴定；观察镇静、头晕、外周水肿与呼吸抑制风险。",
                ),
                RenalRule(
                    belowEgfr = 60.0,
                    action = RenalAction.REVIEW,
                    dose = "eGFR 30–59：300–600 mg 每日 2 次为常见范围",
                    caution = "老年人、衰弱或合用阿片类时从更低剂量起始。",
                ),
            ),
        ),
        RenalDrug(
            name = "左氧氟沙星",
            generic = "Levofloxacin",
            category = "抗菌 · 氟喹诺酮",
            usualAdultDose = "500–750 mg 每日 1 次；疗程依感染部位而定",
            dialyzable = "可被血液透析部分清除；通常无需在透析后额外补充常规剂量",
            rules = listOf(
                RenalRule(
                    belowEgfr = 20.0,
                    action = RenalAction.REVIEW,
                    dose = "eGFR < 20：严重肾损时起始剂量与维持间隔需个体化",
                    caution = "按具体方案可先给予负荷剂量，再延长间隔或减量；需药师/感染科复核并监测 QT。",
                ),
                RenalRule(
                    belowEgfr = 50.0,
                    action = RenalAction.REDUCE,
                    dose = "eGFR 20–49：依常规剂量通常延长间隔至每 24–48 小时",
                    caution = "保持相同单次剂量并延长间隔是常见策略；需按肌酐清除率与适应证核对。",
                ),
            ),
        ),
        RenalDrug(
            name = "头孢曲松",
            generic = "Ceftriaxone",
            category = "抗菌 · 第三代头孢菌素",
            usualAdultDose = "1–2 g 每 24 小时静脉/肌注；脑膜炎等重症按指征加量",
            dialyzable = "不被肾排泄主导；血液透析一般无需调整",
            rules = listOf(
                RenalRule(
                    belowEgfr = 10.0,
                    action = RenalAction.ROUTINE,
                    dose = "eGFR < 10：通常无需因肾功能调整",
                    caution = "仍应核对肝胆功能、胆泥/假性结石风险以及与含钙输液配伍禁忌。",
                ),
            ),
        ),
    )
}

