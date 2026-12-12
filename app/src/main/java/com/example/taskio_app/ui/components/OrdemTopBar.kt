package com.example.taskio_app.ui.components
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdemTopBar(
    orderLabel: String, onOrderClick: () -> Unit, logo: @Composable (() -> Unit)? = null
) {

    TopAppBar(

        title = {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                logo?.invoke()

                Spacer(
                    modifier = Modifier.width(8.dp)
                )

                Text(
                    text = "Taskio", fontWeight = FontWeight.Bold
                )
            }
        },

        actions = {

            AssistChip(

                onClick = onOrderClick,

                label = {
                    Text(orderLabel)
                },

                leadingIcon = {

                    Icon(
                        Icons.Default.SwapVert, contentDescription = null
                    )
                },

                shape = CircleShape
            )
        },

        colors = TopAppBarDefaults.topAppBarColors()
    )
}
