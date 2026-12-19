package app.marlboroadvance.mpvex.presentation.components

import app.marlboroadvance.mpvex.shiroikuma.sk.m3.DropdownMenu
import app.marlboroadvance.mpvex.shiroikuma.sk.m3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview
private fun ExposedDropDownMenu() {
  ExposedDropdownMenuBox(
    true,
    {},
  ) {
    DropdownMenu(true, {}) {
      DropdownMenuItem(
        { Text("") },
        {},
      )
    }
  }
}
