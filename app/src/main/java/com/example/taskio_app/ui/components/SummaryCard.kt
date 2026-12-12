package com.example.taskio_app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SummaryCard(
    pendentes: Int,
    concluidas: Int,
    atrasadas: Int
) {

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFF6F3EE),
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 16.dp,
                    vertical = 12.dp
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "$pendentes Pendentes",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )

            Text("•")

            Text(
                text = "$concluidas Concluídas",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )

            Text("•")

            Text(
                text = "$atrasadas Atrasadas",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SummaryCardPreview() {

    SummaryCard(
        pendentes = 3,
        concluidas = 10,
        atrasadas = 2
    )
}