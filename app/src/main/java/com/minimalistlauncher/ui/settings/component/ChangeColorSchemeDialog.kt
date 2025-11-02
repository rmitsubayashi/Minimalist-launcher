package com.minimalistlauncher.ui.settings.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.fromColorLong
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.minimalistlauncher.R
import com.minimalistlauncher.ui.settings.ColorSchemeDisplayObject
import com.minimalistlauncher.ui.theme.CustomColorScheme

@Composable
fun ChangeColorSchemeDialog(
    options: List<ColorSchemeDisplayObject>,
    currentSetting: ColorSchemeDisplayObject,
    changeSetting: (CustomColorScheme) -> Unit,
    onDismiss: () -> Unit
) {
    val selection = remember { mutableStateOf(currentSetting) }
    Dialog( {} ) {
        Card (
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.fromColorLong(selection.value.surfaceColor),
                contentColor = Color.fromColorLong(selection.value.onSurfaceColor),
            )
        ){
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Column(modifier = Modifier.selectableGroup().fillMaxWidth()) {
                    for (option in options) {
                        Row(
                            modifier = Modifier.selectable(
                                selected = selection.value == option,
                                onClick = { selection.value = option },
                                role = Role.RadioButton
                            ).fillMaxWidth().padding(bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selection.value == option,
                                onClick = { selection.value = option },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = Color.fromColorLong(selection.value.primaryColor),
                                    unselectedColor = Color.fromColorLong(selection.value.primaryColor),
                                )
                            )

                            Text(
                                text = stringResource(option.stringResID),
                                color = Color.fromColorLong(selection.value.primaryColor),
                            )

                            Spacer(modifier = Modifier.weight(1f))

                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = null,
                                tint = Color.fromColorLong(option.primaryColor),
                                modifier = Modifier.padding(start = 32.dp)
                            )

                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = null,
                                tint = Color.fromColorLong(option.secondaryColor),
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = {
                            onDismiss()
                        }
                    ) {
                        Text(text = stringResource(R.string.dialog_cancel), color = Color.fromColorLong(selection.value.secondaryColor),)
                    }

                    Button(
                        onClick = {
                            changeSetting(selection.value.colorScheme)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.fromColorLong(selection.value.secondaryColor),
                        ),
                        modifier = Modifier.padding(start = 16.dp)
                    ) {
                        Text(stringResource(R.string.dialog_confirm))
                    }
                }
            }
        }
    }
}