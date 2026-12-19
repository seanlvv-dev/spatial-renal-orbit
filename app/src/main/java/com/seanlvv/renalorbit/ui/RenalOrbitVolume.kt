package com.seanlvv.renalorbit.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.content.SpatialView
import com.seanlvv.renalorbit.data.RenalAction
import com.seanlvv.renalorbit.data.RenalAssessment
import com.seanlvv.renalorbit.data.RenalDrug
import com.seanlvv.renalorbit.data.RenalFormulary

private val Ink = Color(0xFF091318)
private val Panel = Color(0xFF10232B)
private val CardIdle = Color(0xFF162D36)
private val CardSelected = Color(0xFF215A68)
private val Body = Color(0xFFD9E7EA)
private val Muted = Color(0xFF8DA7AE)
private val Routine = Color(0xFF59D6A0)
private val Review = Color(0xFF72B8FF)
private val Reduce = Color(0xFFFFC857)
private val Avoid = Color(0xFFFF6F76)

private fun actionColor(action: RenalAction): Color = when (action) {
    RenalAction.ROUTINE -> Routine
    RenalAction.REVIEW -> Review
    RenalAction.REDUCE -> Reduce
    RenalAction.AVOID -> Avoid
}

@Composable
fun RenalOrbitVolume() {
    var egfr by remember { mutableStateOf(42.0) }
    var selectedGeneric by remember { mutableStateOf(RenalFormulary.drugs.first().generic) }
    val assessments = RenalFormulary.drugs.map { RenalFormulary.assess(it, egfr) }
    val selected = assessments.first { it.drug.generic == selectedGeneric }

    Row(modifier = Modifier.fillMaxSize().background(Ink).padding(26.dp)) {
        Column(modifier = Modifier.width(444.dp)) {
            Text(text = "肾轨 · Renal Orbit", fontSize = 27.sp, color = Color.White)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "床旁肾功能剂量复核 · 调整 eGFR 后即时重排风险色带",
                fontSize = 12.sp,
                color = Muted,
            )
            Spacer(modifier = Modifier.height(14.dp))
            EgfrControl(egfr = egfr, onChange = { egfr = RenalFormulary.clampEgfr(it) })
            Spacer(modifier = Modifier.height(12.dp))
            RiskSummary(assessments)
            Spacer(modifier = Modifier.height(14.dp))

            assessments.chunked(2).forEach { row ->
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 9.dp)) {
                    row.forEach { assessment ->
                        DrugCard(
                            assessment = assessment,
                            active = assessment.drug.generic == selectedGeneric,
                            modifier = Modifier.width(214.dp).padding(end = 8.dp),
                        ) { selectedGeneric = assessment.drug.generic }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.width(24.dp))

        Column(modifier = Modifier.fillMaxSize()) {
            SpatialAnchor(selected)
            Spacer(modifier = Modifier.height(14.dp))
            DetailPanel(selected)
        }
    }
}

@Composable
private fun EgfrControl(egfr: Double, onChange: (Double) -> Unit) {
    val band = RenalFormulary.bandFor(egfr)
    Column(
        modifier = Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Panel)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.width(176.dp)) {
                Text(text = "当前 eGFR", fontSize = 12.sp, color = Muted)
                Row {
                    Text(text = "%.0f".format(egfr), fontSize = 38.sp, color = Color.White)
                    Text(
                        text = " mL/min/1.73m²",
                        fontSize = 11.sp,
                        color = Muted,
                        modifier = Modifier.padding(top = 15.dp),
                    )
                }
            }
            Column(modifier = Modifier.fillMaxSize()) {
                Text(text = band.label, fontSize = 15.sp, color = Review)
                Text(text = band.rangeText, fontSize = 12.sp, color = Muted)
                Spacer(modifier = Modifier.height(8.dp))
                Row {
                    StepButton("−10") { onChange(egfr - 10) }
                    StepButton("−5") { onChange(egfr - 5) }
                    StepButton("−1") { onChange(egfr - 1) }
                    StepButton("+1") { onChange(egfr + 1) }
                    StepButton("+5") { onChange(egfr + 5) }
                    StepButton("+10") { onChange(egfr + 10) }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "仅按 eGFR 演示风险分层；实际处方需结合 CrCl、体重、适应证与动态变化。",
            fontSize = 10.sp,
            color = Muted,
        )
    }
}

@Composable
private fun StepButton(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier.padding(end = 5.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF24414B))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 5.dp),
    ) {
        Text(text = label, fontSize = 11.sp, color = Color.White)
    }
}

@Composable
private fun RiskSummary(assessments: List<RenalAssessment>) {
    val adjust = assessments.count { it.action == RenalAction.REVIEW || it.action == RenalAction.REDUCE }
    val avoid = assessments.count { it.action == RenalAction.AVOID }
    val routine = assessments.count { it.action == RenalAction.ROUTINE }
    Row(modifier = Modifier.fillMaxWidth()) {
        SummaryPill("常规 $routine", Routine, Modifier.width(118.dp))
        Spacer(modifier = Modifier.width(8.dp))
        SummaryPill("需调整 $adjust", Reduce, Modifier.width(118.dp))
        Spacer(modifier = Modifier.width(8.dp))
        SummaryPill("避免 $avoid", Avoid, Modifier.width(118.dp))
    }
}

@Composable
private fun SummaryPill(label: String, color: Color, modifier: Modifier) {
    Box(
        modifier = modifier.clip(RoundedCornerShape(8.dp))
            .background(Panel)
            .padding(horizontal = 10.dp, vertical = 7.dp),
    ) {
        Text(text = label, fontSize = 12.sp, color = color)
    }
}

@Composable
private fun DrugCard(
    assessment: RenalAssessment,
    active: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val drug = assessment.drug
    val accent = actionColor(assessment.action)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(11.dp))
            .background(if (active) CardSelected else CardIdle)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(text = drug.name, fontSize = 16.sp, color = Color.White, modifier = Modifier.width(88.dp))
            Text(text = assessment.action.shortLabel, fontSize = 11.sp, color = accent)
        }
        Text(text = drug.generic, fontSize = 10.sp, color = if (active) Color(0xFFCDE6EC) else Muted)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = drug.category, fontSize = 10.sp, color = Body)
    }
}

@Composable
private fun SpatialAnchor(selected: RenalAssessment) {
    Box(modifier = Modifier.fillMaxWidth().height(228.dp).clip(RoundedCornerShape(16.dp)).background(Panel)) {
        SpatialView(initial = { content, _ ->
            val model = Entity.loadSuspend("asset://box.usdz")
            content.addEntity(model)
        })
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = "SPATIAL RENAL ANCHOR", fontSize = 10.sp, color = Review)
            Spacer(modifier = Modifier.height(3.dp))
            Text(text = "3D 肾脏模型占位 · ${selected.drug.generic}", fontSize = 13.sp, color = Color.White)
            Spacer(modifier = Modifier.height(3.dp))
            Text(text = "后续将以肾单位 / 药物分子 USD 资产接入 ECS 场景", fontSize = 10.sp, color = Muted)
        }
    }
}

@Composable
private fun DetailPanel(selected: RenalAssessment) {
    val drug: RenalDrug = selected.drug
    val accent = actionColor(selected.action)
    Column(
        modifier = Modifier.fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .background(Panel)
            .padding(18.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(text = drug.name, fontSize = 22.sp, color = Color.White, modifier = Modifier.width(128.dp))
            Text(text = drug.generic, fontSize = 12.sp, color = Muted, modifier = Modifier.width(140.dp).padding(top = 7.dp))
            Text(
                text = selected.action.label,
                fontSize = 13.sp,
                color = accent,
                modifier = Modifier.clip(RoundedCornerShape(7.dp)).background(Color(0xFF173642)).padding(horizontal = 9.dp, vertical = 5.dp),
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = "当前 eGFR %.0f · 建议".format(selected.egfr), fontSize = 11.sp, color = accent)
        Text(text = selected.recommendation, fontSize = 14.sp, color = Body)
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = "复核要点", fontSize = 12.sp, color = accent)
        Text(text = selected.caution, fontSize = 12.sp, color = Body)
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = "常规成人剂量参考", fontSize = 11.sp, color = Muted)
        Text(text = drug.usualAdultDose, fontSize = 12.sp, color = Body)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "透析相关性", fontSize = 11.sp, color = Muted)
        Text(text = drug.dialyzable, fontSize = 12.sp, color = Body)
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "教学原型，不构成处方建议。剂量因适应证、地区说明书、体重、肝功能、透析方式及合并用药而异。",
            fontSize = 10.sp,
            color = Muted,
        )
    }
}

